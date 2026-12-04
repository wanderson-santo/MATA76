package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import br.com.suporte.chamados.repository.ChamadoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DadosIniciais implements ApplicationRunner {

    private final ChamadoRepository repository;

    public DadosIniciais(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                new Chamado("Computador não liga", "Ana Souza", "TI",
                        Prioridade.ALTA, StatusChamado.ABERTO),
                new Chamado("Impressora do Financeiro não imprime", "Maria Silva", "Financeiro",
                        Prioridade.ALTA, StatusChamado.EM_ANDAMENTO),
                new Chamado("Sem acesso à rede Wi-Fi", "João Pereira", "Comercial",
                        Prioridade.MEDIA, StatusChamado.ABERTO),
                new Chamado("Solicitação de nova conta de e-mail", "Carla Mendes", "Recursos Humanos",
                        Prioridade.BAIXA, StatusChamado.ABERTO),
                new Chamado("Sistema de folha de pagamento indisponível", "Bruno Lima", "Recursos Humanos",
                        Prioridade.ALTA, StatusChamado.EM_ANDAMENTO),
                new Chamado("Impressora emitindo ruído", "Fernanda Rocha", "Comercial",
                        Prioridade.BAIXA, StatusChamado.RESOLVIDO),
                new Chamado("Computador lento ao abrir planilhas", "Paulo Alves", "Financeiro",
                        Prioridade.MEDIA, StatusChamado.EM_ANDAMENTO),
                new Chamado("Redefinição de senha do sistema interno", "Juliana Castro", "TI",
                        Prioridade.MEDIA, StatusChamado.RESOLVIDO),
                new Chamado("Cabo de rede danificado", "Ricardo Nunes", "Comercial",
                        Prioridade.ALTA, StatusChamado.RESOLVIDO),
                new Chamado("Erro ao acessar o sistema de vendas", "Patrícia Gomes", "Comercial",
                        Prioridade.ALTA, StatusChamado.ABERTO),
                new Chamado("Troca de toner da impressora", "Lucas Martins", "Financeiro",
                        Prioridade.BAIXA, StatusChamado.EM_ANDAMENTO),
                new Chamado("Conta de acesso bloqueada", "Sofia Ribeiro", "Recursos Humanos",
                        Prioridade.MEDIA, StatusChamado.ABERTO)
        ));
    }
}
