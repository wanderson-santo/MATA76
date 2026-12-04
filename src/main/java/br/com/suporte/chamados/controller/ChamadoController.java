package br.com.suporte.chamados.controller;

import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.controller.dto.ResumoResponse;
import br.com.suporte.chamados.exception.ParametroInvalidoException;
import br.com.suporte.chamados.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ChamadoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/setor")
    public List<ChamadoResponse> buscarPorSetor(@RequestParam String nome) {
        validarTextoObrigatorio(nome, "nome");
        return service.buscarPorSetor(nome);
    }

    @GetMapping("/prioridade")
    public List<ChamadoResponse> buscarPorPrioridade(@RequestParam String nivel) {
        return service.buscarPorPrioridade(nivel);
    }

    @GetMapping("/busca")
    public List<ChamadoResponse> buscarPorTitulo(@RequestParam String texto) {
        validarTextoObrigatorio(texto, "texto");
        return service.buscarPorTitulo(texto);
    }

    @GetMapping("/criticos")
    public List<ChamadoResponse> listarCriticos() {
        return service.listarCriticos();
    }

    @GetMapping("/resumo")
    public ResumoResponse resumo() {
        return service.resumo();
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody ChamadoRequest request) {
        ChamadoResponse criado = service.criar(request);
        return ResponseEntity.created(URI.create("/chamados/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public ChamadoResponse atualizar(@PathVariable Long id,
                                     @Valid @RequestBody ChamadoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private void validarTextoObrigatorio(String valor, String nomeParametro) {
        if (valor == null || valor.isBlank()) {
            throw new ParametroInvalidoException(
                    "O parâmetro '" + nomeParametro + "' é obrigatório e não pode ser vazio.");
        }
    }
}
