package com.example.helpdesk.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// centraliza a segurança da aplicação inteira
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // quando falta credencial (ou ela está errada), devolve 401 em json
        AuthenticationEntryPoint entradaNaoAutenticada = (request, response, exception) -> {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"HelpDesk Pro\"");
            escreverErroJson(response, HttpServletResponse.SC_UNAUTHORIZED, "{\"erro\":\"Autenticação necessária\"}");
        };

        // quando o usuário está logado mas não tem o perfil certo, devolve 403 em json
        AccessDeniedHandler acessoNegado = (request, response, exception) ->
                escreverErroJson(response, HttpServletResponse.SC_FORBIDDEN, "{\"erro\":\"Acesso negado\"}");

        http
                // a api é stateless e só aceita json, então libero o csrf apenas em /chamados/**
                .csrf(csrf -> csrf.ignoringRequestMatchers("/chamados/**"))
                // sem sessão e sem cookie: cada requisição manda o basic auth de novo
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacao -> autorizacao
                        // apagar chamado é só pro admin
                        .requestMatchers(HttpMethod.DELETE, "/chamados/**").hasRole("ADMIN")
                        // criar, listar e atualizar pode ser user ou admin
                        .requestMatchers("/chamados/**").hasAnyRole("USER", "ADMIN")
                        // qualquer outra rota (inclusive a página) precisa de login
                        .anyRequest().authenticated())
                // login via http basic usando o entrypoint que responde json
                .httpBasic(basico -> basico.authenticationEntryPoint(entradaNaoAutenticada))
                .exceptionHandling(excecao -> excecao
                        .authenticationEntryPoint(entradaNaoAutenticada)
                        .accessDeniedHandler(acessoNegado))
                .formLogin(formulario -> formulario.disable())
                .logout(logout -> logout.disable());

        return http.build();
    }

    // monta os dois usuários em memória (só pra estudo, reinicia e eles voltam)
    @Bean
    public UserDetailsService userDetailsService(
            @Value("${app.security.user.username}") String usuarioUser,
            @Value("${app.security.user.password}") String senhaUser,
            @Value("${app.security.admin.username}") String usuarioAdmin,
            @Value("${app.security.admin.password}") String senhaAdmin,
            PasswordEncoder passwordEncoder) {

        UserDetails user = User.withUsername(usuarioUser)
                .password(passwordEncoder.encode(senhaUser))
                // roles("USER") vira ROLE_USER internamente no spring security
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername(usuarioAdmin)
                .password(passwordEncoder.encode(senhaAdmin))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // bcrypt faz o hash da senha, então ela nunca fica salva em texto puro
        return new BCryptPasswordEncoder();
    }

    private static void escreverErroJson(HttpServletResponse response, int status, String corpo) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(corpo);
    }
}
