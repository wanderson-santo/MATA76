package br.com.suporte.chamados.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ChamadoAtualizacaoExclusaoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void atualizaChamadoExistenteComHttp200() throws Exception {
        mvc.perform(put("/chamados/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Impressora atualizada",
                                  "solicitante": "Maria Souza",
                                  "setor": "Financeiro",
                                  "prioridade": "MEDIA",
                                  "status": "RESOLVIDO"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Impressora atualizada"))
                .andExpect(jsonPath("$.solicitante").value("Maria Souza"))
                .andExpect(jsonPath("$.prioridade").value("MEDIA"))
                .andExpect(jsonPath("$.status").value("RESOLVIDO"));

        mvc.perform(get("/chamados/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Impressora atualizada"));

        mvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    void aceitaIdDoCorpoIgualAoDoCaminho() throws Exception {
        mvc.perform(put("/chamados/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 3,
                                  "titulo": "Wi-Fi restabelecido",
                                  "solicitante": "João Pereira",
                                  "setor": "Comercial",
                                  "prioridade": "BAIXA",
                                  "status": "RESOLVIDO"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.status").value("RESOLVIDO"));
    }

    @Test
    void retorna404AoAtualizarChamadoInexistente() throws Exception {
        mvc.perform(put("/chamados/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Chamado inexistente",
                                  "solicitante": "Maria",
                                  "setor": "TI",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Chamado com id 999 não encontrado."))
                .andExpect(jsonPath("$.caminho").value("/chamados/999"));
    }

    @Test
    void retorna400AoAtualizarComCorpoInvalido() throws Exception {
        mvc.perform(put("/chamados/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "   ",
                                  "solicitante": "Maria",
                                  "setor": "TI",
                                  "prioridade": "URGENTE",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(containsString("titulo")));
    }

    @Test
    void retorna400QuandoIdDoCorpoDivergeDoCaminho() throws Exception {
        mvc.perform(put("/chamados/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 3,
                                  "titulo": "Título",
                                  "solicitante": "Maria",
                                  "setor": "TI",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("diferente do id do caminho")));
    }

    @Test
    void excluiChamadoComHttp204SemCorpo() throws Exception {
        mvc.perform(delete("/chamados/12"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mvc.perform(get("/chamados/12"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(11)));
    }

    @Test
    void retorna404AoExcluirChamadoInexistente() throws Exception {
        mvc.perform(delete("/chamados/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.caminho").value("/chamados/999"));
    }

    @Test
    void retorna400ParaIdentificadorNaoNumericoEmPutEDelete() throws Exception {
        mvc.perform(put("/chamados/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Título",
                                  "solicitante": "Maria",
                                  "setor": "TI",
                                  "prioridade": "ALTA",
                                  "status": "ABERTO"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/chamados/abc"))
                .andExpect(status().isBadRequest());
    }
}
