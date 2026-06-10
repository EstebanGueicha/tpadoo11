package com.emarket.service;

import com.emarket.dto.ClienteRequest;
import com.emarket.exception.EMarketException;
import com.emarket.model.Cliente;
import com.emarket.repository.ClienteRepository;
import com.emarket.repository.PedidoRepository;
import com.emarket.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * ABM de clientes, restringido al rol ADMINISTRADOR.
 */
@Service
public class ClienteService {

    private static final Set<String> TIPOS_NOTIFICACION_VALIDOS = Set.of("EMAIL", "SMS", "PUSH");

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository  pedidoRepository;
    private final ValidadorRol      validadorRol;

    public ClienteService(ClienteRepository clienteRepository,
                          UsuarioRepository usuarioRepository,
                          PedidoRepository pedidoRepository,
                          ValidadorRol validadorRol) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository  = pedidoRepository;
        this.validadorRol      = validadorRol;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clienteRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public int cantidadPedidos(String clienteId) {
        return pedidoRepository.findByClienteId(clienteId).size();
    }

    @Transactional
    public Cliente crear(ClienteRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        if (usuarioRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new EMarketException("Email ya registrado: " + req.getEmail());
        }
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            throw new EMarketException("La contrasena debe tener al menos 6 caracteres.");
        }
        Cliente cliente = new Cliente(req.getNombre().trim(), req.getEmail().trim(), req.getPassword());
        cliente.setTiposNotificacion(normalizarNotificaciones(req.getTiposNotificacion()));
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente editar(String clienteId, ClienteRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        Cliente cliente = buscar(clienteId);

        // Email unico (permitiendo conservar el propio)
        if (!cliente.getEmail().equalsIgnoreCase(req.getEmail())
                && usuarioRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new EMarketException("Email ya registrado: " + req.getEmail());
        }

        cliente.setNombre(req.getNombre().trim());
        cliente.setEmail(req.getEmail().trim());

        // La contrasena solo se modifica si viene informada
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            if (req.getPassword().length() < 6) {
                throw new EMarketException("La contrasena debe tener al menos 6 caracteres.");
            }
            cliente.setPassword(req.getPassword());
        }

        cliente.setTiposNotificacion(normalizarNotificaciones(req.getTiposNotificacion()));
        return clienteRepository.save(cliente);
    }

    /**
     * Eliminacion segura: no se permite borrar un cliente con pedidos,
     * para preservar el historial comercial y la integridad referencial.
     */
    @Transactional
    public void eliminar(String clienteId, String adminId) {
        validadorRol.exigirAdministrador(adminId);
        Cliente cliente = buscar(clienteId);
        int pedidos = pedidoRepository.findByClienteId(clienteId).size();
        if (pedidos > 0) {
            throw new EMarketException("No se puede eliminar a '" + cliente.getNombre()
                    + "': tiene " + pedidos + " pedido(s) registrado(s).");
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscar(String id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new EMarketException("Cliente no encontrado: " + id));
    }

    /** Valida y normaliza los canales del PATRON OBSERVER. Default: EMAIL. */
    private List<String> normalizarNotificaciones(List<String> tipos) {
        if (tipos == null || tipos.isEmpty()) {
            return new ArrayList<>(List.of("EMAIL"));
        }
        List<String> normalizados = new ArrayList<>();
        for (String t : tipos) {
            String upper = t.toUpperCase().trim();
            if (!TIPOS_NOTIFICACION_VALIDOS.contains(upper)) {
                throw new EMarketException("Tipo de notificacion invalido: " + t
                        + ". Use EMAIL, SMS o PUSH.");
            }
            if (!normalizados.contains(upper)) normalizados.add(upper);
        }
        return normalizados;
    }
}
