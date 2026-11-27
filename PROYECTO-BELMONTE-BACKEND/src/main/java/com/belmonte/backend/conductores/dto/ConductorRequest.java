package com.belmonte.backend.conductores.dto;

public record ConductorRequest(
        String nombre,
        String apellido,
        String telefono,
        Long usuarioId
) {}
