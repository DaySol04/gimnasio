/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: EstadoReserva.java 
 * Descripción: Enum con los estados posibles de una reserva. 
 * Fecha: 16/12/2026 
 */

package com.gimnasio.model;

/**
 * Estados posibles de una reserva.
 * Uso este enum en lugar de un texto libre para evitar errores de tipeo
 * y para que el borrado lógico funcione: una reserva nunca se elimina
 * de la base de datos, solo cambia a CANCELADA.
 */
public enum EstadoReserva {
    ACTIVA,
    CANCELADA
}
