package com.belmonte.backend.ubicaciones.dto;

public record UbicacionRequest(
        String direccion,
        Double latitud,
        Double longitud,
        String referencia
) {}
