package pe.unsa.autotaller.service;

import pe.unsa.autotaller.dao.ClienteRepository;
import pe.unsa.autotaller.dao.VehiculoRepository;
import pe.unsa.autotaller.dto.VehiculoRequest;
import pe.unsa.autotaller.dto.VehiculoResponse;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;
import pe.unsa.autotaller.model.Cliente;
import pe.unsa.autotaller.model.Vehiculo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;
    private final pe.unsa.autotaller.dao.OrdenServicioRepository ordenServicioRepository;

    public VehiculoService(
            VehiculoRepository vehiculoRepository,
            ClienteRepository clienteRepository,
            pe.unsa.autotaller.dao.OrdenServicioRepository ordenServicioRepository) {

        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
        this.ordenServicioRepository = ordenServicioRepository;
    }

    // LISTAR VEHICULOS
    public Page<VehiculoResponse> listar(String placa, Pageable pageable) {

        if (placa == null || placa.isBlank()) {
            return vehiculoRepository
                    .findAll(pageable)
                    .map(this::toResponse);
        }

        return vehiculoRepository
                .findByPlacaContainingIgnoreCase(
                        placa.trim(),
                        pageable)
                .map(this::toResponse);
    }

    // OBTENER VEHICULO
    public VehiculoResponse obtener(Long id) {

        Vehiculo vehiculo = buscarPorId(id);

        return toResponse(vehiculo);
    }

    // CREAR VEHICULO
    @Transactional
    public VehiculoResponse crear(
            VehiculoRequest request) {

        String placa = normalizarPlaca(request.placa());

        validarAnio(request.anio());

        Cliente cliente = buscarCliente(request.clienteId());

        if (vehiculoRepository.existsByPlaca(placa)) {
            throw new ConflictException("La placa ya está registrada");
        }

        Vehiculo vehiculo = new Vehiculo();

        actualizarDatos(vehiculo, request, cliente, placa);

        Vehiculo guardado = vehiculoRepository.save(vehiculo);

        return toResponse(guardado);
    }

    // ACTUALIZAR VEHICULO
    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest request) {

        Vehiculo vehiculo = buscarPorId(id);

        String placa = normalizarPlaca(request.placa());

        validarAnio(request.anio());

        Cliente cliente = buscarCliente(request.clienteId());

        if (vehiculoRepository.existsByPlacaAndIdNot(placa, id)) {
            throw new ConflictException("La placa ya está registrada");
        }

        actualizarDatos(vehiculo, request, cliente, placa);

        Vehiculo actualizado = vehiculoRepository.save(vehiculo);

        return toResponse(actualizado);
    }

    // ELIMINAR VEHICULO
    @Transactional
    public void eliminar(Long id) {

        Vehiculo vehiculo = buscarPorId(id);

        if (ordenServicioRepository.existsByVehiculo_Id(id)) {
            throw new ConflictException("No se puede eliminar el vehículo porque tiene órdenes asociadas");
        }

        vehiculoRepository.delete(vehiculo);
    }

    // LISTAR VEHICULOS POR CLIENTE
    public List<VehiculoResponse> listarPorCliente(Long clienteId) {

        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado: " + clienteId);
        }

        return vehiculoRepository
                .findByCliente_Id(clienteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // METODOS PRIVADOS

    private Vehiculo buscarPorId(Long id) {

        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado: " + id));
    }

    private Cliente buscarCliente(Long id) {

        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
    }

    private void validarAnio(Integer anio) {

        if (anio != null && (anio < 1900 || anio > Year.now().getValue())) {

            throw new IllegalArgumentException("El año del vehículo no es válido");
        }
    }

    private String normalizarPlaca(String placa) {

        if (placa == null) {
            throw new IllegalArgumentException("La placa es obligatoria");
        }

        String valor = placa.trim().toUpperCase(Locale.ROOT);

        if (!valor.matches("[A-Z0-9]{3}-?[A-Z0-9]{3}")) {

            throw new IllegalArgumentException("El formato de placa no es válido. " + "Ejemplo: ABC-123");
        }

        valor = valor.replace("-", "");

        return valor.substring(0, 3)
                + "-"
                + valor.substring(3);
    }

    private void actualizarDatos(
            Vehiculo vehiculo,
            VehiculoRequest request,
            Cliente cliente,
            String placa) {

        vehiculo.setCliente(cliente);
        vehiculo.setPlaca(placa);
        vehiculo.setMarca(request.marca().trim());
        vehiculo.setModelo(request.modelo().trim());
        vehiculo.setAnio(request.anio());
        vehiculo.setColor(request.color());
        vehiculo.setCombustible(request.combustible());
    }

    private VehiculoResponse toResponse(
            Vehiculo vehiculo) {

        return new VehiculoResponse(
                vehiculo.getId(),
                vehiculo.getCliente().getId(),
                vehiculo.getCliente().getNombres(),
                vehiculo.getPlaca(),
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getColor(),
                vehiculo.getCombustible()
        );
    }
}