package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais {

    private final ChamadoStore store;

    public DadosIniciais(ChamadoStore store) {
        this.store = store;
    }

    @PostConstruct
    public void carregar() {
        store.adicionar("Computador não liga", "Ana Souza", "TI",
                Prioridade.ALTA, StatusChamado.ABERTO);
        store.adicionar("Impressora do Financeiro não imprime", "Maria Silva", "Financeiro",
                Prioridade.ALTA, StatusChamado.EM_ANDAMENTO);
        store.adicionar("Sem acesso à rede Wi-Fi", "João Pereira", "Comercial",
                Prioridade.MEDIA, StatusChamado.ABERTO);
        store.adicionar("Solicitação de nova conta de e-mail", "Carla Mendes", "Recursos Humanos",
                Prioridade.BAIXA, StatusChamado.ABERTO);
        store.adicionar("Sistema de folha de pagamento indisponível", "Bruno Lima", "Recursos Humanos",
                Prioridade.ALTA, StatusChamado.EM_ANDAMENTO);
        store.adicionar("Impressora emitindo ruído", "Fernanda Rocha", "Comercial",
                Prioridade.BAIXA, StatusChamado.RESOLVIDO);
        store.adicionar("Computador lento ao abrir planilhas", "Paulo Alves", "Financeiro",
                Prioridade.MEDIA, StatusChamado.EM_ANDAMENTO);
        store.adicionar("Redefinição de senha do sistema interno", "Juliana Castro", "TI",
                Prioridade.MEDIA, StatusChamado.RESOLVIDO);
        store.adicionar("Cabo de rede danificado", "Ricardo Nunes", "Comercial",
                Prioridade.ALTA, StatusChamado.RESOLVIDO);
        store.adicionar("Erro ao acessar o sistema de vendas", "Patrícia Gomes", "Comercial",
                Prioridade.ALTA, StatusChamado.ABERTO);
        store.adicionar("Troca de toner da impressora", "Lucas Martins", "Financeiro",
                Prioridade.BAIXA, StatusChamado.EM_ANDAMENTO);
        store.adicionar("Conta de acesso bloqueada", "Sofia Ribeiro", "Recursos Humanos",
                Prioridade.MEDIA, StatusChamado.ABERTO);
    }
}
