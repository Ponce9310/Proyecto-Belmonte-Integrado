
package com.belmonte.backend.ubicaciones.service;

import com.belmonte.backend.ubicaciones.dto.UbicacionRequest;
import com.belmonte.backend.ubicaciones.model.Ubicacion;
import com.belmonte.backend.ubicaciones.repository.UbicacionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UbicacionService {

    private final UbicacionRepository repository;

    public UbicacionService(UbicacionRepository repository) {
        this.repository = repository;
    }

    // READ: listar ubicaciones
    @Transactional(readOnly = true)
    public List<Ubicacion> listar() {
        return repository.findAll();
    }

    // READ: buscar ubicación por ID
    @Transactional(readOnly = true)
    public Ubicacion obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Ubicacion no encontrada: " + id));
    }

    // CREATE: registrar ubicación
    @Transactional
    public Ubicacion crear(UbicacionRequest request) {
        validar(request);

        Ubicacion entity = new Ubicacion();

        entity.setDireccion(request.direccion().trim());
        entity.setLatitud(request.latitud());
        entity.setLongitud(request.longitud());
        entity.setReferencia(request.referencia());

        return repository.save(entity);
    }

    // UPDATE: actualizar ubicación
    @Transactional
    public Ubicacion actualizar(Long id, UbicacionRequest request) {
        Ubicacion entity = obtener(id);
        validar(request);

        entity.setDireccion(request.direccion().trim());
        entity.setLatitud(request.latitud());
        entity.setLongitud(request.longitud());
        entity.setReferencia(request.referencia());

        return repository.save(entity);
    }

    // La dirección es obligatoria y las coordenadas (si se envían) deben estar en rango.
    private void validar(UbicacionRequest request) {
        if (request.direccion() == null || request.direccion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La dirección es obligatoria");
        }
        if (request.latitud() != null && (request.latitud() < -90 || request.latitud() > 90)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La latitud debe estar entre -90 y 90");
        }
        if (request.longitud() != null && (request.longitud() < -180 || request.longitud() > 180)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La longitud debe estar entre -180 y 180");
        }
    }

    // DELETE: eliminar ubicación
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ubicacion no encontrada: " + id);
        }

        repository.deleteById(id);
    }
}
