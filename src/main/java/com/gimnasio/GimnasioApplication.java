/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: GimnasioApplication.java 
 * Descripción: Clase principal que arranca la aplicación Spring Boot. 
 * Fecha: 18/12/2026 
 */
package com.gimnasio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Clase principal del sistema.
 * Levanta el servidor embebido de Spring Boot y escanea los componentes
 * (controladores, servicios, repositorios) del paquete com.gimnasio.
 */

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.gimnasio.repository")
public class GimnasioApplication {

    public static void main(String[] args) {
        SpringApplication.run(GimnasioApplication.class, args);
    }

}
