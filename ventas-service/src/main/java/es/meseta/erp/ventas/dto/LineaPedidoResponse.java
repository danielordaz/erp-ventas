package es.meseta.erp.ventas.dto;

import java.math.BigDecimal;

/**
 * Línea de un pedido en una respuesta de la API.
 */
public record LineaPedidoResponse(
        Long id,
        Long productoId,
        String descripcion,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal descuento,
        Integer iva,
        BigDecimal importe
) {
}
