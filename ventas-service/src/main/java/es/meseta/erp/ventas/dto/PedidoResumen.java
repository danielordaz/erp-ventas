package es.meseta.erp.ventas.dto;

import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Versión reducida de un pedido para los listados.
 */
public record PedidoResumen(
        Long id,
        String numero,
        LocalDate fecha,
        Long clienteId,
        Long comercialId,
        EstadoPedidoVenta estado,
        BigDecimal total
) {
}
