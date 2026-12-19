package com.example.helpdesk.dto;

import com.example.helpdesk.model.Chamado;
import com.example.helpdesk.model.StatusChamado;
import java.time.LocalDateTime;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        StatusChamado status,
        LocalDateTime dataCriacao,
        LocalDateTime dataFechamento
) {

    public static ChamadoResponse from(Chamado chamado) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getStatus(),
                chamado.getDataCriacao(),
                chamado.getDataFechamento()
        );
    }

}
