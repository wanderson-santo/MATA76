package br.com.suporte.chamados.controller.dto;

public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        String caminho
) {
}
