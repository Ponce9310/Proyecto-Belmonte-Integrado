package com.belmonte.backend.usuarios.controller;

import com.belmonte.backend.usuarios.dto.ActualizarUsuarioRequest;
import com.belmonte.backend.usuarios.dto.CrearUsuarioRequest;
import com.belmonte.backend.usuarios.dto.RegistroUsuarioRequest;
import com.belmonte.backend.usuarios.dto.UsuarioResponse;
import com.belmonte.backend.usuarios.model.Usuario;
import com.belmonte.backend.usuarios.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // REGISTRAR
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegistroUsuarioRequest request) {

        Usuario usuario = usuarioService.registrarUsuario(
                request.nombre(),
                request.correo(),
                request.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(usuario));
    }

    // CREAR CON ROL (administrador)
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(
            @Valid @RequestBody CrearUsuarioRequest request) {

        Usuario usuario = usuarioService.crearConPerfil(
                request.nombre(),
                request.apellido(),
                request.correo(),
                request.password(),
                request.rol()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(usuario));
    }

    // LISTAR
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {

        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable Long id) {

        Usuario usuario = usuarioService.buscarUsuario(id);

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioRequest request) {

        Usuario usuario = usuarioService.actualizarUsuario(
                id,
                request.nombre(),
                request.correo()
        );

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication authentication) {

        Usuario usuario = usuarioService.buscarUsuario(id);
        if (usuario.getCorreo().equalsIgnoreCase(authentication.getName())) {
            throw new IllegalArgumentException("No puedes eliminar tu propia cuenta");
        }

        usuarioService.eliminarUsuario(id);

        return ResponseEntity.noContent().build();
    }

    // CONVERTIR USUARIO A RESPUESTA
    private UsuarioResponse convertirRespuesta(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol()
        );
    }
}