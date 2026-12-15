package pe.unsa.autotaller.dao;

import pe.unsa.autotaller.model.Vehiculo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);

    boolean existsByCliente_Id(Long clienteId);

    @Override
    @EntityGraph(attributePaths = "cliente")
    Page<Vehiculo> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "cliente")
    Page<Vehiculo> findByPlacaContainingIgnoreCase(String placa, Pageable pageable);

    @EntityGraph(attributePaths = "cliente")
    List<Vehiculo> findByCliente_Id(Long clienteId);
}