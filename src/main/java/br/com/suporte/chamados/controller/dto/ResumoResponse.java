package br.com.suporte.chamados.controller.dto;

public record ResumoResponse(
        int abertos,
        int emAndamento,
        int resolvidos,
        int total
) {
}
