package es.meseta.erp.ventas.service;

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
import es.meseta.erp.ventas.dto.PedidoResumen;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import es.meseta.erp.ventas.exception.ReglaNegocioException;
import es.meseta.erp.ventas.model.ContadorPedido;
import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import es.meseta.erp.ventas.model.LineaPedidoVenta;
import es.meseta.erp.ventas.model.PedidoVenta;
import es.meseta.erp.ventas.repository.ContadorPedidoRepository;
import es.meseta.erp.ventas.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de negocio de los pedidos de venta del paquete A.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ContadorPedidoRepository contadorRepository;
    private final CrmClient crmClient;
    private final RrhhClient rrhhClient;
    private final InventarioClient inventarioClient;
    private final PedidoMapper mapper;

    public PedidoService(PedidoRepository pedidoRepository,
            ContadorPedidoRepository contadorRepository,
            CrmClient crmClient,
            RrhhClient rrhhClient,
            InventarioClient inventarioClient,
            PedidoMapper mapper) {
        this.pedidoRepository = pedidoRepository;
        this.contadorRepository = contadorRepository;
        this.crmClient = crmClient;
        this.rrhhClient = rrhhClient;
        this.inventarioClient = inventarioClient;
        this.mapper = mapper;
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest request) {
        validarLineas(request.lineas());
        validarCliente(request.clienteId());
        validarComercial(request.comercialId());

        LocalDate fecha = request.fecha() != null ? request.fecha() : LocalDate.now();
        String numero = siguienteNumero(fecha.getYear());

        PedidoVenta pedido = new PedidoVenta(
                numero,
                fecha,
                request.clienteId(),
                request.comercialId(),
                request.observaciones());

        agregarLineas(pedido, request.lineas());
        pedido.recalcularTotales();

        return mapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizar(Long id, PedidoRequest request) {
        PedidoVenta pedido = buscar(id);

        if (pedido.getEstado() != EstadoPedidoVenta.BORRADOR) {
            throw new ReglaNegocioException(
                    "Solo se puede editar un pedido en BORRADOR; el pedido " + id
                            + " está en " + pedido.getEstado());
        }

        validarLineas(request.lineas());
        validarCliente(request.clienteId());
        validarComercial(request.comercialId());

        pedido.setClienteId(request.clienteId());
        pedido.setComercialId(request.comercialId());
        pedido.setObservaciones(request.observaciones());
        if (request.fecha() != null) {
            pedido.setFecha(request.fecha());
        }

        pedido.limpiarLineas();
        agregarLineas(pedido, request.lineas());
        pedido.recalcularTotales();

        return mapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResumen> listar(Long clienteId, EstadoPedidoVenta estado,
            Long comercialId, LocalDate desde, LocalDate hasta) {

        Specification<PedidoVenta> spec = Specification.unrestricted();

        if (clienteId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("clienteId"), clienteId));
        }
        if (estado != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("estado"), estado));
        }
        if (comercialId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("comercialId"), comercialId));
        }
        if (desde != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fecha"), desde));
        }
        if (hasta != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("fecha"), hasta));
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "fecha")
                .and(Sort.by(Sort.Direction.DESC, "id"));

        return pedidoRepository.findAll(spec, sort).stream()
                .map(mapper::toResumen)
                .toList();
    }

    private PedidoVenta buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con id " + id));
    }

    private void validarLineas(List<LineaPedidoRequest> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new ReglaNegocioException("El pedido debe tener al menos una línea");
        }
    }

    private void validarCliente(Long clienteId) {
        ClienteDTO cliente = crmClient.obtenerCliente(clienteId);
        if (cliente.estado() != EstadoCliente.ACTIVO) {
            throw new ReglaNegocioException(
                    "El cliente " + clienteId + " no está ACTIVO; estado actual: " + cliente.estado());
        }
    }

    private void validarComercial(Long comercialId) {
        EmpleadoDTO empleado = rrhhClient.obtenerEmpleado(comercialId);
        if (!empleado.activo() || empleado.rol() != RolEmpleado.COMERCIAL) {
            throw new ReglaNegocioException(
                    "El empleado " + comercialId + " no es un comercial activo");
        }
    }

    private void agregarLineas(PedidoVenta pedido, List<LineaPedidoRequest> lineas) {
        for (LineaPedidoRequest lineaRequest : lineas) {
            ProductoDTO producto = inventarioClient.obtenerProducto(lineaRequest.productoId());
            validarProducto(producto);

            BigDecimal descuento = lineaRequest.descuento() != null
                    ? lineaRequest.descuento()
                    : BigDecimal.ZERO;

            if (descuento.compareTo(BigDecimal.ZERO) < 0
                    || descuento.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new ReglaNegocioException("El descuento debe estar entre 0 y 100");
            }

            if (lineaRequest.cantidad() == null || lineaRequest.cantidad() <= 0) {
                throw new ReglaNegocioException("La cantidad debe ser mayor que 0");
            }

            pedido.agregarLinea(new LineaPedidoVenta(
                    producto.id(),
                    descripcionProducto(producto),
                    lineaRequest.cantidad(),
                    producto.precio(),
                    descuento,
                    producto.iva()));
        }
    }

    private void validarProducto(ProductoDTO producto) {
        if (!producto.activo()) {
            throw new ReglaNegocioException("El producto " + producto.id() + " no está activo");
        }
        if (producto.precio() == null || producto.precio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El producto " + producto.id() + " no tiene un precio válido");
        }
        if (producto.iva() == null
                || (producto.iva() != 4 && producto.iva() != 10 && producto.iva() != 21)) {
            throw new ReglaNegocioException("El producto " + producto.id() + " tiene un IVA no válido");
        }
    }

    private String descripcionProducto(ProductoDTO producto) {
        if (producto.descripcion() != null && !producto.descripcion().isBlank()) {
            return producto.descripcion();
        }
        if (producto.nombre() != null && !producto.nombre().isBlank()) {
            return producto.nombre();
        }
        return "Producto " + producto.id();
    }

    /**
     * Genera PV-AAAA-NNNN dentro de la misma transacción del pedido.
     */
    private String siguienteNumero(int anio) {
        ContadorPedido contador = contadorRepository.buscarConBloqueo(anio)
                .orElseGet(() -> contadorRepository.saveAndFlush(new ContadorPedido(anio)));

        contador.incrementar();
        contadorRepository.save(contador);

        return String.format("PV-%d-%04d", anio, contador.getUltimoNumero());
    }
}
