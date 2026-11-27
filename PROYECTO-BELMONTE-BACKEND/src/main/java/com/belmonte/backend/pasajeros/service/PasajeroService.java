
package com.belmonte.backend.pasajeros.service;

import com.belmonte.backend.pasajeros.dto.PasajeroRequest;
import com.belmonte.backend.pasajeros.model.Pasajero;
import com.belmonte.backend.pasajeros.repository.PasajeroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PasajeroService {

    private final PasajeroRepository repository;

    public PasajeroService(PasajeroRepository repository) {
        this.repository = repository;
    }

    // READ: listar todos los pasajeros
    @Transactional(readOnly = true)
    public List<Pasajero> listar() {
        return repository.findAll();
    }

    // READ: buscar pasajero por ID
    @Transactional(readOnly = true)
    public Pasajero obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasajero no encontrado: " + id));
    }

    // CREATE: registrar pasajero
    @Transactional
    public Pasajero crear(PasajeroRequest request) {
        Pasajero entity = new Pasajero();

        entity.setNombre(request.nombre());
        entity.setApellido(request.apellido());
        entity.setTelefono(request.telefono());
        entity.setUsuarioId(request.usuarioId());

        return repository.save(entity);
    }

    // UPDATE: actualizar pasajero
    @Transactional
    public Pasajero actualizar(Long id, PasajeroRequest request) {
        Pasajero entity = obtener(id);

        entity.setNombre(request.nombre());
        entity.setApellido(request.apellido());
        entity.setTelefono(request.telefono());
        entity.setUsuarioId(request.usuarioId());

        return repository.save(entity);
    }

    // DELETE: eliminar pasajero
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasajero no encontrado: " + id);
        }

        repository.deleteById(id);
    }
}
