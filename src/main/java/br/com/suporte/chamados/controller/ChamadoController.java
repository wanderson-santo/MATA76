package br.com.suporte.chamados.controller;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ResumoResponse;
import br.com.suporte.chamados.data.ChamadoStore;
import br.com.suporte.chamados.exception.ChamadoNaoEncontradoException;
import br.com.suporte.chamados.exception.ParametroInvalidoException;
import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoStore store;

    public ChamadoController(ChamadoStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Chamado> listar() {
        return store.listar();
    }

    @GetMapping("/{id}")
    public Chamado buscarPorId(@PathVariable Long id) {
        return store.buscarPorId(id)
                .orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    @GetMapping("/setor")
    public List<Chamado> buscarPorSetor(@RequestParam String nome) {
        validarTextoObrigatorio(nome, "nome");
        String setor = nome.trim();
        return store.listar().stream()
                .filter(chamado -> chamado.setor().equalsIgnoreCase(setor))
                .toList();
    }

    @GetMapping("/prioridade")
    public List<Chamado> buscarPorPrioridade(@RequestParam String nivel) {
        Prioridade prioridade = Prioridade.from(nivel);
        return store.listar().stream()
                .filter(chamado -> chamado.prioridade() == prioridade)
                .toList();
    }

    @GetMapping("/busca")
    public List<Chamado> buscarPorTitulo(@RequestParam String texto) {
        validarTextoObrigatorio(texto, "texto");
        String termo = texto.trim().toLowerCase(Locale.ROOT);
        return store.listar().stream()
                .filter(chamado -> chamado.titulo().toLowerCase(Locale.ROOT).contains(termo))
                .toList();
    }

    @GetMapping("/criticos")
    public List<Chamado> listarCriticos() {
        return store.listar().stream()
                .filter(chamado -> chamado.prioridade() == Prioridade.ALTA)
                .filter(chamado -> chamado.status() != StatusChamado.RESOLVIDO)
                .toList();
    }

    @GetMapping("/resumo")
    public ResumoResponse resumo() {
        List<Chamado> chamados = store.listar();
        Map<StatusChamado, Long> contagem = chamados.stream()
                .collect(Collectors.groupingBy(Chamado::status, Collectors.counting()));

        return new ResumoResponse(
                contagem.getOrDefault(StatusChamado.ABERTO, 0L).intValue(),
                contagem.getOrDefault(StatusChamado.EM_ANDAMENTO, 0L).intValue(),
                contagem.getOrDefault(StatusChamado.RESOLVIDO, 0L).intValue(),
                chamados.size());
    }

    @PostMapping
    public ResponseEntity<Chamado> criar(@Valid @RequestBody ChamadoRequest request) {
        if (request.id() != null) {
            throw new ParametroInvalidoException(
                    "O id é gerado pelo servidor e não deve ser informado no cadastro.");
        }

        Chamado criado = store.adicionar(
                request.titulo().trim(),
                request.solicitante().trim(),
                request.setor().trim(),
                Prioridade.from(request.prioridade()),
                StatusChamado.from(request.status()));

        return ResponseEntity.created(URI.create("/chamados/" + criado.id())).body(criado);
    }

    private void validarTextoObrigatorio(String valor, String nomeParametro) {
        if (valor == null || valor.isBlank()) {
            throw new ParametroInvalidoException(
                    "O parâmetro '" + nomeParametro + "' é obrigatório e não pode ser vazio.");
        }
    }
}
