package pe.unsa.autotaller.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.unsa.autotaller.model.HistorialOrden;

public interface HistorialOrdenRepository extends JpaRepository<HistorialOrden, Long> {
    List<HistorialOrden> findByOrden_IdOrderByFechaAsc(Long ordenId);
}
