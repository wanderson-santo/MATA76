package br.com.suporte.chamados.data;

import br.com.suporte.chamados.ChamadosApplication;
import br.com.suporte.chamados.controller.dto.ChamadoRequest;
import br.com.suporte.chamados.controller.dto.ChamadoResponse;
import br.com.suporte.chamados.model.StatusChamado;
import br.com.suporte.chamados.repository.ChamadoRepository;
import br.com.suporte.chamados.service.ChamadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenciaReinicioTest {

    @TempDir
    Path tempDir;

    @Test
    void dadosPermanecemAposReiniciarAplicacaoComBancoDeArquivo() {
        String url = "jdbc:h2:file:" + tempDir.resolve("chamados").toAbsolutePath()
                + ";MODE=PostgreSQL;DB_CLOSE_ON_EXIT=FALSE";

        Long criadoId;
        try (ConfigurableApplicationContext contexto = iniciar(url)) {
            ChamadoService service = contexto.getBean(ChamadoService.class);
            ChamadoRepository repository = contexto.getBean(ChamadoRepository.class);

            assertEquals(12, repository.count());

            ChamadoResponse criado = service.criar(new ChamadoRequest(null,
                    "Chamado persistente", "Maria", "Financeiro", "ALTA", "ABERTO"));
            criadoId = criado.id();

            service.atualizar(criadoId, new ChamadoRequest(null,
                    "Chamado persistente atualizado", "Maria", "Financeiro", "MEDIA", "RESOLVIDO"));

            service.excluir(12L);
            assertFalse(repository.existsById(12L));
        }

        try (ConfigurableApplicationContext contexto = iniciar(url)) {
            ChamadoService service = contexto.getBean(ChamadoService.class);
            ChamadoRepository repository = contexto.getBean(ChamadoRepository.class);

            ChamadoResponse encontrado = service.buscarPorId(criadoId);
            assertEquals("Chamado persistente atualizado", encontrado.titulo());
            assertEquals(StatusChamado.RESOLVIDO, encontrado.status());
            assertFalse(repository.existsById(12L));
            assertEquals(12, repository.count());
        }
    }

    private ConfigurableApplicationContext iniciar(String url) {
        return new SpringApplicationBuilder(ChamadosApplication.class)
                .web(WebApplicationType.NONE)
                .run(
                        "--spring.datasource.url=" + url,
                        "--spring.datasource.driver-class-name=org.h2.Driver",
                        "--spring.datasource.username=sa",
                        "--spring.datasource.password=",
                        "--spring.jpa.hibernate.ddl-auto=update",
                        "--spring.jpa.open-in-view=false",
                        "--spring.main.banner-mode=off",
                        "--logging.level.root=WARN");
    }
}
