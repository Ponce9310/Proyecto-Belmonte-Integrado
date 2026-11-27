package com.belmonte.backend.historial.controller;

import com.belmonte.backend.historial.dto.HistorialResponse;
import com.belmonte.backend.historial.service.HistorialService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService service;
    public HistorialController(HistorialService service) { this.service = service; }

    @GetMapping
    public List<HistorialResponse> listar(Authentication authentication) {
        return service.listar(authentication);
    }
}
