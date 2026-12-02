package es.meseta.erp.ventas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Línea de un pedido de venta.
 *
 * <p>Guarda una copia histórica de la descripción, el precio y el IVA del
 * producto en el momento de crear el pedido.</p>
 */
@Entity
@Table(name = "linea_pedido_venta")
public class LineaPedidoVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoVenta pedido;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal descuento;

    @Column(nullable = false)
    private Integer iva;

    protected LineaPedidoVenta() {
        // Constructor requerido por JPA.
    }

    public LineaPedidoVenta(Long productoId, String descripcion, Integer cantidad,
            BigDecimal precioUnitario, BigDecimal descuento, Integer iva) {
        this.productoId = productoId;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.descuento = descuento;
        this.iva = iva;
    }

    /**
     * Importe de la línea: cantidad × precio × (1 − descuento/100),
     * redondeado a 2 decimales con HALF_UP.
     */
    public BigDecimal getImporte() {
        BigDecimal factorDescuento = BigDecimal.ONE.subtract(
                this.descuento.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));

        return this.precioUnitario
                .multiply(BigDecimal.valueOf(this.cantidad))
                .multiply(factorDescuento)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * IVA de la línea calculado sobre el importe con descuento.
     */
    public BigDecimal getImporteIva() {
        return getImporte()
                .multiply(BigDecimal.valueOf(this.iva))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public PedidoVenta getPedido() {
        return pedido;
    }

    public void setPedido(PedidoVenta pedido) {
        this.pedido = pedido;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public Integer getIva() {
        return iva;
    }

    public void setIva(Integer iva) {
        this.iva = iva;
    }
}
