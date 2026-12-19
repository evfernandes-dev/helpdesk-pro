package com.example.helpdesk.dto;

import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import jakarta.validation.constraints.Size;

/**
 * Corpo do PUT /chamados/{id}. Atualização parcial: campo nulo ou em branco
 * mantém o valor atual.
 */
public record ChamadoUpdateRequest(

        @Size(max = 255, message = "O título deve ter no máximo 255 caracteres")
        String titulo,

        @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres")
        String descricao,

        StatusChamado status

) {

    public Chamado paraEntidade() {
        Chamado chamado = new Chamado();
        chamado.setTitulo(titulo);
        chamado.setDescricao(descricao);
        chamado.setStatus(status);
        return chamado;
    }

}
