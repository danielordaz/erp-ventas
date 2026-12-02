package es.meseta.erp.ventas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * Petición para crear o modificar un pedido.
 *
 * <p>El cliente no envía precios, IVA ni descripción: el backend los obtiene
 * de Inventario (I2) al crear cada línea.</p>
 */
public record PedidoRequest(
        @NotNull @Positive Long clienteId,
        @NotNull @Positive Long comercialId,
        LocalDate fecha,
        @Size(max = 500) String observaciones,
        @NotEmpty List<@Valid LineaPedidoRequest> lineas
) {
}
