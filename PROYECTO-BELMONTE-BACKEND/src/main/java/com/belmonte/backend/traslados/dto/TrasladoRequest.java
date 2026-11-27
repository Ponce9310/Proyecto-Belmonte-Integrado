package com.belmonte.backend.traslados.dto;

public record TrasladoRequest(
        String origen,
        String destino,
        String fecha,
        String hora,
        String numeroVuelo,
        String estado,
        String conductorAsignado,
        String solicitanteUsuario
) {}
