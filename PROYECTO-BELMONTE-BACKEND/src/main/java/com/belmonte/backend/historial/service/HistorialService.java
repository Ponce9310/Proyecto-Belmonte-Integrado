package com.belmonte.backend.historial.service;

import com.belmonte.backend.historial.dto.HistorialResponse;
import com.belmonte.backend.traslados.service.TrasladoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HistorialService {

    private final TrasladoService trasladoService;

    public HistorialService(TrasladoService trasladoService) { this.trasladoService = trasladoService; }

    public List<HistorialResponse> listar(Authentication authentication) {
        return trasladoService.listar(authentication).stream()
                .filter(traslado -> traslado.getEstado() != null
                        && traslado.getEstado().equalsIgnoreCase("Finalizado"))
                .map(HistorialResponse::from)
                .toList();
    }
}
