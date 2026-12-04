package br.com.suporte.chamados.repository;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ChamadoRepositoryTest {

    @Autowired
    private ChamadoRepository repository;

    @BeforeEach
    void setUp() {
        repository.saveAll(List.of(
                new Chamado("Computador não liga", "Ana", "TI",
                        Prioridade.ALTA, StatusChamado.ABERTO),
                new Chamado("Impressora do Financeiro não imprime", "Maria", "Financeiro",
                        Prioridade.ALTA, StatusChamado.EM_ANDAMENTO),
                new Chamado("Sem acesso à rede Wi-Fi", "João", "Comercial",
                        Prioridade.MEDIA, StatusChamado.ABERTO),
                new Chamado("Impressora emitindo ruído", "Fernanda", "Comercial",
                        Prioridade.BAIXA, StatusChamado.RESOLVIDO),
                new Chamado("Cabo de rede danificado", "Ricardo", "Comercial",
                        Prioridade.ALTA, StatusChamado.RESOLVIDO),
                new Chamado("Conta de acesso bloqueada", "Sofia", "Recursos Humanos",
                        Prioridade.MEDIA, StatusChamado.ABERTO)
        ));
    }

    @Test
    void filtraPorSetorIgnorandoCaixa() {
        List<Chamado> encontrados = repository.findBySetorIgnoreCase("financeiro");

        assertEquals(1, encontrados.size());
        assertEquals("Financeiro", encontrados.get(0).getSetor());
    }

    @Test
    void filtraPorPrioridade() {
        List<Chamado> encontrados = repository.findByPrioridade(Prioridade.ALTA);

        assertEquals(3, encontrados.size());
    }

    @Test
    void buscaPorTituloIgnorandoCaixa() {
        List<Chamado> encontrados = repository.findByTituloContainingIgnoreCase("IMPRESSORA");

        assertEquals(2, encontrados.size());
    }

    @Test
    void listaCriticosCombinandoPrioridadeEStatus() {
        List<Chamado> encontrados = repository.findByPrioridadeAndStatusNot(
                Prioridade.ALTA, StatusChamado.RESOLVIDO);

        assertEquals(2, encontrados.size());
    }

    @Test
    void contaPorStatus() {
        assertEquals(3, repository.countByStatus(StatusChamado.ABERTO));
        assertEquals(1, repository.countByStatus(StatusChamado.EM_ANDAMENTO));
        assertEquals(2, repository.countByStatus(StatusChamado.RESOLVIDO));
        assertEquals(6, repository.count());
    }
}
