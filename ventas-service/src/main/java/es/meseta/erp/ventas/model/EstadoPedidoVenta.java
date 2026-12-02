package es.meseta.erp.ventas.model;

/**
 * Ciclo de vida de un pedido de venta.
 */
public enum EstadoPedidoVenta {
    BORRADOR,
    CONFIRMADO,
    SERVIDO,
    FACTURADO,
    CANCELADO
}
