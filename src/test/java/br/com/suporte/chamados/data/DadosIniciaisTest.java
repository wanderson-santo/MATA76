package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import br.com.suporte.chamados.repository.ChamadoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class DadosIniciaisTest {

    @Autowired
    private ChamadoRepository repository;

    @Autowired
    private DadosIniciais dadosIniciais;

    @Test
    void carregaDozeChamadosComCoberturaExigida() {
        List<Chamado> chamados = repository.findAll();

        assertEquals(12, chamados.size());
        assertEquals(12, chamados.stream().map(Chamado::getId).distinct().count());

        assertEquals(Set.of("Financeiro", "Recursos Humanos", "TI", "Comercial"),
                chamados.stream().map(Chamado::getSetor).collect(Collectors.toSet()));
        assertEquals(EnumSet.allOf(Prioridade.class),
                chamados.stream().map(Chamado::getPrioridade).collect(Collectors.toSet()));
        assertEquals(EnumSet.allOf(StatusChamado.class),
                chamados.stream().map(Chamado::getStatus).collect(Collectors.toSet()));

        assertTrue(contemTitulo(chamados, "computador"));
        assertTrue(contemTitulo(chamados, "impressora"));
        assertTrue(contemTitulo(chamados, "rede"));
        assertTrue(contemTitulo(chamados, "sistema"));
        assertTrue(contemTitulo(chamados, "conta"));

        long criticos = chamados.stream()
                .filter(chamado -> chamado.getPrioridade() == Prioridade.ALTA)
                .filter(chamado -> chamado.getStatus() != StatusChamado.RESOLVIDO)
                .count();
        assertTrue(criticos >= 4);
    }

    @Test
    void segundaExecucaoNaoDuplicaNemRemoveDadosDoUsuario() {
        Chamado doUsuario = repository.save(new Chamado(
                "Chamado cadastrado pelo usuário", "Usuário", "TI",
                Prioridade.MEDIA, StatusChamado.ABERTO));

        dadosIniciais.run(null);

        assertEquals(13, repository.count());
        assertTrue(repository.findById(doUsuario.getId()).isPresent());
    }

    private boolean contemTitulo(List<Chamado> chamados, String termo) {
        return chamados.stream()
                .anyMatch(chamado -> chamado.getTitulo().toLowerCase(Locale.ROOT).contains(termo));
    }
}
