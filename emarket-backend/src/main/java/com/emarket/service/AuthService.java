package com.emarket.service;

import com.emarket.exception.EMarketException;
import com.emarket.model.Administrador;
import com.emarket.model.Cliente;
import com.emarket.model.Usuario;
import com.emarket.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Usuario registrar(String nombre, String email, String password, String rol) {
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new EMarketException("Email ya registrado: " + email);
        }
        Usuario usuario = crearUsuario(nombre, email, password, rol);
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario login(String email, String password) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
    }

    private Usuario crearUsuario(String nombre, String email, String password, String rol) {
        return switch (rol.toUpperCase()) {
            case "CLIENTE"       -> new Cliente(nombre, email, password);
            case "ADMINISTRADOR" -> new Administrador(nombre, email, password);
            default -> throw new EMarketException("Rol invalido: " + rol
                    + ". Use CLIENTE o ADMINISTRADOR.");
        };
    }
}
