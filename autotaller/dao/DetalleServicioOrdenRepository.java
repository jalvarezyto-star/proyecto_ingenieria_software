package pe.unsa.autotaller.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.unsa.autotaller.model.DetalleServicioOrden;

public interface DetalleServicioOrdenRepository extends JpaRepository<DetalleServicioOrden, Long> {
    List<DetalleServicioOrden> findByOrden_IdOrderById(Long ordenId);

    @Query("""
        select d.servicio.nombre, sum(d.cantidad)
        from DetalleServicioOrden d
        where d.orden.fechaIngreso >= :desde and d.orden.fechaIngreso <= :hasta
        group by d.servicio.id, d.servicio.nombre
        order by sum(d.cantidad) desc
        """)
    List<Object[]> topServicios(@Param("desde") java.time.LocalDateTime desde,
                                @Param("hasta") java.time.LocalDateTime hasta, Pageable pageable);
}
