package br.com.suporte.chamados.controller.dto;

import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;

public record ChamadoResponse(
        Long id,
        String titulo,
        String solicitante,
        String setor,
        Prioridade prioridade,
        StatusChamado status
) {
}
