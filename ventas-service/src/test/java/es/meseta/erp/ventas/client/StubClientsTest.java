package es.meseta.erp.ventas.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.meseta.erp.ventas.client.dto.EstadoCliente;
import es.meseta.erp.ventas.client.dto.RolEmpleado;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class StubClientsTest {

    private final CrmStubClient crm = new CrmStubClient();
    private final RrhhStubClient rrhh = new RrhhStubClient();
    private final InventarioStubClient inventario = new InventarioStubClient();

    @Test
    void crmDevuelveClientesSemilla() {
        assertEquals(EstadoCliente.ACTIVO, crm.obtenerCliente(1L).estado());
        assertEquals(EstadoCliente.LEAD, crm.obtenerCliente(4L).estado());
        assertEquals("Talleres Duero", crm.obtenerCliente(1L).razonSocial());
    }

    @Test
    void crmDevuelve404SiElClienteNoExiste() {
        assertThrows(RecursoNoEncontradoException.class, () -> crm.obtenerCliente(99L));
    }

    @Test
    void rrhhDevuelveRolesSemilla() {
        assertEquals(RolEmpleado.COMERCIAL, rrhh.obtenerEmpleado(2L).rol());
        assertEquals(RolEmpleado.COMPRAS, rrhh.obtenerEmpleado(5L).rol());
        assertTrue(rrhh.obtenerEmpleado(2L).activo());
    }

    @Test
    void rrhhDevuelve404SiElEmpleadoNoExiste() {
        assertThrows(RecursoNoEncontradoException.class, () -> rrhh.obtenerEmpleado(99L));
    }

    @Test
    void inventarioDevuelvePrecioEivaDelMonitor() {
        var monitor = inventario.obtenerProducto(2L);
        assertEquals("MON-024", monitor.sku());
        assertEquals(new BigDecimal("149.99"), monitor.precio());
        assertEquals(21, monitor.iva());
        assertEquals(6, monitor.stockActual());
    }

    @Test
    void inventarioDevuelve404SiElProductoNoExiste() {
        assertThrows(RecursoNoEncontradoException.class, () -> inventario.obtenerProducto(99L));
    }
}
