package com.belmonte.backend.historial.dto;

import com.belmonte.backend.traslados.dto.TrasladoResponse;
import com.belmonte.backend.traslados.model.Traslado;

public record HistorialResponse(Long id, String origen, String destino, String fecha,
                                String hora, String numeroVuelo, String estado,
                                String conductorAsignado) {
    public static HistorialResponse from(Traslado traslado) {
        TrasladoResponse response = TrasladoResponse.from(traslado);
        return new HistorialResponse(response.id(), response.origen(), response.destino(),
                response.fecha(), response.hora(), response.numeroVuelo(), response.estado(),
                response.conductorAsignado());
    }
}
