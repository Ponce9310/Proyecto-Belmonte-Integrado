package com.belmonte.backend.administradores.dto;

public record AdministradorResponse(Long id, String nombre, String apellido, String telefono, Long usuarioId) {
    public static AdministradorResponse from(com.belmonte.backend.administradores.model.Administrador entity) {
        return new AdministradorResponse(entity.getId(), entity.getNombre(), entity.getApellido(), entity.getTelefono(), entity.getUsuarioId());
    }
}
