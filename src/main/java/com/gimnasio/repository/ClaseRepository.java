/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ClaseRepository.java 
 * Descripción: Acceso a datos de clases con consultas derivadas de JPA. 
 * Fecha: 18/12/2026 
 */

package com.gimnasio.repository;

import com.gimnasio.model.Clase;
import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de acceso a datos de las clases.
 * Uso consultas derivadas de Spring Data JPA para listar clases por fecha,
 * validar traslapes del entrenador y filtrar por rango de fechas para el Reporte 1.
 */
@Repository
public interface ClaseRepository extends JpaRepository<Clase, Long> {
    
    /**
     * Listo todas las clases ordenadas de la más próxima a la más lejana.
     *
     * @return lista de clases ordenadas por fecha de inicio ascendente
     */
    // Para listar las clases ordenadas por fecha
    List<Clase> findAllByOrderByFechaInicioAsc();

    /**
     * Busco las clases de un entrenador cuyos horarios se crucen con un rango dado.
     * Hay traslape si la clase existente empieza antes del fin del nuevo rango
     * y termina después del inicio del nuevo rango.
     * Lo uso para impedir que un entrenador tenga dos clases al mismo tiempo.
     *
     * @param entrenador entrenador a verificar
     * @param fechaFin fin del rango nuevo
     * @param fechaInicio inicio del rango nuevo
     * @return lista de clases que se cruzan con el rango
     */
    // Para validar traslapes de un entrenador
    // Busca clases del mismo entrenador donde el inicio sea menor al fin de la nueva clase y el fin sea mayor al inicio de la nueva clase.
    List<Clase> findByEntrenadorAndFechaInicioLessThanAndFechaFinGreaterThan(
            Usuario entrenador, LocalDateTime fechaFin, LocalDateTime fechaInicio);

    /**
     * Busco las clases cuya fecha de inicio esté dentro de un rango.
     * Lo uso en el Reporte 1 para filtrar por fecha inicial y final.
     *
     * @param inicio fecha y hora de inicio del rango
     * @param fin fecha y hora de fin del rango
     * @return lista de clases dentro del rango, ordenadas por fecha de inicio
     */
    //  traer solo las clases cuya fecha esté dentro del rango que el admin elija, ordenadas por fecha.
    List<Clase> findByFechaInicioBetweenOrderByFechaInicioAsc(LocalDateTime inicio, LocalDateTime fin);
}