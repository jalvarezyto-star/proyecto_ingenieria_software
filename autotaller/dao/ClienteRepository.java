package pe.unsa.autotaller.dao;

import pe.unsa.autotaller.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByNumeroDocumento(String numeroDocumento);
    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Long id);
    Page<Cliente> findByNombresContainingIgnoreCaseOrNumeroDocumentoContaining(
            String nombres,
            String numeroDocumento,
            Pageable pageable);
}
