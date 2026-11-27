
package com.belmonte.backend.auth.service;

import com.belmonte.backend.auth.dto.LoginRequest;
import com.belmonte.backend.auth.dto.LoginResponse;
import com.belmonte.backend.usuarios.model.Usuario;
import com.belmonte.backend.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse iniciarSesion(LoginRequest solicitud) {

        if (solicitud.getCorreo() == null
                || solicitud.getCorreo().isBlank()
                || solicitud.getPassword() == null
                || solicitud.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "El correo y la contraseña son obligatorios");
        }

        Usuario usuario = usuarioRepository
                .findByCorreo(solicitud.getCorreo().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(
                solicitud.getPassword(),
                usuario.getPassword())) {
            throw new IllegalArgumentException(
                    "Correo o contraseña incorrectos");
        }

        String token = jwtService.generarToken(
                usuario.getCorreo(),
                usuario.getRol());

        return new LoginResponse(
                token,
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());
    }
}
