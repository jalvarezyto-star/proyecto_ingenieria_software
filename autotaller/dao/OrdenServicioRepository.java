package pe.unsa.autotaller.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.unsa.autotaller.model.EstadoOrden;
import pe.unsa.autotaller.model.OrdenServicio;

public interface OrdenServicioRepository extends JpaRepository<OrdenServicio, Long> {
    boolean existsByVehiculo_Id(Long vehiculoId);
    Optional<OrdenServicio> findTopByVehiculo_IdOrderByFechaIngresoDesc(Long vehiculoId);
    List<OrdenServicio> findByVehiculo_Cliente_IdOrderByFechaIngresoDesc(Long clienteId);
    List<OrdenServicio> findByFechaIngresoBetween(LocalDateTime desde, LocalDateTime hasta);
    long countByEstadoIn(List<EstadoOrden> estados);

    @Override
    @EntityGraph(attributePaths = {"vehiculo", "vehiculo.cliente", "mecanico"})
    Page<OrdenServicio> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "vehiculo.cliente", "mecanico"})
    @Query("""
        select o from OrdenServicio o
        where (:buscar is null or lower(o.numero) like lower(concat('%', :buscar, '%'))
               or lower(o.vehiculo.placa) like lower(concat('%', :buscar, '%'))
               or lower(o.vehiculo.cliente.nombres) like lower(concat('%', :buscar, '%')))
          and (:estado is null or o.estado = :estado)
          and (:mecanicoId is null or o.mecanico.id = :mecanicoId)
          and (:desde is null or o.fechaIngreso >= :desde)
          and (:hasta is null or o.fechaIngreso <= :hasta)
        """)
    Page<OrdenServicio> buscar(@Param("buscar") String buscar, @Param("estado") EstadoOrden estado,
                              @Param("mecanicoId") Long mecanicoId, @Param("desde") LocalDateTime desde,
                              @Param("hasta") LocalDateTime hasta, Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "vehiculo.cliente", "mecanico"})
    @Query("select o from OrdenServicio o where o.id = :id")
    Optional<OrdenServicio> obtenerConRelaciones(@Param("id") Long id);
}
