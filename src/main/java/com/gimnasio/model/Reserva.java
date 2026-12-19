/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: Reserva.java 
 * Descripción: Entidad que representa la matrícula de un cliente en una clase. 
 * Fecha: 16/12/2026 
 */

package com.gimnasio.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad que representa la matrícula de un cliente en una clase.
 * Una reserva nunca se elimina: cuando el cliente o el admin la cancelan,
 * solo cambio su estado a CANCELADA, porque el historial debe conservarse.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Fecha exacta en la que el cliente hizo la reserva
    private LocalDateTime fechaReserva;

    // Muchas reservas pertenecen a un solo cliente
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    // Muchas reservas pertenecen a una sola clase
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clase_id", nullable = false)
    private Clase clase;

    // Toda reserva nueva es ACTIVA.
    // Uso @Enumerated(EnumType.STRING) para guardar el nombre del estado
    // ("ACTIVA" o "CANCELADA") como texto legible en la base de datos.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    public Reserva() {}

    public Reserva(Usuario cliente, Clase clase) {
        this.cliente = cliente;
        this.clase = clase;
        this.fechaReserva = LocalDateTime.now();
        this.estado = EstadoReserva.ACTIVA;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDateTime fechaReserva) { this.fechaReserva = fechaReserva; }
    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }
    public Clase getClase() { return clase; }
    public void setClase(Clase clase) { this.clase = clase; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
}