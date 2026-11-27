
package com.belmonte.backend.conductores.controller;

import com.belmonte.backend.conductores.dto.ConductorRequest;
import com.belmonte.backend.conductores.dto.ConductorResponse;
import com.belmonte.backend.conductores.service.ConductorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conductores")
public class ConductorController {

    private final ConductorService service;

    public ConductorController(ConductorService service) {
        this.service = service;
    }

    // READ: listar conductores
    @GetMapping
    public List<ConductorResponse> listar() {
        return service.listar()
                .stream()
                .map(this::aRespuesta)
                .toList();
    }

    // READ: buscar conductor por ID
    @GetMapping("/{id}")
    public ConductorResponse obtener(@PathVariable Long id) {
        return aRespuesta(service.obtener(id));
    }

    // CREATE: registrar conductor
    @PostMapping
    public ResponseEntity<ConductorResponse> crear(
            @RequestBody ConductorRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(aRespuesta(service.crear(request)));
    }

    // UPDATE: actualizar conductor
    @PutMapping("/{id}")
    public ConductorResponse actualizar(
            @PathVariable Long id,
            @RequestBody ConductorRequest request) {

        return aRespuesta(service.actualizar(id, request));
    }

    private ConductorResponse aRespuesta(com.belmonte.backend.conductores.model.Conductor conductor) {
        return ConductorResponse.from(conductor, service.correoDe(conductor));
    }

    // DELETE: eliminar conductor
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
