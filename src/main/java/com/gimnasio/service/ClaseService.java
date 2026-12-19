/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ClaseService.java 
 * Descripción: Lógica de negocio de las clases: listado, cálculo de hora fin y validación de traslapes. 
 * Fecha: 18/12/2026 
 */

package com.gimnasio.service;

import com.gimnasio.model.Clase;
import com.gimnasio.model.Usuario;
import com.gimnasio.repository.ClaseRepository;
import com.gimnasio.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de lógica de negocio de las clases.
 * Calcula la hora de fin sumando una hora a la de inicio y valida que
 * el entrenador no tenga otra clase en un horario que se cruce.
 */
@Service
public class ClaseService {

    private final ClaseRepository claseRepository;
    private final UsuarioRepository usuarioRepository;

    public ClaseService(ClaseRepository claseRepository, UsuarioRepository usuarioRepository) {
        this.claseRepository = claseRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Listo todas las clases ordenadas por fecha de inicio ascendente.
     *
     * @return lista de clases ordenadas
     */
    //Para obtener las clases ordenadas por fecha
    public List<Clase> listarTodas() {
        return claseRepository.findAllByOrderByFechaInicioAsc();
    }

    /**
     * Guardo una clase nueva.
     * Calculo la hora de fin (inicio + 1 hora) y verifico que el entrenador
     * no tenga otra clase en un horario que se cruce.
     *
     * @param clase clase a guardar
     * @throws IllegalArgumentException si el entrenador ya tiene una clase en ese horario
     */
    public void guardar(Clase clase) {
        // Calcula la hora de fin (inicio + 1 hora)
        LocalDateTime inicio = clase.getFechaInicio();
        LocalDateTime fin = inicio.plusHours(1);
        clase.setFechaFin(fin);

        // Valida si hay choque de horario con el entrenador, se busca si el entrenador ya tiene una clase que se cruce con este horario
        List<Clase> choques = claseRepository.findByEntrenadorAndFechaInicioLessThanAndFechaFinGreaterThan(
                clase.getEntrenador(), fin, inicio);

        if (!choques.isEmpty()) {
            throw new IllegalArgumentException("El entrenador ya tiene una clase asignada en este horario.");
        }

        // Guarda en la base de datos
        claseRepository.save(clase);
    }

    /**
     * Busco una clase por su ID.
     * Lo uso desde ReservaController y desde el formulario de reservas.
     *
     * @param id id de la clase
     * @return la clase encontrada
     * @throws IllegalArgumentException si la clase no existe
     */
        // Método para buscar una clase por su ID (usado en Reservas y Controladores)
    public Clase buscarPorId(Long id) {
        return claseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada con el ID: " + id));
    }
}