package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.ProductoDTO;

/**
 * Cliente REST hacia Inventario (integración I2).
 */
public interface InventarioClient {

    /**
     * Obtiene un producto por su identificador.
     *
     * @throws es.meseta.erp.ventas.exception.RecursoNoEncontradoException si no existe
     * @throws es.meseta.erp.ventas.exception.ServicioExternoNoDisponibleException si Inventario no responde
     */
    ProductoDTO obtenerProducto(Long id);
}
