
package com.belmonte.backend.auth.controller;

import com.belmonte.backend.auth.dto.LoginRequest;
import com.belmonte.backend.auth.dto.LoginResponse;
import com.belmonte.backend.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(
            @RequestBody LoginRequest solicitud) {

        try {
            LoginResponse respuesta =
                    authService.iniciarSesion(solicitud);

            return ResponseEntity.ok(respuesta);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil(
            Authentication autenticacion) {

        return ResponseEntity.ok(
                Map.of(
                        "correo", autenticacion.getName(),
                        "autenticado", autenticacion.isAuthenticated(),
                        "roles", autenticacion.getAuthorities()
                )
        );
    }
}
