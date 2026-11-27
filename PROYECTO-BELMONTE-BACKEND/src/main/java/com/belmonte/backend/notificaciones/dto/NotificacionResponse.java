package com.belmonte.backend.notificaciones.dto;

import com.belmonte.backend.notificaciones.model.Notificacion;
import java.time.LocalDateTime;

public record NotificacionResponse(Long id, String destinatarioCorreo, String titulo,
                                   String mensaje, LocalDateTime fecha, boolean leida) {
    public static NotificacionResponse from(Notificacion notificacion) {
        return new NotificacionResponse(notificacion.getId(), notificacion.getDestinatarioCorreo(),
                notificacion.getTitulo(), notificacion.getMensaje(), notificacion.getFecha(), notificacion.isLeida());
    }
}
