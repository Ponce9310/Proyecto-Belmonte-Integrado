package com.belmonte.backend.pasajeros.dto;

public record PasajeroResponse(Long id, String nombre, String apellido, String telefono, Long usuarioId) {
    public static PasajeroResponse from(com.belmonte.backend.pasajeros.model.Pasajero entity) {
        return new PasajeroResponse(entity.getId(), entity.getNombre(), entity.getApellido(), entity.getTelefono(), entity.getUsuarioId());
    }
}
