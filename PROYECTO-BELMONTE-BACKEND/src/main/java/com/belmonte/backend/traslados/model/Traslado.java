package com.belmonte.backend.traslados.model;

import jakarta.persistence.*;

@Entity
@Table(name = "traslados")
public class Traslado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String origen;
    private String destino;
    private String fecha;
    private String hora;
    private String numeroVuelo;
    private String estado;
    private String conductorAsignado;
    private String solicitanteUsuario;

    public Traslado() {}
    public Long getId() { return id; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getConductorAsignado() { return conductorAsignado; }
    public void setConductorAsignado(String conductorAsignado) { this.conductorAsignado = conductorAsignado; }
    public String getSolicitanteUsuario() { return solicitanteUsuario; }
    public void setSolicitanteUsuario(String solicitanteUsuario) { this.solicitanteUsuario = solicitanteUsuario; }
}
