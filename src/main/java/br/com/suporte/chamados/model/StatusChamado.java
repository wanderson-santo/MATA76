package br.com.suporte.chamados.model;

import br.com.suporte.chamados.exception.ParametroInvalidoException;

import java.util.Locale;

public enum StatusChamado {
    ABERTO,
    EM_ANDAMENTO,
    RESOLVIDO;

    public static StatusChamado from(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ParametroInvalidoException(
                    "Status é obrigatório. Valores aceitos: ABERTO, EM_ANDAMENTO, RESOLVIDO.");
        }
        try {
            return valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ParametroInvalidoException(
                    "Status inválido: '" + valor + "'. Valores aceitos: ABERTO, EM_ANDAMENTO, RESOLVIDO.");
        }
    }
}
