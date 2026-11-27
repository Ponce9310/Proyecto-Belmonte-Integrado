
package com.belmonte.backend.administradores.controller;

import com.belmonte.backend.administradores.dto.AdministradorRequest;
import com.belmonte.backend.administradores.dto.AdministradorResponse;
import com.belmonte.backend.administradores.service.AdministradorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {

    private final AdministradorService service;

    public AdministradorController(AdministradorService service) {
        this.service = service;
    }

    // READ: listar administradores
    @GetMapping
    public List<AdministradorResponse> listar() {
        return service.listar()
                .stream()
                .map(AdministradorResponse::from)
                .toList();
    }

    // READ: buscar administrador por ID
    @GetMapping("/{id}")
    public AdministradorResponse obtener(@PathVariable Long id) {
        return AdministradorResponse.from(service.obtener(id));
    }

    // CREATE: registrar administrador
    @PostMapping
    public ResponseEntity<AdministradorResponse> crear(
            @RequestBody AdministradorRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AdministradorResponse.from(service.crear(request)));
    }

    // UPDATE: actualizar administrador
    @PutMapping("/{id}")
    public AdministradorResponse actualizar(
            @PathVariable Long id,
            @RequestBody AdministradorRequest request) {

        return AdministradorResponse.from(service.actualizar(id, request));
    }

    // DELETE: eliminar administrador
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
