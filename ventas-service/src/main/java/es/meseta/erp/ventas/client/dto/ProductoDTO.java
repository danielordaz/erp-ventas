package es.meseta.erp.ventas.client.dto;

import java.math.BigDecimal;

/**
 * Producto tal y como lo devuelve Inventario (I2).
 *
 * <p>DTO provisional: los nombres exactos se ajustarán cuando Inventario
 * publique su contrato OpenAPI. El precio y el IVA son los que se copian a la
 * línea del pedido.</p>
 */
public record ProductoDTO(
        Long id,
        String sku,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer iva,
        Integer stockActual,
        boolean activo
) {
}
