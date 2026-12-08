package com.gimnasio.service;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import com.gimnasio.repository.PagoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;

    public PagoService(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    // 1. Registrar pago con sus validaciones
    // Valida que ell cliente este activo
    // El vencimiento sea despues del pago
    // Monto mayor a cero
    @Transactional
    public void registrarPago(Pago pago) {
        if (!pago.getCliente().isActivo()) {
            throw new IllegalArgumentException("No se puede registrar un pago a un cliente inactivo.");
        }
        if (!pago.getFechaVencimiento().isAfter(pago.getFechaPago())) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser posterior a la fecha de pago.");
        }
        if (pago.getMonto() == null || pago.getMonto().signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
        pagoRepository.save(pago);
    }

    // 2. Calcular estado de morosidad 
    // 
    public boolean estaMoroso(Usuario cliente) {
        return pagoRepository.findTopByClienteOrderByFechaVencimientoDesc(cliente)
            .map(ultimoPago -> ultimoPago.getFechaVencimiento().isBefore(LocalDate.now()))
            .orElse(true); // Si no tiene pagos, es moroso
    }

    // 3. Historial para el cliente
    public List<Pago> historialPagos(Usuario cliente) {
        return pagoRepository.findByClienteOrderByFechaVencimientoDesc(cliente);
    }

    // 4. Listar todos los pagos (para el admin)
    public List<Pago> listarTodos() {
        return pagoRepository.findAll();
    }
}