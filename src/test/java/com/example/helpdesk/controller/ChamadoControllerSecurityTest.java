package com.example.helpdesk.controller;

import com.example.helpdesk.config.SecurityConfig;
import com.example.helpdesk.exception.ChamadoNotFoundException;
import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import com.example.helpdesk.service.ChamadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
        "app.security.user.password=senha-user-teste",
        "app.security.admin.username=admin",
        "app.security.admin.password=senha-admin-teste"
})
class ChamadoControllerSecurityTest {

    private static final String USUARIO = "user";
    private static final String SENHA_USUARIO = "senha-user-teste";
    private static final String ADMIN = "admin";
    private static final String SENHA_ADMIN = "senha-admin-teste";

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
        when(chamadoService.listar(null, 0, 20)).thenReturn(new PageImpl<>(List.of(chamado)));

        mockMvc.perform(get("/chamados").with(httpBasic(USUARIO, SENHA_USUARIO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].id").value(1))
                .andExpect(jsonPath("$.itens[0].titulo").value("Erro no login"))
                .andExpect(jsonPath("$.totalItens").value(1));
    }

    @Test
    void usuarioAdminPodeListarChamados() throws Exception {
        when(chamadoService.listar(null, 0, 20)).thenReturn(new PageImpl<>(List.of(chamado)));

        mockMvc.perform(get("/chamados").with(httpBasic(ADMIN, SENHA_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].id").value(1))
                .andExpect(jsonPath("$.itens[0].titulo").value("Erro no login"))
                .andExpect(jsonPath("$.totalItens").value(1));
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
    void criarIgnoraStatusEIdEnviadosPeloCliente() throws Exception {
        when(chamadoService.criar(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado recebido = invocation.getArgument(0);
            // o DTO não tem status nem id: o service recebe só título e descrição
            assertNull(recebido.getStatus());
            assertNull(recebido.getId());
            recebido.setId(7L);
            recebido.setStatus(StatusChamado.ABERTO);
            return recebido;
        });

        mockMvc.perform(post("/chamados")
                        .with(httpBasic(USUARIO, SENHA_USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": 999, "titulo": "Impressora", "descricao": "Não imprime", "status": "FECHADO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    void criarSemTituloRetorna400ComMensagem() throws Exception {
        mockMvc.perform(post("/chamados")
                        .with(httpBasic(USUARIO, SENHA_USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao": "Sem título"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("titulo: O título não pode estar em branco"));

        verify(chamadoService, never()).criar(any());
    }

    @Test
    void jsonInvalidoRespondeNoFormatoDeErroDaApi() throws Exception {
        mockMvc.perform(post("/chamados")
                        .with(httpBasic(USUARIO, SENHA_USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Corpo da requisição ausente ou inválido"));
    }

    @Test
    void statusInexistenteNoPutDizQuaisValoresUsar() throws Exception {
        mockMvc.perform(put("/chamados/1")
                        .with(httpBasic(USUARIO, SENHA_USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"RESOLVIDO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro")
                        .value("Valor inválido para 'status': RESOLVIDO. Use ABERTO, EM_ANDAMENTO ou FECHADO"));
    }

    @Test
    void chamadoInexistenteRetorna404ComMensagem() throws Exception {
        when(chamadoService.buscarPorId(99L)).thenThrow(new ChamadoNotFoundException(99L));

        mockMvc.perform(get("/chamados/99").with(httpBasic(USUARIO, SENHA_USUARIO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Chamado não encontrado com ID: 99"));
    }

}
