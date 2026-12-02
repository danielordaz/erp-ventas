package es.meseta.erp.ventas.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.ObjectMapper;
import es.meseta.erp.ventas.dto.LineaPedidoRequest;
import es.meseta.erp.ventas.dto.PedidoRequest;
import es.meseta.erp.ventas.dto.PedidoResponse;
import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("stub")
class PedidoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void creaPedidoConLosStubs() throws Exception {
        PedidoRequest request = new PedidoRequest(
                1L,
                2L,
                LocalDate.of(2026, 11, 30),
                "Pedido de integración",
                List.of(new LineaPedidoRequest(2L, 5, BigDecimal.ZERO)));

        MvcResult result = mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        PedidoResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), PedidoResponse.class);

        assertNotNull(response);
        assertEquals(EstadoPedidoVenta.BORRADOR, response.estado());
        assertTrue(response.numero().startsWith("PV-2026-"));
        assertEquals(new BigDecimal("749.95"), response.baseImponible());
        assertEquals(new BigDecimal("157.49"), response.totalIva());
        assertEquals(new BigDecimal("907.44"), response.total());
        assertEquals(1, response.lineas().size());
    }

    @Test
    void clienteLeadDevuelve409() throws Exception {
        PedidoRequest request = new PedidoRequest(
                4L,
                2L,
                LocalDate.of(2026, 11, 30),
                null,
                List.of(new LineaPedidoRequest(2L, 1, BigDecimal.ZERO)));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
