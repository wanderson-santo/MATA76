package br.com.suporte.chamados.data;

import br.com.suporte.chamados.model.Chamado;
import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DadosIniciaisTest {

    @Autowired
    private ChamadoStore store;

    @Test
    void carregaDozeChamadosComCoberturaExigida() {
        List<Chamado> chamados = store.listar();

        assertEquals(12, chamados.size());
        assertEquals(12, chamados.stream().map(Chamado::id).distinct().count());

        assertEquals(Set.of("Financeiro", "Recursos Humanos", "TI", "Comercial"),
                chamados.stream().map(Chamado::setor).collect(Collectors.toSet()));
        assertEquals(EnumSet.allOf(Prioridade.class),
                chamados.stream().map(Chamado::prioridade).collect(Collectors.toSet()));
        assertEquals(EnumSet.allOf(StatusChamado.class),
                chamados.stream().map(Chamado::status).collect(Collectors.toSet()));

        assertTrue(contemTitulo(chamados, "computador"));
        assertTrue(contemTitulo(chamados, "impressora"));
        assertTrue(contemTitulo(chamados, "rede"));
        assertTrue(contemTitulo(chamados, "sistema"));
        assertTrue(contemTitulo(chamados, "conta"));

        long criticos = chamados.stream()
                .filter(chamado -> chamado.prioridade() == Prioridade.ALTA)
                .filter(chamado -> chamado.status() != StatusChamado.RESOLVIDO)
                .count();
        assertTrue(criticos >= 4);
    }

    private boolean contemTitulo(List<Chamado> chamados, String termo) {
        return chamados.stream()
                .anyMatch(chamado -> chamado.titulo().toLowerCase(Locale.ROOT).contains(termo));
    }
}
