package com.belmonte.backend.notificaciones.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String destinatarioCorreo;
    private String titulo;
    @Column(length = 1000)
    private String mensaje;
    private LocalDateTime fecha;
    private boolean leida;

    public Notificacion() {}
    public Long getId() { return id; }
    public String getDestinatarioCorreo() { return destinatarioCorreo; }
    public void setDestinatarioCorreo(String destinatarioCorreo) { this.destinatarioCorreo = destinatarioCorreo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
}
