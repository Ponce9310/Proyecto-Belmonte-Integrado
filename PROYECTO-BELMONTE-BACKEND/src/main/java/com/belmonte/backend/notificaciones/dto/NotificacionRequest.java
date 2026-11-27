package com.belmonte.backend.notificaciones.dto;

public record NotificacionRequest(String destinatarioCorreo, String titulo, String mensaje) {}
