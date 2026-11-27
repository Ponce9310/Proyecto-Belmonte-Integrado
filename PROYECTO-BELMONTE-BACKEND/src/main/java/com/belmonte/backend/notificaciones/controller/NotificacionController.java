package com.belmonte.backend.notificaciones.controller;

import com.belmonte.backend.notificaciones.dto.NotificacionRequest;
import com.belmonte.backend.notificaciones.dto.NotificacionResponse;
import com.belmonte.backend.notificaciones.service.NotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) { this.service = service; }

    @GetMapping
    public List<NotificacionResponse> listar(Authentication authentication) {
        return service.listar(authentication).stream().map(NotificacionResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificacionResponse crear(@RequestBody NotificacionRequest request) {
        return NotificacionResponse.from(service.crear(request));
    }

    @PatchMapping("/{id}/leida")
    public NotificacionResponse marcarComoLeida(@PathVariable Long id, Authentication authentication) {
        return NotificacionResponse.from(service.marcarComoLeida(id, authentication));
    }
}
