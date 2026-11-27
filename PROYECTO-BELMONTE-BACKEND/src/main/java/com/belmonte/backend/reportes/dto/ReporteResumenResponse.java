package com.belmonte.backend.reportes.dto;

public record ReporteResumenResponse(long totalTraslados, long pendientes,
                                     long enCurso, long finalizados, long sinConductorAsignado) {}
