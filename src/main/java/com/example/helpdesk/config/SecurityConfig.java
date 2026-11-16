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

import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint entradaNaoAutenticada = (request, response, exception) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"HelpDesk Pro\"");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"erro\":\"Autenticação necessária\"}");
        };

        AccessDeniedHandler acessoNegado = (request, response, exception) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"erro\":\"Acesso negado\"}");
        };

        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/chamados/**"))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacao -> autorizacao
                        .requestMatchers(HttpMethod.DELETE, "/chamados/**").hasRole("ADMIN")
                        .requestMatchers("/chamados/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(basico -> basico.authenticationEntryPoint(entradaNaoAutenticada))
                .exceptionHandling(excecao -> excecao
                        .authenticationEntryPoint(entradaNaoAutenticada)
                        .accessDeniedHandler(acessoNegado))
                .formLogin(formulario -> formulario.disable())
                .logout(logout -> logout.disable());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(
            @Value("${app.security.user.username}") String usuarioUser,
            @Value("${app.security.user.password}") String senhaUser,
            @Value("${app.security.admin.username}") String usuarioAdmin,
            @Value("${app.security.admin.password}") String senhaAdmin,
            PasswordEncoder passwordEncoder) {

        UserDetails user = User.withUsername(usuarioUser)
                .password(passwordEncoder.encode(senhaUser))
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
        return new BCryptPasswordEncoder();
    }
}
