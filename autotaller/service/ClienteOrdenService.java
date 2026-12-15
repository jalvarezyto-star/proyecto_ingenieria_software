package pe.unsa.autotaller.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.ClienteRepository;
import pe.unsa.autotaller.dao.OrdenServicioRepository;
import pe.unsa.autotaller.dto.ClienteOrdenResponse;
import pe.unsa.autotaller.exception.ResourceNotFoundException;

@Service
public class ClienteOrdenService {

    private final ClienteRepository clientes;
    private final OrdenServicioRepository ordenes;

    public ClienteOrdenService(ClienteRepository clientes, OrdenServicioRepository ordenes) {
        this.clientes = clientes;
        this.ordenes = ordenes;
    }

    @Transactional(readOnly = true)
    public List<ClienteOrdenResponse> historial(Long clienteId) {
        if (!clientes.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado: " + clienteId);
        }
        return ordenes.findByVehiculo_Cliente_IdOrderByFechaIngresoDesc(clienteId).stream()
                .map(o -> new ClienteOrdenResponse(o.getNumero(), o.getVehiculo().getPlaca(),
                        o.getFechaIngreso(), o.getEstado()))
                .toList();
    }
}
