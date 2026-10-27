package br.com.suporte.chamados.model;

import br.com.suporte.chamados.exception.ParametroInvalidoException;

import java.util.Locale;

public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA;

    public static Prioridade from(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ParametroInvalidoException(
                    "Prioridade é obrigatória. Valores aceitos: BAIXA, MEDIA, ALTA.");
        }
        try {
            return valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ParametroInvalidoException(
                    "Prioridade inválida: '" + valor + "'. Valores aceitos: BAIXA, MEDIA, ALTA.");
        }
    }
}
