package com.example.helpdesk.dto;

import com.example.helpdesk.model.Chamado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /chamados. Só o que o cliente pode escolher: id, status e
 * datas ficam com o servidor, então ninguém cria chamado já FECHADO.
 */
public record ChamadoRequest(

        @NotBlank(message = "O título não pode estar em branco")
        @Size(max = 255, message = "O título deve ter no máximo 255 caracteres")
        String titulo,

        @NotBlank(message = "A descrição não pode estar em branco")
        @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres")
        String descricao

) {

    public Chamado paraEntidade() {
        Chamado chamado = new Chamado();
        chamado.setTitulo(titulo.trim());
        chamado.setDescricao(descricao.trim());
        return chamado;
    }

}
