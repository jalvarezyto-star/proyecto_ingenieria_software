package pe.unsa.autotaller.dao;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.unsa.autotaller.model.Rol;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombreIgnoreCase(String nombre);
}
