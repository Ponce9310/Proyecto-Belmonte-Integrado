package com.belmonte.backend.pasajeros.dto;

public record PasajeroRequest(
        String nombre,
        String apellido,
        String telefono,
        Long usuarioId
) {}
