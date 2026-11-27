package com.belmonte.backend.conductores.dto;

import com.belmonte.backend.conductores.model.Conductor;

public record ConductorResponse(Long id, String nombre, String apellido, String telefono, Long usuarioId, String correo) {

    public static ConductorResponse from(Conductor entity, String correo) {
        return new ConductorResponse(entity.getId(), entity.getNombre(), entity.getApellido(),
                entity.getTelefono(), entity.getUsuarioId(), correo);
    }
}
