package com.emarket.service;

import com.emarket.exception.EMarketException;
import com.emarket.model.Usuario;
import com.emarket.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

/**
 * Valida que el usuario que ejecuta una operacion sensible sea ADMINISTRADOR.
 *
 * GRASP Indireccion / DRY: la validacion de rol se centraliza aca en lugar de
 * repetirse en cada service (PedidoService, CatalogoService, ClienteService).
 */
@Component
public class ValidadorRol {

    private final UsuarioRepository usuarioRepository;

    public ValidadorRol(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Lanza EMarketException si adminId no corresponde a un ADMINISTRADOR.
     * @return el usuario administrador validado.
     */
    public Usuario exigirAdministrador(String adminId) {
        return usuarioRepository.findById(adminId == null ? "" : adminId)
                .filter(u -> "ADMINISTRADOR".equals(u.getRol()))
                .orElseThrow(() -> new EMarketException(
                        "Operacion no permitida: se requiere rol ADMINISTRADOR."));
    }
}
