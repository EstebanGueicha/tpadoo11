package com.emarket.controller;

import com.emarket.dto.LoginRequest;
import com.emarket.dto.RegistroRequest;
import com.emarket.dto.UsuarioResponse;
import com.emarket.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registro(@Valid @RequestBody RegistroRequest req) {
        var usuario = authService.registrar(req.getNombre(), req.getEmail(),
                req.getPassword(), req.getRol());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest req) {
        var usuario = authService.login(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(UsuarioResponse.from(usuario));
    }
}
