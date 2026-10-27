package br.com.suporte.chamados.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record ChamadoRequest(
        Long id,
        @NotBlank(message = "é obrigatório") String titulo,
        @NotBlank(message = "é obrigatório") String solicitante,
        @NotBlank(message = "é obrigatório") String setor,
        @NotBlank(message = "é obrigatório") String prioridade,
        @NotBlank(message = "é obrigatório") String status
) {
}
