package br.com.suporte.chamados.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChamadoConsultaControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listaTodosOsChamados() throws Exception {
        mvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(12)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Computador não liga"))
                .andExpect(jsonPath("$[0].solicitante").value("Ana Souza"))
                .andExpect(jsonPath("$[0].setor").value("TI"))
                .andExpect(jsonPath("$[0].prioridade").value("ALTA"))
                .andExpect(jsonPath("$[0].status").value("ABERTO"));
    }

    @Test
    void consultaChamadoExistente() throws Exception {
        mvc.perform(get("/chamados/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Impressora do Financeiro não imprime"))
                .andExpect(jsonPath("$.solicitante").value("Maria Silva"))
                .andExpect(jsonPath("$.setor").value("Financeiro"))
                .andExpect(jsonPath("$.prioridade").value("ALTA"))
                .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));
    }

    @Test
    void retorna404ParaChamadoInexistente() throws Exception {
        mvc.perform(get("/chamados/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Chamado com id 999 não encontrado."))
                .andExpect(jsonPath("$.caminho").value("/chamados/999"));
    }

    @Test
    void retorna400ParaIdentificadorNaoNumerico() throws Exception {
        mvc.perform(get("/chamados/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Requisição inválida"))
                .andExpect(jsonPath("$.mensagem").value(containsString("abc")))
                .andExpect(jsonPath("$.caminho").value("/chamados/abc"));
    }

    @Test
    void filtraPorSetorIgnorandoCaixa() throws Exception {
        mvc.perform(get("/chamados/setor").param("nome", "financeiro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].setor", everyItem(is("Financeiro"))));
    }

    @Test
    void retornaListaVaziaParaSetorSemChamados() throws Exception {
        mvc.perform(get("/chamados/setor").param("nome", "Juridico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void retorna400ParaSetorAusente() throws Exception {
        mvc.perform(get("/chamados/setor"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("nome")));
    }

    @Test
    void filtraPorPrioridadeIgnorandoCaixa() throws Exception {
        mvc.perform(get("/chamados/prioridade").param("nivel", "alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].prioridade", everyItem(is("ALTA"))));
    }

    @Test
    void retorna400ParaPrioridadeInvalida() throws Exception {
        mvc.perform(get("/chamados/prioridade").param("nivel", "URGENTE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("BAIXA, MEDIA, ALTA")));
    }

    @Test
    void retorna400ParaPrioridadeAusente() throws Exception {
        mvc.perform(get("/chamados/prioridade"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("nivel")));
    }

    @Test
    void buscaPorTituloIgnorandoCaixa() throws Exception {
        MvcResult result = mvc.perform(get("/chamados/busca").param("texto", "IMPRESSORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andReturn();

        JsonNode chamados = objectMapper.readTree(result.getResponse().getContentAsString());
        chamados.forEach(chamado -> assertTrue(
                chamado.get("titulo").asText().toLowerCase(Locale.ROOT).contains("impressora")));
    }

    @Test
    void retornaListaVaziaParaBuscaSemCorrespondencia() throws Exception {
        mvc.perform(get("/chamados/busca").param("texto", "xyz-inexistente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void retorna400ParaBuscaVazia() throws Exception {
        mvc.perform(get("/chamados/busca").param("texto", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("texto")));
    }

    @Test
    void listaApenasChamadosCriticos() throws Exception {
        mvc.perform(get("/chamados/criticos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].prioridade", everyItem(is("ALTA"))))
                .andExpect(jsonPath("$[*].status", everyItem(not("RESOLVIDO"))));
    }

    @Test
    void resumoCoincideComAColecao() throws Exception {
        MvcResult listagem = mvc.perform(get("/chamados")).andReturn();
        JsonNode chamados = objectMapper.readTree(listagem.getResponse().getContentAsString());

        int abertos = 0;
        int emAndamento = 0;
        int resolvidos = 0;
        for (JsonNode chamado : chamados) {
            switch (chamado.get("status").asText()) {
                case "ABERTO" -> abertos++;
                case "EM_ANDAMENTO" -> emAndamento++;
                case "RESOLVIDO" -> resolvidos++;
                default -> throw new AssertionError("Status inesperado: " + chamado.get("status"));
            }
        }

        mvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abertos").value(abertos))
                .andExpect(jsonPath("$.emAndamento").value(emAndamento))
                .andExpect(jsonPath("$.resolvidos").value(resolvidos))
                .andExpect(jsonPath("$.total").value(chamados.size()));
    }
}
