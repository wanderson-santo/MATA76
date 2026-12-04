package br.com.suporte.chamados.service;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.controller.dto.ResumoResponse;
import br.com.suporte.chamados.exception.ChamadoNaoEncontradoException;
import br.com.suporte.chamados.exception.ParametroInvalidoException;
import br.com.suporte.chamados.mapper.ChamadoMapper;
import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import br.com.suporte.chamados.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ChamadoService {

    private final ChamadoRepository repository;
    private final ChamadoMapper mapper;

    public ChamadoService(ChamadoRepository repository, ChamadoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<ChamadoResponse> listar() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Chamado::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public ChamadoResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidade(id));
    }

    public List<ChamadoResponse> buscarPorSetor(String setor) {
        return repository.findBySetorIgnoreCase(setor.trim()).stream()
                .sorted(Comparator.comparing(Chamado::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public List<ChamadoResponse> buscarPorPrioridade(String nivel) {
        Prioridade prioridade = Prioridade.from(nivel);
        return repository.findByPrioridade(prioridade).stream()
                .sorted(Comparator.comparing(Chamado::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public List<ChamadoResponse> buscarPorTitulo(String texto) {
        return repository.findByTituloContainingIgnoreCase(texto.trim()).stream()
                .sorted(Comparator.comparing(Chamado::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public List<ChamadoResponse> listarCriticos() {
        return repository.findByPrioridadeAndStatusNot(Prioridade.ALTA, StatusChamado.RESOLVIDO).stream()
                .sorted(Comparator.comparing(Chamado::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public ResumoResponse resumo() {
        return new ResumoResponse(
                (int) repository.countByStatus(StatusChamado.ABERTO),
                (int) repository.countByStatus(StatusChamado.EM_ANDAMENTO),
                (int) repository.countByStatus(StatusChamado.RESOLVIDO),
                (int) repository.count());
    }

    @Transactional
    public ChamadoResponse criar(ChamadoRequest request) {
        if (request.id() != null) {
            throw new ParametroInvalidoException(
                    "O id é gerado pelo servidor e não deve ser informado no cadastro.");
        }

        Chamado salvo = repository.save(mapper.toEntity(request));
        return mapper.toResponse(salvo);
    }

    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoRequest request) {
        if (request.id() != null && !request.id().equals(id)) {
            throw new ParametroInvalidoException(
                    "O id informado no corpo (" + request.id() + ") é diferente do id do caminho (" + id + ").");
        }

        Chamado chamado = buscarEntidade(id);
        mapper.aplicarAtualizacao(chamado, request);
        return mapper.toResponse(repository.save(chamado));
    }

    @Transactional
    public void excluir(Long id) {
        Chamado chamado = buscarEntidade(id);
        repository.delete(chamado);
    }

    private Chamado buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }
}
