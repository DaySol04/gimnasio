/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: PagoService.java 
 * Descripción: Lógica de negocio de pagos y cálculo de morosidad. 
 * Fecha: 18/12/2026 
 */

package com.gimnasio.service;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import com.gimnasio.repository.PagoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Servicio de lógica de negocio de los pagos.
 * Valida los datos del pago, calcula la morosidad del cliente
 * y devuelve el historial de pagos.
 */
@Service
public class PagoService {

    private final PagoRepository pagoRepository;

    public PagoService(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    /**
     * Registro un pago nuevo.
     * Valido que el cliente esté activo, que la fecha de vencimiento sea
     * posterior a la fecha de pago y que el monto sea mayor a cero.
     *
     * @param pago pago a registrar
     * @throws IllegalArgumentException si el cliente está inactivo, las fechas son inválidas o el monto no es positivo
     */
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

    /**
     * Calculo si un cliente está moroso.
     * Busco su último pago y comparo su fecha de vencimiento con la fecha actual.
     * Si no tiene pagos o el último pago ya venció, el cliente es moroso.
     *
     * @param cliente cliente a evaluar
     * @return true si está moroso, false si está al día
     */
    // 2. Calcular estado de morosidad 
    // 
    public boolean estaMoroso(Usuario cliente) {
        return pagoRepository.findTopByClienteOrderByFechaVencimientoDesc(cliente)
            .map(ultimoPago -> ultimoPago.getFechaVencimiento().isBefore(LocalDate.now()))
            .orElse(true); // Si no tiene pagos, es moroso
    }

    /**
     * Devuelvo el historial de pagos de un cliente, ordenado del más reciente
     * al más antiguo.
     *
     * @param cliente cliente cuyos pagos quiero listar
     * @return lista de pagos del cliente
     */
    // 3. Historial para el cliente
    public List<Pago> historialPagos(Usuario cliente) {
        return pagoRepository.findByClienteOrderByFechaVencimientoDesc(cliente);
    }

    /**
     * Listo todos los pagos del sistema.
     *
     * @return lista de todos los pagos
     */
    // 4. Listar todos los pagos (para el admin)
    public List<Pago> listarTodos() {
        return pagoRepository.findAll();
    }
}