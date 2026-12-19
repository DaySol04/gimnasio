/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ReservaRepository.java 
 * Descripción: Acceso a datos de reservas con consultas para cupos, duplicados y traslapes. 
 * Fecha: 18/12/2026 
 */

package com.gimnasio.repository;

import com.gimnasio.model.Clase;
import com.gimnasio.model.EstadoReserva;
import com.gimnasio.model.Reserva;
import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de acceso a datos de las reservas.
 * Uso consultas derivadas de Spring Data JPA para los conteos y una consulta JPQL
 * explícita para detectar los traslapes de horario de un cliente.
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Listo todas las reservas de una clase.
     * Lo uso para las operaciones sobre una clase y para calcular cupos.
     *
     * @param clase clase cuyas reservas quiero obtener
     * @return lista de reservas de la clase
     */
    // 1. Obtener todas las reservas de una clase (tambien para calcular cupos)
    List<Reserva> findByClase(Clase clase);

    /**
     * Cuento cuántas reservas de una clase tienen un estado específico.
     * Lo uso para la regla R2 (cupo disponible) y para los conteos del Reporte 1.
     *
     * @param clase clase a consultar
     * @param estado estado a contar (ACTIVA o CANCELADA)
     * @return cantidad de reservas de la clase con ese estado
     */
    // 2. Contar cuántas reservas ACTIVAS hay en una clase ( R2: Cupo disponible)
    long countByClaseAndEstado(Clase clase, EstadoReserva estado);

    /**
     * Busco si un cliente ya tiene una reserva ACTIVA en una clase específica.
     * Lo uso para la regla R5 (sin duplicados).
     *
     * @param cliente cliente a verificar
     * @param clase clase a verificar
     * @param estado estado a filtrar (normalmente ACTIVA)
     * @return un Optional con la reserva si existe
     */
    // 3. Buscar si un cliente ya tiene una reserva ACTIVA en una clase específica (R5: Sin duplicados)
    Optional<Reserva> findByClienteAndClaseAndEstado(Usuario cliente, Clase clase, EstadoReserva estado);

    /**
     * Devuelvo el historial de reservas de un cliente, ordenado de la más reciente
     * a la más antigua.
     *
     * @param cliente cliente cuyas reservas quiero listar
     * @return lista de reservas del cliente
     */
    // 4. Obtener el historial de reservas de un cliente (Para que el cliente vea sus reservas)
    List<Reserva> findByClienteOrderByFechaReservaDesc(Usuario cliente);

    /**
     * Consulta JPQL para detectar choques de horario del cliente (R4).
     * Hay traslape si la reserva activa empieza antes del fin de la nueva clase
     * y termina después del inicio de la nueva clase.
     * No la escribo con nombre derivado porque tiene tres condiciones sobre
     * la clase relacionada y quedaría ilegible.
     *
     * @param cliente cliente a verificar
     * @param fechaInicioNueva inicio de la clase nueva
     * @param fechaFinNueva fin de la clase nueva
     * @return lista de reservas activas que se cruzan con el horario nuevo
     */
    // 5. Buscar choques de horario (Regla R4)
    // Busca si el cliente ya tiene una reserva ACTIVA en una clase donde los horarios se crucen
    // El inicio de la clase nueva es antes del fin de la clase reservada 
    // Y el fin de la clase nueva es despues del inicio de la clase reservada
    @Query("SELECT r FROM Reserva r WHERE r.cliente = :cliente " +
           "AND r.estado = 'ACTIVA' " +
           "AND r.clase.fechaInicio < :fechaFinNueva " +
           "AND r.clase.fechaFin > :fechaInicioNueva")
    List<Reserva> findTraslapes(@Param("cliente") Usuario cliente, 
                                @Param("fechaInicioNueva") LocalDateTime fechaInicioNueva, 
                                @Param("fechaFinNueva") LocalDateTime fechaFinNueva);

    /**
     * Listo las reservas de una clase filtradas por estado.
     * Lo uso en el Reporte 1 para los conteos y la lista de matriculados.
     *
     * @param clase clase a consultar
     * @param estado estado a filtrar
     * @return lista de reservas de la clase con ese estado
     */
    // 6. Para que el administrador monitoree todas las reservas con filtro
    //Tercer avance:
    // traer las reservas de una clase filtrando por estado (ACTIVA o CANCELADA)
    // Se usa para contar cuántos matriculados y cancelados tiene cada clase.
    List<Reserva> findByClaseAndEstado(Clase clase, EstadoReserva estado);
    
    /**
     * Listo las reservas de una clase, ordenadas por fecha de reserva.
     *
     * @param clase clase cuyas reservas quiero listar
     * @return lista de reservas de la clase ordenadas por fecha descendente
     */
    // 7. Para obtener todas las reservas de una clase en específico
    List<Reserva> findByClaseOrderByFechaReservaDesc(Clase clase);

    /**
     * Listo las reservas que tienen un estado específico.
     * Lo uso en el filtro del panel de administrador.
     *
     * @param estado estado a filtrar (ACTIVA o CANCELADA)
     * @return lista de reservas con ese estado
     */
    // Para el filtro del panel de administrador
    List<Reserva> findByEstado(EstadoReserva estado);

    
}