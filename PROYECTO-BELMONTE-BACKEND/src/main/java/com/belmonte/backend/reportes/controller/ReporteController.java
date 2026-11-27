package com.belmonte.backend.reportes.controller;

import com.belmonte.backend.reportes.dto.ReporteResumenResponse;
import com.belmonte.backend.reportes.service.ReporteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService service;
    public ReporteController(ReporteService service) { this.service = service; }

    @GetMapping("/resumen")
    public ReporteResumenResponse obtenerResumen() { return service.obtenerResumen(); }
}
