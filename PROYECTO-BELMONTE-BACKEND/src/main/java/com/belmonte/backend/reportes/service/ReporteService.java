package com.belmonte.backend.reportes.service;

import com.belmonte.backend.reportes.dto.ReporteResumenResponse;
import com.belmonte.backend.traslados.model.Traslado;
import com.belmonte.backend.traslados.service.TrasladoService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReporteService {

    private final TrasladoService trasladoService;
    public ReporteService(TrasladoService trasladoService) { this.trasladoService = trasladoService; }

    public ReporteResumenResponse obtenerResumen() {
        List<Traslado> traslados = trasladoService.listarTodosParaReportes();
        long pendientes = traslados.stream().filter(t -> estado(t, "Pendiente")).count();
        long enCurso = traslados.stream().filter(t -> estado(t, "En Curso")).count();
        long finalizados = traslados.stream().filter(t -> estado(t, "Finalizado")).count();
        long sinConductor = traslados.stream()
                .filter(t -> t.getConductorAsignado() == null || t.getConductorAsignado().isBlank()).count();
        return new ReporteResumenResponse(traslados.size(), pendientes, enCurso, finalizados, sinConductor);
    }

    private boolean estado(Traslado traslado, String estado) {
        return traslado.getEstado() != null && traslado.getEstado().equalsIgnoreCase(estado);
    }
}
