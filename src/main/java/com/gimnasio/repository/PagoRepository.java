/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: PagoRepository.java 
 * Descripción: Acceso a datos de pagos con consultas para el cálculo de morosidad. 
 * Fecha: 18/12/2026 
 */

package com.gimnasio.repository;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de acceso a datos de los pagos.
 * Uso consultas derivadas de Spring Data JPA para el historial del cliente
 * y para obtener el último pago, que es lo que uso para calcular la morosidad.
 */
@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    /**
     * Obtengo el historial de pagos de un cliente, ordenado del más reciente
     * al más antiguo. Lo uso en la vista "Mi Estado de Cuenta".
     *
     * @param cliente cliente cuyos pagos quiero listar
     * @return lista de pagos del cliente ordenados por fecha de vencimiento descendente
     */
    // Muestra el historial de pagos de un cliente
    List<Pago> findByClienteOrderByFechaVencimientoDesc(Usuario cliente);

    /**
     * Obtengo únicamente el último pago del cliente (el de mayor fecha de vencimiento).
     * Lo uso en el PagoService para calcular la morosidad: si su vencimiento
     * es anterior a hoy, el cliente está moroso. El repositorio solo busca
     * el dato; el cálculo lo hace el servicio.
     *
     * @param cliente cliente cuyo último pago quiero obtener
     * @return un Optional con el último pago o vacío si no tiene pagos
     */
    // Para calcular el estado 
    //Trae el
    Optional<Pago> findTopByClienteOrderByFechaVencimientoDesc(Usuario cliente);
}