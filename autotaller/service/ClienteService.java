package pe.unsa.autotaller.service;

import pe.unsa.autotaller.dao.ClienteRepository;
import pe.unsa.autotaller.dto.ClienteRequest;
import pe.unsa.autotaller.dto.ClienteResponse;
import pe.unsa.autotaller.model.Cliente;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.unsa.autotaller.dao.VehiculoRepository;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final VehiculoRepository vehiculoRepository;

    public ClienteService(
            ClienteRepository clienteRepository,
            VehiculoRepository vehiculoRepository) {

        this.clienteRepository = clienteRepository;
        this.vehiculoRepository = vehiculoRepository;

    }

    public Page<ClienteResponse> listar(String buscar, Pageable pageable) {

        if (buscar == null || buscar.isBlank()) {
            return clienteRepository
                    .findAll(pageable)
                    .map(this::toResponse);
        }

        return clienteRepository
                .findByNombresContainingIgnoreCaseOrNumeroDocumentoContaining(
                        buscar.trim(),
                        buscar.trim(),
                        pageable)
                .map(this::toResponse);
    }

    public ClienteResponse obtener(Long id) {

        Cliente cliente = buscarPorId(id);

        return toResponse(cliente);
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {

        validarDocumento(request);

        if (clienteRepository.existsByNumeroDocumento(request.numeroDocumento())) {

            throw new ConflictException("El número de documento ya está registrado");
        }

        Cliente cliente = new Cliente();

        actualizarDatos(cliente, request);

        Cliente guardado = clienteRepository.save(cliente);

        return toResponse(guardado);
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {

        Cliente cliente = buscarPorId(id);
        validarDocumento(request);

        if (clienteRepository.existsByNumeroDocumentoAndIdNot(request.numeroDocumento(), id)) {
            throw new ConflictException("El número de documento ya está registrado");
        }

        actualizarDatos(cliente, request);

        Cliente actualizado = clienteRepository.save(cliente);

        return toResponse(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {

        Cliente cliente = buscarPorId(id);

        if (vehiculoRepository.existsByCliente_Id(id)) {

            throw new ConflictException("No se puede eliminar el cliente porque tiene vehículos asociados");
        }

        clienteRepository.delete(cliente);
    }

    private Cliente buscarPorId(Long id) {

        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado: " + id));
    }

    private void validarDocumento(ClienteRequest request) {

        if ("DNI".equalsIgnoreCase(request.tipoDocumento())
                && !request.numeroDocumento().matches("\\d{8}")) {

            throw new IllegalArgumentException(
                    "El DNI debe contener exactamente 8 dígitos");
        }
    }

    private void actualizarDatos(Cliente cliente, ClienteRequest request) {

        cliente.setTipoDocumento(request.tipoDocumento());
        cliente.setNumeroDocumento(request.numeroDocumento());
        cliente.setNombres(request.nombres());
        cliente.setTelefono(request.telefono());
        cliente.setCorreo(request.correo());
        cliente.setDireccion(request.direccion());
    }

    private ClienteResponse toResponse(Cliente cliente) {

        return new ClienteResponse(
                cliente.getId(),
                cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(),
                cliente.getNombres(),
                cliente.getTelefono(),
                cliente.getCorreo(),
                cliente.getDireccion()
        );
    }
}