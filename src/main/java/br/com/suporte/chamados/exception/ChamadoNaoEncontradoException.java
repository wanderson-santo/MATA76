package br.com.suporte.chamados.exception;

public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado com id " + id + " não encontrado.");
    }
}
