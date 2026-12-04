package br.com.suporte.chamados.mapper;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.springframework.stereotype.Component;

@Component
public class ChamadoMapper {

    public Chamado toEntity(ChamadoRequest request) {
        return new Chamado(
                request.titulo().trim(),
                request.solicitante().trim(),
                request.setor().trim(),
                Prioridade.from(request.prioridade()),
                StatusChamado.from(request.status()));
    }

    public ChamadoResponse toResponse(Chamado chamado) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getSolicitante(),
                chamado.getSetor(),
                chamado.getPrioridade(),
                chamado.getStatus());
    }

    public void aplicarAtualizacao(Chamado chamado, ChamadoRequest request) {
        chamado.setTitulo(request.titulo().trim());
        chamado.setSolicitante(request.solicitante().trim());
        chamado.setSetor(request.setor().trim());
        chamado.setPrioridade(Prioridade.from(request.prioridade()));
        chamado.setStatus(StatusChamado.from(request.status()));
    }
}
