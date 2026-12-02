package es.meseta.erp.ventas.repository;

import es.meseta.erp.ventas.model.EstadoPedidoVenta;
import es.meseta.erp.ventas.model.PedidoVenta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoVenta, Long>,
        JpaSpecificationExecutor<PedidoVenta> {

    List<PedidoVenta> findByClienteId(Long clienteId);

    List<PedidoVenta> findByComercialId(Long comercialId);

    List<PedidoVenta> findByEstado(EstadoPedidoVenta estado);

    boolean existsByNumero(String numero);

    long countByEstado(EstadoPedidoVenta estado);
}
