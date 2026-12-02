package es.meseta.erp.ventas.repository;

import es.meseta.erp.ventas.model.LineaPedidoVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LineaPedidoVentaRepository extends JpaRepository<LineaPedidoVenta, Long> {
}
