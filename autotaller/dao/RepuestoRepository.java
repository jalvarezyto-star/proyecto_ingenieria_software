package pe.unsa.autotaller.dao;

import java.util.Optional;
import pe.unsa.autotaller.model.Repuesto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    @Query("""
        select r from Repuesto r
        where r.activo = true
          and (:buscar is null or lower(r.nombre) like lower(concat('%', :buscar, '%'))
               or lower(r.codigo) like lower(concat('%', :buscar, '%')))
          and (:categoria is null or lower(r.categoria) = lower(:categoria))
          and (:stockBajo = false or r.stock < r.stockMinimo)
        """)
    Page<Repuesto> buscarActivos(@Param("buscar") String buscar,
                                @Param("categoria") String categoria,
                                @Param("stockBajo") boolean stockBajo,
                                Pageable pageable);

    Optional<Repuesto> findByIdAndActivoTrue(Long id);

    @Query("select count(r) from Repuesto r where r.activo = true and r.stock < r.stockMinimo")
    long contarStockBajo();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Repuesto r where r.id = :id and r.activo = true")
    Optional<Repuesto> findActivoByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Repuesto r where r.id = :id")
    Optional<Repuesto> findByIdForUpdate(@Param("id") Long id);
}
