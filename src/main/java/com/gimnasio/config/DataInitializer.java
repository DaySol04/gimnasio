/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (CÉDULA) 
 * Archivo: DataInitializer.java 
 * Descripción: Carga inicial de usuarios, pagos, clases y reservas de prueba al arrancar la aplicación. 
 * Fecha: 16/12/2026 
 */

package com.gimnasio.config;

import com.gimnasio.model.Clase;
import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import com.gimnasio.repository.UsuarioRepository;
import com.gimnasio.service.ClaseService;
import com.gimnasio.service.PagoService;
import com.gimnasio.service.ReservaService;
import com.gimnasio.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Inicializo la base de datos con datos de prueba al arrancar la aplicación.
 * Se ejecuta una sola vez y solo si la tabla de usuarios está vacía.
 * Mi propósito es dejar listos los escenarios para demostrar las reglas
 * de negocio en la defensa (cliente moroso, cliente al día, clase llena
 * y clase finalizada).
 */
@Configuration
public class DataInitializer {

    /**
     * Cargo los usuarios de prueba, sus pagos, las clases y algunas reservas iniciales.
     * Uso los servicios (no los repositorios) para que se apliquen todas las
     * validaciones del sistema: encriptación de contraseñas, unicidad y reglas de negocio.
     *
     * @param repo repositorio de usuarios, lo uso solo para verificar si la BD está vacía
     * @param usuarioService servicio de usuarios
     * @param claseService servicio de clases
     * @param pagoService servicio de pagos
     * @param reservaService servicio de reservas
     * @return un CommandLineRunner que se ejecuta al iniciar la aplicación
     */
    @Bean
    CommandLineRunner initDatabase(UsuarioRepository repo,
                                   UsuarioService usuarioService,
                                   ClaseService claseService,
                                   PagoService pagoService,
                                   ReservaService reservaService) {
        return args -> {
            // Solo cargo datos si la base está vacía, para no duplicar
            // la información cada vez que reinicio la aplicación.
            if (repo.count() == 0) {

                // ============================================================
                // 1. USUARIOS
                // ============================================================
                // El admin es el único con rol ADMIN; los demás son CLIENTE.
                Usuario admin = new Usuario("Adam Entrenador", "admin", "admin@gimnasio.com",
                        "11111111", "admin123", "ADMIN");
                usuarioService.crear(admin);

                Usuario maria = new Usuario("Maria Cliente", "maria", "maria@gimnasio.com",
                        "22222222", "maria123", "CLIENTE");
                usuarioService.crear(maria);

                Usuario kendall = new Usuario("Kendall Cliente", "kendall", "kendall@gimnasio.com",
                        "303330333", "kendall123", "CLIENTE");
                usuarioService.crear(kendall);

                System.out.println("✅ Usuarios de prueba creados.");

                // ============================================================
                // 2. PAGOS (Escenarios C1 y C2)
                // ============================================================
                // A Maria le registro un pago de hoy y su membresía vence dentro
                // de un mes: queda AL DÍA.
                Pago pagoMaria = new Pago(LocalDate.now(), new BigDecimal("50.00"),
                        LocalDate.now().plusMonths(1), maria);
                pagoService.registrarPago(pagoMaria);

                // A Kendall le registro un pago de hace dos meses y su membresía
                // venció hace un mes: queda MOROSO. Este es el escenario para C1.
                Pago pagoKendall = new Pago(LocalDate.now().minusMonths(2), new BigDecimal("50.00"),
                        LocalDate.now().minusMonths(1), kendall);
                pagoService.registrarPago(pagoKendall);

                System.out.println("✅ Pagos de prueba creados.");

                // ============================================================
                // 3. CLASES (Escenarios C3, C4 y C7)
                // ============================================================
                // Clase futura normal.
                Clase yoga = new Clase("Yoga", admin,
                        LocalDateTime.now().plusDays(2).withHour(10).withMinute(0), 10);
                claseService.guardar(yoga);

                // Clase con cupo 1: Maria la reserva enseguida para dejarla LLENA
                // y demostrar el rechazo por falta de cupo (C3).
                Clase spinning = new Clase("Spinning", admin,
                        LocalDateTime.now().plusDays(3).withHour(18).withMinute(0), 1);
                claseService.guardar(spinning);

                // Clase que ya terminó (fue ayer): me sirve para demostrar que no
                // se puede reservar en clases finalizadas (C4).
                Clase crossfit = new Clase("CrossFit", admin,
                        LocalDateTime.now().minusDays(1), 15);
                claseService.guardar(crossfit);

                // Clase que empieza en 10 minutos: me sirve para probar el límite
                // de cancelación de 15 minutos desde el inicio (C6 y C7).
                Clase funcional = new Clase("Funcional", admin,
                        LocalDateTime.now().plusMinutes(10), 15);
                claseService.guardar(funcional);

                System.out.println("✅ Clases de prueba creadas.");

                // ============================================================
                // 4. RESERVAS (Dejo listos los escenarios para la defensa)
                // ============================================================
                // Hago que Maria reserve Spinning para llenar la clase (queda 1/1).
                reservaService.matricular(spinning, maria);
                // Hago que Maria reserve Funcional para probar el límite de cancelación.
                reservaService.matricular(funcional, maria);

                System.out.println(" Reservas creadas. ¡Sistema listo para la defensa!");
            }
        };
    }
}