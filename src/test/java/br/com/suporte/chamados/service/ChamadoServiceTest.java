package br.com.suporte.chamados.service;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.controller.dto.ResumoResponse;
import br.com.suporte.chamados.exception.ChamadoNaoEncontradoException;
import br.com.suporte.chamados.exception.ParametroInvalidoException;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import br.com.suporte.chamados.repository.ChamadoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class ChamadoServiceTest {

    @Autowired
    private ChamadoService service;

    @Autowired
    private ChamadoRepository repository;

    @Test
    void listaTodosOsChamadosComContratoDeSaida() {
        List<ChamadoResponse> chamados = service.listar();

        assertEquals(12, chamados.size());
        assertEquals(1L, chamados.get(0).id());
        assertEquals("Computador não liga", chamados.get(0).titulo());
        assertEquals("TI", chamados.get(0).setor());
        assertEquals(Prioridade.ALTA, chamados.get(0).prioridade());
        assertEquals(StatusChamado.ABERTO, chamados.get(0).status());
    }

    @Test
    void buscaPorIdExistenteEInexistente() {
        ChamadoResponse encontrado = service.buscarPorId(2L);
        assertEquals("Impressora do Financeiro não imprime", encontrado.titulo());

        assertThrows(ChamadoNaoEncontradoException.class, () -> service.buscarPorId(999L));
    }

    @Test
    void aplicaFiltrosEBusca() {
        assertEquals(3, service.buscarPorSetor("financeiro").size());
        assertEquals(5, service.buscarPorPrioridade("alta").size());
        assertEquals(3, service.buscarPorTitulo("IMPRESSORA").size());
        assertEquals(4, service.listarCriticos().size());
    }

    @Test
    void calculaResumoAPartirDoBanco() {
        ResumoResponse resumo = service.resumo();

        assertEquals(5, resumo.abertos());
        assertEquals(4, resumo.emAndamento());
        assertEquals(3, resumo.resolvidos());
        assertEquals(12, resumo.total());
    }

    @Test
    void cadastraChamadoNoRepositorio() {
        ChamadoResponse criado = service.criar(new ChamadoRequest(null,
                "Novo chamado", "Maria", "Financeiro", "ALTA", "ABERTO"));

        assertNotNull(criado.id());
        assertEquals(13, repository.count());
        assertEquals("Novo chamado", repository.findById(criado.id()).orElseThrow().getTitulo());
    }

    @Test
    void rejeitaIdNoCadastro() {
        assertThrows(ParametroInvalidoException.class, () -> service.criar(new ChamadoRequest(
                99L, "Novo chamado", "Maria", "Financeiro", "ALTA", "ABERTO")));
        assertEquals(12, repository.count());
    }

    @Test
    void atualizaSemCriarDuplicata() {
        ChamadoResponse atualizado = service.atualizar(1L, new ChamadoRequest(null,
                "Computador atualizado", "Ana Souza", "TI", "MEDIA", "RESOLVIDO"));

        assertEquals(1L, atualizado.id());
        assertEquals("Computador atualizado", atualizado.titulo());
        assertEquals(Prioridade.MEDIA, atualizado.prioridade());
        assertEquals(StatusChamado.RESOLVIDO, atualizado.status());
        assertEquals(12, repository.count());
    }

    @Test
    void rejeitaAtualizacaoComIdDivergenteEInexistente() {
        assertThrows(ParametroInvalidoException.class, () -> service.atualizar(1L,
                new ChamadoRequest(2L, "Título", "Solicitante", "TI", "ALTA", "ABERTO")));
        assertThrows(ChamadoNaoEncontradoException.class, () -> service.atualizar(999L,
                new ChamadoRequest(null, "Título", "Solicitante", "TI", "ALTA", "ABERTO")));
    }

    @Test
    void excluiChamadoDoRepositorio() {
        service.excluir(1L);

        assertFalse(repository.existsById(1L));
        assertEquals(11, repository.count());
    }

    @Test
    void rejeitaExclusaoDeChamadoInexistente() {
        assertThrows(ChamadoNaoEncontradoException.class, () -> service.excluir(999L));
    }
}
