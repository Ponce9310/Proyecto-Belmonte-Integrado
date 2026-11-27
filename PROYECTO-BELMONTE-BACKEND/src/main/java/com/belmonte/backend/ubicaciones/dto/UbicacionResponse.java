package com.belmonte.backend.ubicaciones.dto;

public record UbicacionResponse(Long id, String direccion, Double latitud, Double longitud, String referencia) {
    public static UbicacionResponse from(com.belmonte.backend.ubicaciones.model.Ubicacion entity) {
        return new UbicacionResponse(entity.getId(), entity.getDireccion(), entity.getLatitud(), entity.getLongitud(), entity.getReferencia());
    }
}
