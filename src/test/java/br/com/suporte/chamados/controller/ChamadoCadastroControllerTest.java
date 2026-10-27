package br.com.suporte.chamados.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ChamadoCadastroControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void cadastraChamadoValidoERetorna201ComLocation() throws Exception {
        MvcResult result = mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Impressora não funciona",
                                  "solicitante": "Maria Silva",
                                  "setor": "Financeiro",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Impressora não funciona"))
                .andExpect(jsonPath("$.solicitante").value("Maria Silva"))
                .andExpect(jsonPath("$.setor").value("Financeiro"))
                .andExpect(jsonPath("$.prioridade").value("ALTA"))
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andReturn();

        JsonNode criado = objectMapper.readTree(result.getResponse().getContentAsString());
        long id = criado.get("id").asLong();

        assertEquals("/chamados/" + id, result.getResponse().getHeader("Location"));

        mvc.perform(get("/chamados/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Impressora não funciona"));
    }

    @Test
    void geraIdentificadoresSequenciais() throws Exception {
        long primeiroId = cadastrar("Primeiro chamado de teste");
        long segundoId = cadastrar("Segundo chamado de teste");

        assertEquals(primeiroId + 1, segundoId);
    }

    @Test
    void rejeitaIdEnviadoPeloCliente() throws Exception {
        int quantidadeAntes = quantidadeDeChamados();

        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 999,
                                  "titulo": "Chamado com id indevido",
                                  "solicitante": "Maria Silva",
                                  "setor": "Financeiro",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("gerado pelo servidor")));

        assertEquals(quantidadeAntes, quantidadeDeChamados());
    }

    @Test
    void rejeitaCamposObrigatoriosAusentes() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("titulo")))
                .andExpect(jsonPath("$.mensagem").value(containsString("solicitante")))
                .andExpect(jsonPath("$.mensagem").value(containsString("setor")))
                .andExpect(jsonPath("$.mensagem").value(containsString("prioridade")))
                .andExpect(jsonPath("$.mensagem").value(containsString("status")));
    }

    @Test
    void rejeitaCamposTextuaisEmBranco() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "   ",
                                  "solicitante": "",
                                  "setor": "  ",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("titulo")))
                .andExpect(jsonPath("$.mensagem").value(containsString("solicitante")))
                .andExpect(jsonPath("$.mensagem").value(containsString("setor")));
    }

    @Test
    void rejeitaPrioridadeInvalidaNoCorpo() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Chamado com prioridade inválida",
                                  "solicitante": "Maria Silva",
                                  "setor": "Financeiro",
                                  "prioridade": "URGENTE",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("BAIXA, MEDIA, ALTA")));
    }

    @Test
    void rejeitaStatusInvalidoNoCorpo() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Chamado com status inválido",
                                  "solicitante": "Maria Silva",
                                  "setor": "Financeiro",
                                  "prioridade": "ALTA",
                                  "status": "PENDENTE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("ABERTO, EM_ANDAMENTO, RESOLVIDO")));
    }

    @Test
    void rejeitaJsonMalformado() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"titulo\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("Corpo da requisição inválido")));
    }

    @Test
    void rejeitaCorpoAusente() throws Exception {
        mvc.perform(post("/chamados").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("Corpo da requisição inválido")));
    }

    private long cadastrar(String titulo) throws Exception {
        String json = """
                {
                  "titulo": "%s",
                  "solicitante": "Solicitante de teste",
                  "setor": "TI",
                  "prioridade": "MEDIA",
                  "status": "ABERTO"
                }
                """.formatted(titulo);

        MvcResult result = mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private int quantidadeDeChamados() throws Exception {
        MvcResult result = mvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).size();
    }
}
