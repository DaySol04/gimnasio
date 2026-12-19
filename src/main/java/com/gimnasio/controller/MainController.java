/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: MainController.java 
 * Descripción: Rutas públicas de login y página de inicio. 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de las rutas públicas principales.
 * Muestra el formulario de login y la página de inicio del sistema.
 */
@Controller

public class MainController{

    /**
     * Muestra el formulario de login personalizado.
     *
     * @return nombre de la vista de login
     */
    // Ruta que muestra el formulario de login
    @GetMapping("/login")
    public String login() {
        return "login"; // Busca el archivo login.html en templates
    }

    /**
     * Muestra la página de inicio después del login.
     *
     * @return nombre de la vista de inicio
     */
    @GetMapping("/")
    public String inicio() {
        return "index"; 
    }
    
}