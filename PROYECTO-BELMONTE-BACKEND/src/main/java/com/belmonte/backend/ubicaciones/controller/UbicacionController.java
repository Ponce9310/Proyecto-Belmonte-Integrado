
package com.belmonte.backend.ubicaciones.controller;

import com.belmonte.backend.ubicaciones.dto.UbicacionRequest;
import com.belmonte.backend.ubicaciones.dto.UbicacionResponse;
import com.belmonte.backend.ubicaciones.service.UbicacionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubicaciones")
public class UbicacionController {

    private final UbicacionService service;

    public UbicacionController(UbicacionService service) {
        this.service = service;
    }

    // READ: listar ubicaciones
    @GetMapping
    public List<UbicacionResponse> listar() {
        return service.listar()
                .stream()
                .map(UbicacionResponse::from)
                .toList();
    }

    // READ: buscar ubicación por ID
    @GetMapping("/{id}")
    public UbicacionResponse obtener(@PathVariable Long id) {
        return UbicacionResponse.from(service.obtener(id));
    }

    // CREATE: registrar ubicación
    @PostMapping
    public ResponseEntity<UbicacionResponse> crear(
            @RequestBody UbicacionRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UbicacionResponse.from(service.crear(request)));
    }

    // UPDATE: actualizar ubicación
    @PutMapping("/{id}")
    public UbicacionResponse actualizar(
            @PathVariable Long id,
            @RequestBody UbicacionRequest request) {

        return UbicacionResponse.from(service.actualizar(id, request));
    }

    // DELETE: eliminar ubicación
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
