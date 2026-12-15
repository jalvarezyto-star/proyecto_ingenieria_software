package pe.unsa.autotaller.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.unsa.autotaller.model.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByOrden_IdOrderByFechaPagoAsc(Long ordenId);
    List<Pago> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta);
    List<Pago> findByOrden_IdIn(List<Long> ordenIds);
    @Query("select coalesce(sum(p.monto), 0) from Pago p where p.orden.id = :ordenId")
    java.math.BigDecimal totalPagado(@Param("ordenId") Long ordenId);
}
