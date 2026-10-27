package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ChamadoStore {

    private final List<Chamado> chamados = new ArrayList<>();
    private long proximoId = 1;

    public synchronized List<Chamado> listar() {
        return List.copyOf(chamados);
    }

    public synchronized Optional<Chamado> buscarPorId(Long id) {
        return chamados.stream()
                .filter(chamado -> chamado.id().equals(id))
                .findFirst();
    }

    public synchronized Chamado adicionar(String titulo,
                                          String solicitante,
                                          String setor,
                                          Prioridade prioridade,
                                          StatusChamado status) {
        Chamado chamado = new Chamado(proximoId, titulo, solicitante, setor, prioridade, status);
        proximoId++;
        chamados.add(chamado);
        return chamado;
    }
}
