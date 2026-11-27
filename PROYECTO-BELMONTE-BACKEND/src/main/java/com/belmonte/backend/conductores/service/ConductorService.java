package com.belmonte.backend.conductores.service;

import com.belmonte.backend.conductores.dto.ConductorRequest;
import com.belmonte.backend.conductores.model.Conductor;
import com.belmonte.backend.conductores.repository.ConductorRepository;
import com.belmonte.backend.usuarios.model.Usuario;
import com.belmonte.backend.usuarios.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ConductorService {

    private final ConductorRepository repository;
    private final UsuarioRepository usuarioRepository;

    public ConductorService(ConductorRepository repository, UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    // READ: listar todos los conductores
    @Transactional(readOnly = true)
    public List<Conductor> listar() {
        return repository.findAll();
    }

    // READ: buscar conductor por ID
    @Transactional(readOnly = true)
    public Conductor obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Conductor no encontrado: " + id));
    }

    // Correo del usuario del conductor (la app Kotlin lo usa para asignar traslados)
    @Transactional(readOnly = true)
    public String correoDe(Conductor conductor) {
        if (conductor.getUsuarioId() == null) {
            return "";
        }
        return usuarioRepository.findById(conductor.getUsuarioId())
                .map(Usuario::getCorreo)
                .orElse("");
    }

    // CREATE: registrar conductor
    @Transactional
    public Conductor crear(ConductorRequest request) {
        validar(request, null);

        Conductor entity = new Conductor();
        copiarDatos(request, entity);

        return repository.save(entity);
    }

    // UPDATE: actualizar conductor
    @Transactional
    public Conductor actualizar(Long id, ConductorRequest request) {
        Conductor entity = obtener(id);
        validar(request, id);

        copiarDatos(request, entity);

        return repository.save(entity);
    }

    // DELETE: eliminar conductor
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conductor no encontrado: " + id);
        }

        repository.deleteById(id);
    }

    private void copiarDatos(ConductorRequest request, Conductor entity) {
        entity.setNombre(request.nombre().trim());
        entity.setApellido(request.apellido() == null ? "" : request.apellido().trim());
        entity.setTelefono(request.telefono());
        entity.setUsuarioId(request.usuarioId());
    }

    // El conductor debe tener nombre y estar ligado a un usuario con rol CONDUCTOR (sin duplicar perfil).
    private void validar(ConductorRequest request, Long idActual) {
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (request.usuarioId() == null) {
            throw new IllegalArgumentException("El usuarioId es obligatorio");
        }

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El usuario indicado no existe"));
        if (!"CONDUCTOR".equalsIgnoreCase(usuario.getRol())) {
            throw new IllegalArgumentException("El usuario indicado no tiene rol CONDUCTOR");
        }

        repository.findByUsuarioId(request.usuarioId()).ifPresent(otro -> {
            if (!otro.getId().equals(idActual)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ese usuario ya tiene un perfil de conductor");
            }
        });
    }
}
