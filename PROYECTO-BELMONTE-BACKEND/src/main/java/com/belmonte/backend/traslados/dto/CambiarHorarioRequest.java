package com.belmonte.backend.traslados.dto;

/** Nueva fecha y hora de un traslado (formato de la app: DD/MM/AAAA y HH:MM). */
public record CambiarHorarioRequest(String fecha, String hora) {}
