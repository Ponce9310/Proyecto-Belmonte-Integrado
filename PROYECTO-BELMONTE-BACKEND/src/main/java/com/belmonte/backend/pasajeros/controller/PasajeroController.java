
package com.belmonte.backend.pasajeros.controller;

import com.belmonte.backend.pasajeros.dto.PasajeroRequest;
import com.belmonte.backend.pasajeros.dto.PasajeroResponse;
import com.belmonte.backend.pasajeros.service.PasajeroService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pasajeros")
public class PasajeroController {

    private final PasajeroService service;

    public PasajeroController(PasajeroService service) {
        this.service = service;
    }

    // READ: listar pasajeros
    @GetMapping
    public List<PasajeroResponse> listar() {
        return service.listar()
                .stream()
                .map(PasajeroResponse::from)
                .toList();
    }

    // READ: buscar pasajero por ID
    @GetMapping("/{id}")
    public PasajeroResponse obtener(@PathVariable Long id) {
        return PasajeroResponse.from(service.obtener(id));
    }

    // CREATE: registrar pasajero
    @PostMapping
    public ResponseEntity<PasajeroResponse> crear(
            @RequestBody PasajeroRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PasajeroResponse.from(service.crear(request)));
    }

    // UPDATE: actualizar pasajero
    @PutMapping("/{id}")
    public PasajeroResponse actualizar(
            @PathVariable Long id,
            @RequestBody PasajeroRequest request) {

        return PasajeroResponse.from(service.actualizar(id, request));
    }

    // DELETE: eliminar pasajero
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
