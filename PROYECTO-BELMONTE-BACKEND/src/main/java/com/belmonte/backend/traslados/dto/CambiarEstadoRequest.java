package com.belmonte.backend.traslados.dto;

/** Nuevo estado que pide el conductor: "En Curso" o "Finalizado". */
public record CambiarEstadoRequest(String estado) {}
