package br.com.suporte.chamados.mapper;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChamadoMapperTest {

    private final ChamadoMapper mapper = new ChamadoMapper();

    @Test
    void converteRequestEmEntidadeNormalizandoTexto() {
        ChamadoRequest request = new ChamadoRequest(null, "  Computador não liga  ",
                " Ana Souza ", " TI ", "alta", "aberto");

        Chamado entidade = mapper.toEntity(request);

        assertNull(entidade.getId());
        assertEquals("Computador não liga", entidade.getTitulo());
        assertEquals("Ana Souza", entidade.getSolicitante());
        assertEquals("TI", entidade.getSetor());
        assertEquals(Prioridade.ALTA, entidade.getPrioridade());
        assertEquals(StatusChamado.ABERTO, entidade.getStatus());
    }

    @Test
    void converteEntidadeEmResponse() {
        Chamado entidade = new Chamado(7L, "Impressora sem papel", "Maria",
                "Financeiro", Prioridade.MEDIA, StatusChamado.EM_ANDAMENTO);

        ChamadoResponse response = mapper.toResponse(entidade);

        assertEquals(7L, response.id());
        assertEquals("Impressora sem papel", response.titulo());
        assertEquals("Maria", response.solicitante());
        assertEquals("Financeiro", response.setor());
        assertEquals(Prioridade.MEDIA, response.prioridade());
        assertEquals(StatusChamado.EM_ANDAMENTO, response.status());
    }

    @Test
    void aplicaAtualizacaoNaEntidadePreservandoId() {
        Chamado entidade = new Chamado(7L, "Título antigo", "Solicitante antigo",
                "TI", Prioridade.BAIXA, StatusChamado.ABERTO);
        ChamadoRequest request = new ChamadoRequest(7L, "Título novo", "Solicitante novo",
                "Financeiro", "ALTA", "RESOLVIDO");

        mapper.aplicarAtualizacao(entidade, request);

        assertEquals(7L, entidade.getId());
        assertEquals("Título novo", entidade.getTitulo());
        assertEquals("Solicitante novo", entidade.getSolicitante());
        assertEquals("Financeiro", entidade.getSetor());
        assertEquals(Prioridade.ALTA, entidade.getPrioridade());
        assertEquals(StatusChamado.RESOLVIDO, entidade.getStatus());
    }
}
