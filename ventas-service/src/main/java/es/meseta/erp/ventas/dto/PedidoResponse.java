package es.meseta.erp.ventas.dto;

import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta completa de un pedido, con sus líneas.
 */
public record PedidoResponse(
        Long id,
        String numero,
        LocalDate fecha,
        Long clienteId,
        Long comercialId,
        EstadoPedidoVenta estado,
        BigDecimal baseImponible,
        BigDecimal totalIva,
        BigDecimal total,
        String observaciones,
        List<LineaPedidoResponse> lineas
) {
}
