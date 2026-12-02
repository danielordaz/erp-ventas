package es.meseta.erp.ventas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.meseta.erp.ventas.client.CrmClient;
import es.meseta.erp.ventas.client.InventarioClient;
import es.meseta.erp.ventas.client.RrhhClient;
import es.meseta.erp.ventas.client.dto.ClienteDTO;
import es.meseta.erp.ventas.client.dto.EmpleadoDTO;
import es.meseta.erp.ventas.client.dto.EstadoCliente;
import es.meseta.erp.ventas.client.dto.ProductoDTO;
import es.meseta.erp.ventas.client.dto.RolEmpleado;
import es.meseta.erp.ventas.dto.LineaPedidoRequest;
import es.meseta.erp.ventas.dto.PedidoRequest;
import es.meseta.erp.ventas.dto.PedidoResponse;
import es.meseta.erp.ventas.exception.ReglaNegocioException;
import es.meseta.erp.ventas.model.ContadorPedido;
import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import es.meseta.erp.ventas.model.PedidoVenta;
import es.meseta.erp.ventas.repository.ContadorPedidoRepository;
import es.meseta.erp.ventas.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ContadorPedidoRepository contadorRepository;

    @Mock
    private CrmClient crmClient;

    @Mock
    private RrhhClient rrhhClient;

    @Mock
    private InventarioClient inventarioClient;

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService(
                pedidoRepository,
                contadorRepository,
                crmClient,
                rrhhClient,
                inventarioClient,
                new PedidoMapper());
    }

    @Test
    void creaPedidoYCalculaTotalesCopiandoDatosDelProducto() {
        when(crmClient.obtenerCliente(1L)).thenReturn(
                new ClienteDTO(1L, "B12345678", "Talleres Duero", EstadoCliente.ACTIVO, 2L));
        when(rrhhClient.obtenerEmpleado(2L)).thenReturn(
                new EmpleadoDTO(2L, "Lucía Pardo Martín", RolEmpleado.COMERCIAL, true));
        when(inventarioClient.obtenerProducto(2L)).thenReturn(
                new ProductoDTO(2L, "MON-024", "Monitor 24\"", "Monitor 24\"",
                        new BigDecimal("149.99"), 21, 6, true));

        when(contadorRepository.buscarConBloqueo(2026)).thenReturn(Optional.empty());
        when(contadorRepository.saveAndFlush(any(ContadorPedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(contadorRepository.save(any(ContadorPedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(pedidoRepository.save(any(PedidoVenta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PedidoRequest request = new PedidoRequest(
                1L,
                2L,
                LocalDate.of(2026, 11, 30),
                "Pedido de prueba",
                List.of(new LineaPedidoRequest(2L, 5, BigDecimal.ZERO)));

        PedidoResponse response = pedidoService.crear(request);

        assertEquals("PV-2026-0001", response.numero());
        assertEquals(EstadoPedidoVenta.BORRADOR, response.estado());
        assertEquals(new BigDecimal("749.95"), response.baseImponible());
        assertEquals(new BigDecimal("157.49"), response.totalIva());
        assertEquals(new BigDecimal("907.44"), response.total());
        assertEquals(1, response.lineas().size());
        assertEquals("Monitor 24\"", response.lineas().getFirst().descripcion());
        assertEquals(new BigDecimal("149.99"), response.lineas().getFirst().precioUnitario());
        assertEquals(21, response.lineas().getFirst().iva());
        assertEquals(new BigDecimal("749.95"), response.lineas().getFirst().importe());
    }

    @Test
    void rechazaClienteNoActivo() {
        when(crmClient.obtenerCliente(1L)).thenReturn(
                new ClienteDTO(1L, "B12345678", "Talleres Duero", EstadoCliente.LEAD, 2L));

        PedidoRequest request = new PedidoRequest(
                1L, 2L, null, null,
                List.of(new LineaPedidoRequest(2L, 1, BigDecimal.ZERO)));

        assertThrows(ReglaNegocioException.class, () -> pedidoService.crear(request));

        verify(pedidoRepository, never()).save(any());
        verify(rrhhClient, never()).obtenerEmpleado(any());
    }

    @Test
    void rechazaEmpleadoQueNoEsComercial() {
        when(crmClient.obtenerCliente(1L)).thenReturn(
                new ClienteDTO(1L, "B12345678", "Talleres Duero", EstadoCliente.ACTIVO, 2L));
        when(rrhhClient.obtenerEmpleado(2L)).thenReturn(
                new EmpleadoDTO(2L, "Andrés Rojo Calvo", RolEmpleado.ALMACEN, true));

        PedidoRequest request = new PedidoRequest(
                1L, 2L, null, null,
                List.of(new LineaPedidoRequest(2L, 1, BigDecimal.ZERO)));

        assertThrows(ReglaNegocioException.class, () -> pedidoService.crear(request));

        verify(pedidoRepository, never()).save(any());
        verify(inventarioClient, never()).obtenerProducto(any());
    }

    @Test
    void noPermiteEditarUnPedidoQueNoEstaEnBorrador() {
        PedidoVenta pedido = new PedidoVenta(
                "PV-2026-0001", LocalDate.of(2026, 11, 30), 1L, 2L, null);
        pedido.setEstado(EstadoPedidoVenta.CONFIRMADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        PedidoRequest request = new PedidoRequest(
                1L, 2L, null, null,
                List.of(new LineaPedidoRequest(2L, 1, BigDecimal.ZERO)));

        assertThrows(ReglaNegocioException.class, () -> pedidoService.actualizar(1L, request));

        verify(pedidoRepository, never()).save(any());
        verify(crmClient, never()).obtenerCliente(any());
    }
}
