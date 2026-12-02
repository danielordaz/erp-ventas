package es.meseta.erp.ventas.service;

import es.meseta.erp.ventas.dto.LineaPedidoResponse;
import es.meseta.erp.ventas.dto.PedidoResponse;
import es.meseta.erp.ventas.dto.PedidoResumen;
import es.meseta.erp.ventas.model.LineaPedidoVenta;
import es.meseta.erp.ventas.model.PedidoVenta;
import org.springframework.stereotype.Component;

/**
 * Convierte entidades JPA en DTOs de la API.
 */
@Component
public class PedidoMapper {

    public PedidoResponse toResponse(PedidoVenta pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getNumero(),
                pedido.getFecha(),
                pedido.getClienteId(),
                pedido.getComercialId(),
                pedido.getEstado(),
                pedido.getBaseImponible(),
                pedido.getTotalIva(),
                pedido.getTotal(),
                pedido.getObservaciones(),
                pedido.getLineas().stream().map(this::toLinea).toList()
        );
    }

    public PedidoResumen toResumen(PedidoVenta pedido) {
        return new PedidoResumen(
                pedido.getId(),
                pedido.getNumero(),
                pedido.getFecha(),
                pedido.getClienteId(),
                pedido.getComercialId(),
                pedido.getEstado(),
                pedido.getTotal()
        );
    }

    private LineaPedidoResponse toLinea(LineaPedidoVenta linea) {
        return new LineaPedidoResponse(
                linea.getId(),
                linea.getProductoId(),
                linea.getDescripcion(),
                linea.getCantidad(),
                linea.getPrecioUnitario(),
                linea.getDescuento(),
                linea.getIva(),
                linea.getImporte()
        );
    }
}
