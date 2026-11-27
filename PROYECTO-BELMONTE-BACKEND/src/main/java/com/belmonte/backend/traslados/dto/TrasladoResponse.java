package com.belmonte.backend.traslados.dto;

public record TrasladoResponse(Long id, String origen, String destino, String fecha, String hora, String numeroVuelo, String estado, String conductorAsignado, String solicitanteUsuario) {
    // La app Kotlin espera textos (no null), igual que en su base local.
    private static String vacioSiNulo(String valor) {
        return valor == null ? "" : valor;
    }

    public static TrasladoResponse from(com.belmonte.backend.traslados.model.Traslado entity) {
        return new TrasladoResponse(entity.getId(), entity.getOrigen(), entity.getDestino(), entity.getFecha(), entity.getHora(), vacioSiNulo(entity.getNumeroVuelo()), entity.getEstado(), vacioSiNulo(entity.getConductorAsignado()), vacioSiNulo(entity.getSolicitanteUsuario()));
    }
}
