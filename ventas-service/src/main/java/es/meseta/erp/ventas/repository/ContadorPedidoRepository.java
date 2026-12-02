package es.meseta.erp.ventas.repository;

import es.meseta.erp.ventas.model.ContadorPedido;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ContadorPedidoRepository extends JpaRepository<ContadorPedido, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ContadorPedido c where c.anio = :anio")
    Optional<ContadorPedido> buscarConBloqueo(@Param("anio") Integer anio);
}
