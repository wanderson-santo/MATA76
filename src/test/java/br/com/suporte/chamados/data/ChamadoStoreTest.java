package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChamadoStoreTest {

    private ChamadoStore store;

    @BeforeEach
    void setUp() {
        store = new ChamadoStore();
    }

    @Test
    void geraIdentificadoresSequenciaisEUnicos() {
        Chamado primeiro = store.adicionar("Primeiro chamado", "Ana", "TI",
                Prioridade.BAIXA, StatusChamado.ABERTO);
        Chamado segundo = store.adicionar("Segundo chamado", "Bruno", "TI",
                Prioridade.ALTA, StatusChamado.EM_ANDAMENTO);

        assertEquals(1L, primeiro.id());
        assertEquals(2L, segundo.id());
        assertEquals(2, store.listar().size());
        assertEquals(2, store.listar().stream().map(Chamado::id).distinct().count());
    }

    @Test
    void buscaChamadoPorId() {
        Chamado criado = store.adicionar("Computador não liga", "Ana", "TI",
                Prioridade.ALTA, StatusChamado.ABERTO);

        Optional<Chamado> encontrado = store.buscarPorId(criado.id());

        assertTrue(encontrado.isPresent());
        assertEquals(criado, encontrado.get());
    }

    @Test
    void retornaVazioQuandoIdNaoExiste() {
        assertTrue(store.buscarPorId(99L).isEmpty());
    }

    @Test
    void listaRetornadaNaoPodeSerAlterada() {
        store.adicionar("Computador não liga", "Ana", "TI",
                Prioridade.ALTA, StatusChamado.ABERTO);

        List<Chamado> lista = store.listar();

        assertThrows(UnsupportedOperationException.class, lista::clear);
    }
}
