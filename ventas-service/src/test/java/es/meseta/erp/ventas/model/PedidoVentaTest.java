package es.meseta.erp.ventas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PedidoVentaTest {

    @Test
    void calculaTotalesConVariasLineas() {
        PedidoVenta pedido = new PedidoVenta(
                "PV-2026-0001", LocalDate.of(2026, 11, 30), 1L, 2L, "Pedido de prueba");

        LineaPedidoVenta monitor = new LineaPedidoVenta(
                2L, "Monitor 24\"", 5, new BigDecimal("149.99"), new BigDecimal("0"), 21);
        LineaPedidoVenta teclado = new LineaPedidoVenta(
                3L, "Teclado", 2, new BigDecimal("29.90"), new BigDecimal("10"), 10);

        pedido.agregarLinea(monitor);
        pedido.agregarLinea(teclado);
        pedido.recalcularTotales();

        assertMoney("749.95", monitor.getImporte());
        assertMoney("157.49", monitor.getImporteIva());
        assertMoney("53.82", teclado.getImporte());
        assertMoney("5.38", teclado.getImporteIva());
        assertMoney("803.77", pedido.getBaseImponible());
        assertMoney("162.87", pedido.getTotalIva());
        assertMoney("966.64", pedido.getTotal());
    }

    @Test
    void redondeaElImporteConHalfUp() {
        LineaPedidoVenta linea = new LineaPedidoVenta(
                1L, "Producto barato", 1, new BigDecimal("0.05"), new BigDecimal("10"), 21);

        assertMoney("0.05", linea.getImporte());
    }

    @Test
    void unPedidoSinLineasTieneTotalesCero() {
        PedidoVenta pedido = new PedidoVenta(
                "PV-2026-0002", LocalDate.of(2026, 11, 30), 1L, 2L, null);

        pedido.recalcularTotales();

        assertMoney("0.00", pedido.getBaseImponible());
        assertMoney("0.00", pedido.getTotalIva());
        assertMoney("0.00", pedido.getTotal());
    }

    @Test
    void agregarLineaMantieneLaRelacionBidireccional() {
        PedidoVenta pedido = new PedidoVenta(
                "PV-2026-0003", LocalDate.of(2026, 11, 30), 1L, 2L, null);
        LineaPedidoVenta linea = new LineaPedidoVenta(
                2L, "Monitor 24\"", 1, new BigDecimal("149.99"), BigDecimal.ZERO, 21);

        pedido.agregarLinea(linea);

        assertEquals(1, pedido.getLineas().size());
        assertSame(pedido, linea.getPedido());
    }

    private static void assertMoney(String esperado, BigDecimal actual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(actual),
                () -> "Esperado " + esperado + " pero fue " + actual);
    }
}
