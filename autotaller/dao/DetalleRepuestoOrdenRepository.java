package pe.unsa.autotaller.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.unsa.autotaller.model.DetalleRepuestoOrden;

public interface DetalleRepuestoOrdenRepository extends JpaRepository<DetalleRepuestoOrden, Long> {
    List<DetalleRepuestoOrden> findByOrden_IdOrderById(Long ordenId);
    Optional<DetalleRepuestoOrden> findByIdAndOrden_Id(Long id, Long ordenId);
}
