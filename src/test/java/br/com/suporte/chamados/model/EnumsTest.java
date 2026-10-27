package br.com.suporte.chamados.model;

import br.com.suporte.chamados.exception.ParametroInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnumsTest {

    @Test
    void convertePrioridadeIgnorandoCaixa() {
        assertEquals(Prioridade.ALTA, Prioridade.from("alta"));
        assertEquals(Prioridade.MEDIA, Prioridade.from(" Media "));
        assertEquals(Prioridade.BAIXA, Prioridade.from("BAIXA"));
    }

    @Test
    void rejeitaPrioridadeInvalidaComValoresAceitos() {
        ParametroInvalidoException ex = assertThrows(
                ParametroInvalidoException.class,
                () -> Prioridade.from("URGENTE"));

        assertTrue(ex.getMessage().contains("BAIXA, MEDIA, ALTA"));
    }

    @Test
    void rejeitaPrioridadeEmBranco() {
        ParametroInvalidoException ex = assertThrows(
                ParametroInvalidoException.class,
                () -> Prioridade.from("   "));

        assertTrue(ex.getMessage().contains("BAIXA, MEDIA, ALTA"));
    }

    @Test
    void converteStatusIgnorandoCaixa() {
        assertEquals(StatusChamado.ABERTO, StatusChamado.from("aberto"));
        assertEquals(StatusChamado.EM_ANDAMENTO, StatusChamado.from(" em_andamento "));
        assertEquals(StatusChamado.RESOLVIDO, StatusChamado.from("RESOLVIDO"));
    }

    @Test
    void rejeitaStatusInvalidoComValoresAceitos() {
        ParametroInvalidoException ex = assertThrows(
                ParametroInvalidoException.class,
                () -> StatusChamado.from("PENDENTE"));

        assertTrue(ex.getMessage().contains("ABERTO, EM_ANDAMENTO, RESOLVIDO"));
    }

    @Test
    void rejeitaStatusEmBranco() {
        ParametroInvalidoException ex = assertThrows(
                ParametroInvalidoException.class,
                () -> StatusChamado.from(""));

        assertTrue(ex.getMessage().contains("ABERTO, EM_ANDAMENTO, RESOLVIDO"));
    }
}
