package com.belmonte.backend.notificaciones.service;

import com.belmonte.backend.notificaciones.dto.NotificacionRequest;
import com.belmonte.backend.notificaciones.model.Notificacion;
import com.belmonte.backend.notificaciones.repository.NotificacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository repository;

    public NotificacionService(NotificacionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Notificacion> listar(Authentication authentication) {
        if (esAdministrador(authentication)) return repository.findAllByOrderByFechaDesc();
        return repository.findByDestinatarioCorreoIgnoreCaseOrderByFechaDesc(authentication.getName());
    }

    @Transactional
    public Notificacion crear(NotificacionRequest request) {
        if (request.destinatarioCorreo() == null || request.destinatarioCorreo().isBlank()
                || request.titulo() == null || request.titulo().isBlank()
                || request.mensaje() == null || request.mensaje().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Destinatario, título y mensaje son obligatorios");
        }
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatarioCorreo(request.destinatarioCorreo().trim().toLowerCase());
        notificacion.setTitulo(request.titulo().trim());
        notificacion.setMensaje(request.mensaje().trim());
        notificacion.setFecha(LocalDateTime.now());
        notificacion.setLeida(false);
        return repository.save(notificacion);
    }

    @Transactional
    public Notificacion marcarComoLeida(Long id, Authentication authentication) {
        Notificacion notificacion = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));
        if (!esAdministrador(authentication)
                && !notificacion.getDestinatarioCorreo().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes modificar esta notificación");
        }
        notificacion.setLeida(true);
        return repository.save(notificacion);
    }

    private boolean esAdministrador(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }
}
