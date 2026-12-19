package com.example.helpdesk.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regras que impedem a aplicação de subir com credenciais fracas.
 */
class SecurityConfigTest {

    private static final String SENHA_USER = "senha-user-forte";
    private static final String SENHA_ADMIN = "senha-admin-forte";

    @Test
    void aceitaCredenciaisValidas() {
        assertThatCode(() -> SecurityConfig.validarCredenciais("user", SENHA_USER, "admin", SENHA_ADMIN))
                .doesNotThrowAnyException();
    }

    @Test
    void recusaSenhaAusente() {
        assertThatThrownBy(() -> SecurityConfig.validarCredenciais("user", "", "admin", SENHA_ADMIN))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_USER_PASSWORD não foi definida");
    }

    @Test
    void recusaSenhaCurta() {
        assertThatThrownBy(() -> SecurityConfig.validarCredenciais("user", SENHA_USER, "admin", "admin123"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_ADMIN_PASSWORD precisa ter pelo menos 12 caracteres");
    }

    @Test
    void recusaMesmoUsuarioParaOsDoisPerfis() {
        assertThatThrownBy(() -> SecurityConfig.validarCredenciais("ana", SENHA_USER, "ana", SENHA_ADMIN))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("precisam ser diferentes");
    }

    @Test
    void recusaMesmaSenhaParaOsDoisPerfis() {
        assertThatThrownBy(() -> SecurityConfig.validarCredenciais("user", SENHA_USER, "admin", SENHA_USER))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_USER_PASSWORD e APP_ADMIN_PASSWORD");
    }

}
