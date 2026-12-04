package br.com.suporte.chamados.controller.dto;

import br.com.suporte.chamados.model.Prioridade;
import br.com.suporte.chamados.model.StatusChamado;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChamadoDtoTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void desserializaRequestSemId() throws Exception {
        ChamadoRequest request = objectMapper.readValue("""
                {
                  "titulo": "Computador não liga",
                  "solicitante": "Ana Souza",
                  "setor": "TI",
                  "prioridade": "ALTA",
                  "status": "ABERTO"
                }
                """, ChamadoRequest.class);

        assertNull(request.id());
        assertEquals("Computador não liga", request.titulo());
        assertEquals("ALTA", request.prioridade());
        assertEquals("ABERTO", request.status());
    }

    @Test
    void serializaResponseComOsSeisCamposDoContrato() throws Exception {
        ChamadoResponse response = new ChamadoResponse(1L, "Computador não liga",
                "Ana Souza", "TI", Prioridade.ALTA, StatusChamado.ABERTO);

        String json = objectMapper.writeValueAsString(response);

        assertEquals("""
                {"id":1,"titulo":"Computador não liga","solicitante":"Ana Souza","setor":"TI","prioridade":"ALTA","status":"ABERTO"}""",
                json);
    }
}
