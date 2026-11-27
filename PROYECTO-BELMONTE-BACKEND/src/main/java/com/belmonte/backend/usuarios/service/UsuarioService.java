package com.belmonte.backend.usuarios.service;

import com.belmonte.backend.administradores.model.Administrador;
import com.belmonte.backend.administradores.repository.AdministradorRepository;
import com.belmonte.backend.conductores.model.Conductor;
import com.belmonte.backend.conductores.repository.ConductorRepository;
import com.belmonte.backend.pasajeros.model.Pasajero;
import com.belmonte.backend.pasajeros.repository.PasajeroRepository;
import com.belmonte.backend.usuarios.model.Usuario;
import com.belmonte.backend.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class UsuarioService {

    private static final Set<String> ROLES = Set.of("PASAJERO", "CONDUCTOR", "ADMINISTRADOR");

    private final UsuarioRepository usuarioRepository;
    private final PasajeroRepository pasajeroRepository;
    private final ConductorRepository conductorRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasajeroRepository pasajeroRepository,
            ConductorRepository conductorRepository,
            AdministradorRepository administradorRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.pasajeroRepository = pasajeroRepository;
        this.conductorRepository = conductorRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTRO PÚBLICO: siempre crea un pasajero (con su perfil)
    @Transactional
    public Usuario registrarUsuario(String nombre, String correo, String password) {
        return crearConPerfil(nombre, "", correo, password, "PASAJERO");
    }

    // CREAR USUARIO CON ROL (lo usa el administrador y las cuentas demo): crea usuario + perfil
    @Transactional
    public Usuario crearConPerfil(String nombre, String apellido, String correo, String password, String rol) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        String correoNormalizado = correo.trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        String rolNormalizado = rol == null ? "" : rol.trim().toUpperCase();
        if (!ROLES.contains(rolNormalizado)) {
            throw new IllegalArgumentException("El rol debe ser PASAJERO, CONDUCTOR o ADMINISTRADOR");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rolNormalizado);
        usuario = usuarioRepository.save(usuario);

        String apellidoFinal = apellido == null ? "" : apellido.trim();
        if (rolNormalizado.equals("PASAJERO")) {
            Pasajero perfil = new Pasajero();
            perfil.setNombre(usuario.getNombre());
            perfil.setApellido(apellidoFinal);
            perfil.setUsuarioId(usuario.getId());
            pasajeroRepository.save(perfil);
        } else if (rolNormalizado.equals("CONDUCTOR")) {
            Conductor perfil = new Conductor();
            perfil.setNombre(usuario.getNombre());
            perfil.setApellido(apellidoFinal);
            perfil.setUsuarioId(usuario.getId());
            conductorRepository.save(perfil);
        } else {
            Administrador perfil = new Administrador();
            perfil.setNombre(usuario.getNombre());
            perfil.setApellido(apellidoFinal);
            perfil.setUsuarioId(usuario.getId());
            administradorRepository.save(perfil);
        }

        return usuario;
    }

    // LISTAR TODOS LOS USUARIOS
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // BUSCAR USUARIO POR ID
    public Usuario buscarUsuario(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    // ACTUALIZAR USUARIO
    @Transactional
    public Usuario actualizarUsuario(Long id, String nombre, String correo) {

        Usuario usuario = buscarUsuario(id);

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        String correoNormalizado = correo.trim().toLowerCase();

        if (!usuario.getCorreo().equalsIgnoreCase(correoNormalizado)
                && usuarioRepository.existsByCorreo(correoNormalizado)) {

            throw new IllegalArgumentException("El correo ya está registrado");
        }

        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);

        // El perfil (pasajero, conductor o administrador) mantiene el mismo nombre.
        String nombreLimpio = nombre.trim();
        pasajeroRepository.findByUsuarioId(id).ifPresent(perfil -> {
            perfil.setNombre(nombreLimpio);
            pasajeroRepository.save(perfil);
        });
        conductorRepository.findByUsuarioId(id).ifPresent(perfil -> {
            perfil.setNombre(nombreLimpio);
            conductorRepository.save(perfil);
        });
        administradorRepository.findByUsuarioId(id).ifPresent(perfil -> {
            perfil.setNombre(nombreLimpio);
            administradorRepository.save(perfil);
        });

        return usuarioRepository.save(usuario);
    }

    // ELIMINAR USUARIO
    @Transactional
    public void eliminarUsuario(Long id) {

        Usuario usuario = buscarUsuario(id);

        // También se elimina su perfil para no dejar datos huérfanos.
        pasajeroRepository.findByUsuarioId(id).ifPresent(pasajeroRepository::delete);
        conductorRepository.findByUsuarioId(id).ifPresent(conductorRepository::delete);
        administradorRepository.findByUsuarioId(id).ifPresent(administradorRepository::delete);

        usuarioRepository.delete(usuario);
    }
}