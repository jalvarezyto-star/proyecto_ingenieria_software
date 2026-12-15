package pe.unsa.autotaller.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.unsa.autotaller.model.Cotizacion;
import pe.unsa.autotaller.model.EstadoCotizacion;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
    List<Cotizacion> findByOrden_IdOrderByCreadaEnDesc(Long ordenId);
    boolean existsByOrden_IdAndEstado(Long ordenId, EstadoCotizacion estado);
    Optional<Cotizacion> findTopByOrden_IdAndEstadoOrderByCreadaEnDesc(Long ordenId, EstadoCotizacion estado);
}
