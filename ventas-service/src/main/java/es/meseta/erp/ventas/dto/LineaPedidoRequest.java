package es.meseta.erp.ventas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Línea de una petición de pedido.
 */
public record LineaPedidoRequest(
        @NotNull @Positive Long productoId,
        @NotNull @Positive Integer cantidad,
        @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal descuento
) {
}
