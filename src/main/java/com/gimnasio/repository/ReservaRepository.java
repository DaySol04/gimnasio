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

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // 1. Obtener todas las reservas de una clase (tambien para calcular cupos)
    List<Reserva> findByClase(Clase clase);

    // 2. Contar cuántas reservas ACTIVAS hay en una clase ( R2: Cupo disponible)
    long countByClaseAndEstado(Clase clase, EstadoReserva estado);

    // 3. Buscar si un cliente ya tiene una reserva ACTIVA en una clase específica (R5: Sin duplicados)
    Optional<Reserva> findByClienteAndClaseAndEstado(Usuario cliente, Clase clase, EstadoReserva estado);

    // 4. Obtener el historial de reservas de un cliente (Para que el cliente vea sus reservas)
    List<Reserva> findByClienteOrderByFechaReservaDesc(Usuario cliente);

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

    // 6. Para que el administrador monitoree todas las reservas con filtro
    //Tercer avance:
    // traer las reservas de una clase filtrando por estado (ACTIVA o CANCELADA)
    // Se usa para contar cuántos matriculados y cancelados tiene cada clase.
    List<Reserva> findByClaseAndEstado(Clase clase, EstadoReserva estado);
    
    // 7. Para obtener todas las reservas de una clase en específico
    List<Reserva> findByClaseOrderByFechaReservaDesc(Clase clase);

    // Para el filtro del panel de administrador
    List<Reserva> findByEstado(EstadoReserva estado);

    
}