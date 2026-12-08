package com.gimnasio.service;

import com.gimnasio.model.*;
import com.gimnasio.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final PagoService pagoService; // Para validar si esta moroso

    public ReservaService(ReservaRepository reservaRepository, PagoService pagoService) {
        this.reservaRepository = reservaRepository;
        this.pagoService = pagoService;
    }

    // --- MATRÍCULA (Aplica R1, R2, R3, R4, R5) ---
    @Transactional
    public Reserva matricular(Clase clase, Usuario cliente) {
        LocalDateTime ahora = LocalDateTime.now();

        // R1: Cliente al día puede matricularse
        if (pagoService.estaMoroso(cliente)) {
            throw new IllegalArgumentException("No puede matricularse porque tiene pagos pendientes (Moroso).");
        }

        // R3: Clase vigente, no se puede matricular una clase que ya finalizó
        if (clase.getFechaFin().isBefore(ahora)) {
            throw new IllegalArgumentException("No puede matricularse en una clase que ya finalizó.");
        }

        // R2: Cupo disponible, cuenta las reservas y las compara con el máximo
        long activas = reservaRepository.countByClaseAndEstado(clase, EstadoReserva.ACTIVA);
        if (activas >= clase.getCupoMaximo()) {
            throw new IllegalArgumentException("La clase está llena. No hay cupos disponibles.");
        }

        // R5: Sin duplicados, no se pueden tener dos reservas activas en la misma clase
        if (reservaRepository.findByClienteAndClaseAndEstado(cliente, clase, EstadoReserva.ACTIVA).isPresent()) {
            throw new IllegalArgumentException("Ya tiene una reserva activa en esta misma clase.");
        }

        // R4: Sin choque de horario, no puedn haber clases en horarios que se crucen
        List<Reserva> traslapes = reservaRepository.findTraslapes(cliente, clase.getFechaInicio(), clase.getFechaFin());
        if (!traslapes.isEmpty()) {
            throw new IllegalArgumentException("Ya tiene otra clase reservada en este mismo horario.");
        }

        // Si pasó todas las validaciones, se crea la reserva
        Reserva nuevaReserva = new Reserva(cliente, clase);
        return reservaRepository.save(nuevaReserva);
    }

    // --- CANCELACIÓN POR EL CLIENTE (R6, R7) ---
    @Transactional
    public void cancelarPorCliente(Long reservaId, Usuario cliente) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));

        // Validar que la reserva sea del cliente
        if (!reserva.getCliente().getId().equals(cliente.getId())) {
            throw new IllegalArgumentException("No tiene permiso para cancelar esta reserva.");
        }

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalArgumentException("Esta reserva ya está cancelada.");
        }

        // R7: Límite de 15 minutos de inicio para reservar una clase
        LocalDateTime limite = reserva.getClase().getFechaInicio().plusMinutes(15);
        if (LocalDateTime.now().isAfter(limite)) {
            throw new IllegalArgumentException("Ya pasaron los 15 minutos desde el inicio de la clase. No puede cancelar.");
        }

        // R6: Cancelación  (no se borra solo cambia de estado)
        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    // --- CANCELACIÓN POR EL ADMINISTRADOR (R8) ---
    // el admin puede cancelar en cualquier momento
    @Transactional
    public void cancelarPorAdmin(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));
        
        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    // --- CANCELACIÓN GRUPAL SI SE CANCELA UNA CLASE (R9) ---
    // si una clase se cancula todas sus reservas pasan a CANCELADA
    @Transactional
    public void cancelarReservasPorClase(Clase clase) {
        List<Reserva> reservas = reservaRepository.findByClase(clase);
        for (Reserva r : reservas) {
            if (r.getEstado() == EstadoReserva.ACTIVA) {
                r.setEstado(EstadoReserva.CANCELADA);
                reservaRepository.save(r);
            }
        }
    }

    // --- MÉTODOS DE CONSULTA ---
    public List<Reserva> historialCliente(Usuario cliente) {
        return reservaRepository.findByClienteOrderByFechaReservaDesc(cliente);
    }

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }
    
    public List<Reserva> listarPorClase(Clase clase) {
        return reservaRepository.findByClaseOrderByFechaReservaDesc(clase);
    }
    
    public List<Reserva> listarPorEstado(EstadoReserva estado) {
        return reservaRepository.findByEstado(estado);
    }
}