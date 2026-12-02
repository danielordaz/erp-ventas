package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.ProductoDTO;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Implementación falsa de Inventario para desarrollo local (I2).
 *
 * <p>Devuelve los productos semilla del enunciado. Los precios y el IVA son
 * provisionales hasta que Inventario publique su contrato y su catálogo real.
 * No se activa en Docker.</p>
 */
@Component
@Profile("stub")
public class InventarioStubClient implements InventarioClient {

    private static final Map<Long, ProductoDTO> PRODUCTOS = Map.of(
            1L, new ProductoDTO(1L, "PORT-001", "Portátil 15\"",
                    "Portátil 15\"", new BigDecimal("899.00"), 21, 12, true),
            2L, new ProductoDTO(2L, "MON-024", "Monitor 24\"",
                    "Monitor 24\"", new BigDecimal("149.99"), 21, 6, true),
            3L, new ProductoDTO(3L, "TEC-010", "Teclado",
                    "Teclado", new BigDecimal("29.90"), 10, 40, true),
            4L, new ProductoDTO(4L, "RAT-005", "Ratón inalámbrico",
                    "Ratón inalámbrico", new BigDecimal("19.95"), 21, 35, true),
            5L, new ProductoDTO(5L, "PAP-A4", "Folios A4 500 h.",
                    "Folios A4 500 h.", new BigDecimal("4.50"), 4, 200, true),
            6L, new ProductoDTO(6L, "TON-HP", "Tóner HP",
                    "Tóner HP", new BigDecimal("79.90"), 21, 8, true)
    );

    @Override
    public ProductoDTO obtenerProducto(Long id) {
        ProductoDTO producto = PRODUCTOS.get(id);
        if (producto == null) {
            throw new RecursoNoEncontradoException("No existe el producto con id " + id);
        }
        return producto;
    }
}
