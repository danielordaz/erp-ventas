package es.meseta.erp.ventas.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de venta.
 *
 * <p>Entidad JPA que se guarda en {@code ventas-db}. No se devuelve nunca
 * directamente desde el controller: para eso están los DTOs.</p>
 */
@Entity
@Table(name = "pedido_venta")
public class PedidoVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "comercial_id", nullable = false)
    private Long comercialId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedidoVenta estado;

    @Column(name = "base_imponible", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseImponible;

    @Column(name = "total_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalIva;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(length = 500)
    private String observaciones;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<LineaPedidoVenta> lineas = new ArrayList<>();

    protected PedidoVenta() {
        // Constructor requerido por JPA.
    }

    public PedidoVenta(String numero, LocalDate fecha, Long clienteId, Long comercialId, String observaciones) {
        this.numero = numero;
        this.fecha = fecha;
        this.clienteId = clienteId;
        this.comercialId = comercialId;
        this.observaciones = observaciones;
        this.estado = EstadoPedidoVenta.BORRADOR;
        this.baseImponible = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.totalIva = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Añade una línea al pedido y mantiene la relación bidireccional.
     */
    public void agregarLinea(LineaPedidoVenta linea) {
        linea.setPedido(this);
        this.lineas.add(linea);
    }

    /**
     * Quita una línea del pedido.
     */
    public void quitarLinea(LineaPedidoVenta linea) {
        linea.setPedido(null);
        this.lineas.remove(linea);
    }

    /**
     * Elimina todas las líneas; se usa al reemplazar las líneas en una edición.
     */
    public void limpiarLineas() {
        for (LineaPedidoVenta linea : new ArrayList<>(this.lineas)) {
            linea.setPedido(null);
        }
        this.lineas.clear();
    }

    /**
     * Recalcula base imponible, IVA total y total con BigDecimal y HALF_UP.
     */
    public void recalcularTotales() {
        BigDecimal base = this.lineas.stream()
                .map(LineaPedidoVenta::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal iva = this.lineas.stream()
                .map(LineaPedidoVenta::getImporteIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.baseImponible = base.setScale(2, RoundingMode.HALF_UP);
        this.totalIva = iva.setScale(2, RoundingMode.HALF_UP);
        this.total = this.baseImponible.add(this.totalIva).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getComercialId() {
        return comercialId;
    }

    public void setComercialId(Long comercialId) {
        this.comercialId = comercialId;
    }

    public EstadoPedidoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedidoVenta estado) {
        this.estado = estado;
    }

    public BigDecimal getBaseImponible() {
        return baseImponible;
    }

    public BigDecimal getTotalIva() {
        return totalIva;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<LineaPedidoVenta> getLineas() {
        return lineas;
    }
}
