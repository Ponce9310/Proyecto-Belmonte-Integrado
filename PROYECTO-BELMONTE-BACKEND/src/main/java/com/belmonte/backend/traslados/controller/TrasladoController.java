package com.belmonte.backend.traslados.controller;

import com.belmonte.backend.traslados.dto.AsignarConductorRequest;
import com.belmonte.backend.traslados.dto.CambiarEstadoRequest;
import com.belmonte.backend.traslados.dto.CambiarHorarioRequest;
import com.belmonte.backend.traslados.dto.TrasladoRequest;
import com.belmonte.backend.traslados.dto.TrasladoResponse;
import com.belmonte.backend.traslados.service.TrasladoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traslados")
public class TrasladoController {

    private final TrasladoService service;

    public TrasladoController(TrasladoService service) {
        this.service = service;
    }

    @GetMapping
    public List<TrasladoResponse> listar(Authentication authentication) {
        return service.listar(authentication).stream().map(TrasladoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TrasladoResponse obtener(@PathVariable Long id, Authentication authentication) {
        return TrasladoResponse.from(service.obtener(id, authentication));
    }

    @PostMapping
    public ResponseEntity<TrasladoResponse> crear(@RequestBody TrasladoRequest request,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TrasladoResponse.from(service.crear(request, authentication)));
    }

    @PutMapping("/{id}")
    public TrasladoResponse actualizar(@PathVariable Long id,
                                       @RequestBody TrasladoRequest request,
                                       Authentication authentication) {
        return TrasladoResponse.from(service.actualizar(id, request, authentication));
    }

    // Administrador: asigna conductor a un traslado Pendiente.
    @PatchMapping("/{id}/asignar")
    public TrasladoResponse asignar(@PathVariable Long id,
                                    @RequestBody AsignarConductorRequest request,
                                    Authentication authentication) {
        return TrasladoResponse.from(service.asignar(id, request.conductor(), authentication));
    }

    // Conductor: inicia ("En Curso") o finaliza ("Finalizado") su traslado.
    @PatchMapping("/{id}/estado")
    public TrasladoResponse cambiarEstado(@PathVariable Long id,
                                          @RequestBody CambiarEstadoRequest request,
                                          Authentication authentication) {
        return TrasladoResponse.from(service.cambiarEstado(id, request.estado(), authentication));
    }

    // Pasajero (dueño) o administrador: cambia la fecha y la hora.
    @PatchMapping("/{id}/horario")
    public TrasladoResponse cambiarHorario(@PathVariable Long id,
                                           @RequestBody CambiarHorarioRequest request,
                                           Authentication authentication) {
        return TrasladoResponse.from(service.modificarHorario(id, request.fecha(), request.hora(), authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication authentication) {
        service.eliminar(id, authentication);
    }
}
