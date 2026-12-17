package com.example.helpdesk.controller;

import com.example.helpdesk.config.SecurityConfig;
import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import com.example.helpdesk.service.ChamadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// sobe só a parte web + segurança, sem precisar de mysql
/**
 * Testes de autenticação e permissão dos endpoints de chamados.
 */
@WebMvcTest(ChamadoController.class)
@Import(SecurityConfig.class)
// fixa as credenciais do teste pra não depender das variáveis de ambiente
@TestPropertySource(properties = {
        "app.security.user.username=user",
        "app.security.user.password=user123",
        "app.security.admin.username=admin",
        "app.security.admin.password=admin123"
})
class ChamadoControllerSecurityTest {

    private static final String USUARIO = "user";
    private static final String SENHA_USUARIO = "user123";
    private static final String ADMIN = "admin";
    private static final String SENHA_ADMIN = "admin123";

    @Autowired
    private MockMvc mockMvc;

    // o service é fake aqui; o foco é testar quem pode acessar o quê
    @MockitoBean
    private ChamadoService chamadoService;

    private Chamado chamado;

    @BeforeEach
    void setUp() {
        chamado = new Chamado();
        chamado.setId(1L);
        chamado.setTitulo("Erro no login");
        chamado.setDescricao("Não consigo acessar o sistema");
        chamado.setStatus(StatusChamado.ABERTO);
    }

    @Test
    void usuarioUserPodeListarChamados() throws Exception {
        when(chamadoService.listarTodos()).thenReturn(List.of(chamado));

        mockMvc.perform(get("/chamados").with(httpBasic(USUARIO, SENHA_USUARIO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Erro no login"));
    }

    @Test
    void usuarioAdminPodeListarChamados() throws Exception {
        when(chamadoService.listarTodos()).thenReturn(List.of(chamado));

        mockMvc.perform(get("/chamados").with(httpBasic(ADMIN, SENHA_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Erro no login"));
    }

    @Test
    void usuarioUserPodeCriarChamado() throws Exception {
        when(chamadoService.criar(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado novoChamado = invocation.getArgument(0);
            novoChamado.setId(1L);
            return novoChamado;
        });

        mockMvc.perform(post("/chamados")
                        .with(httpBasic(USUARIO, SENHA_USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Erro no login",
                                  "descricao": "Não consigo acessar o sistema"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Erro no login"));
    }

    @Test
    void usuarioUserNaoPodeExcluirChamado() throws Exception {
        // user comum pode criar, mas não pode apagar
        mockMvc.perform(delete("/chamados/1").with(httpBasic(USUARIO, SENHA_USUARIO)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.erro").value("Acesso negado"));

        verify(chamadoService, never()).deletar(anyLong());
    }

    @Test
    void usuarioAdminPodeExcluirChamado() throws Exception {
        mockMvc.perform(delete("/chamados/1").with(httpBasic(ADMIN, SENHA_ADMIN)))
                .andExpect(status().isNoContent());

        verify(chamadoService).deletar(1L);
    }

    @Test
    void requisicaoSemAutenticacaoRecebe401() throws Exception {
        // sem credencial nenhuma tem que receber 401
        mockMvc.perform(get("/chamados"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.erro").value("Autenticação necessária"));
    }

    @Test
    void requisicaoSemPermissaoRecebe403() throws Exception {
        // logado como user, mas delete é só do admin, então 403
        mockMvc.perform(delete("/chamados/1").with(httpBasic(USUARIO, SENHA_USUARIO)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.erro").value("Acesso negado"));
    }
}
