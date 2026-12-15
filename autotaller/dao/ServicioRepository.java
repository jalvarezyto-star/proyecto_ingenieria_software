package pe.unsa.autotaller.dao;

import java.util.List;
import java.util.Optional;
import pe.unsa.autotaller.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
    Optional<Servicio> findByIdAndActivoTrue(Integer id);
    List<Servicio> findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
    List<Servicio> findByActivoTrueOrderByNombreAsc();
}
