package es.meseta.erp.ventas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Contador de numeración de pedidos por año.
 *
 * <p>Se bloquea con {@code PESSIMISTIC_WRITE} al generar el siguiente número
 * para evitar duplicados. Al participar en la misma transacción que el pedido,
 * un fallo posterior revierte también el incremento y no deja huecos.</p>
 */
@Entity
@Table(name = "contador_pedido")
public class ContadorPedido {

    @Id
    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero;

    protected ContadorPedido() {
        // Constructor requerido por JPA.
    }

    public ContadorPedido(Integer anio) {
        this.anio = anio;
        this.ultimoNumero = 0L;
    }

    public void incrementar() {
        this.ultimoNumero++;
    }

    public Integer getAnio() {
        return anio;
    }

    public Long getUltimoNumero() {
        return ultimoNumero;
    }
}
