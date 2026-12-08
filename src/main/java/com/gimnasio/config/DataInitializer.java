//Crear el entrenador y cliente automaticamente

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

@Configuration
public class DataInitializer {
    
    @Bean
    CommandLineRunner initDatabase(UsuarioRepository repo, 
                                   UsuarioService usuarioService,
                                   ClaseService claseService,
                                   PagoService pagoService,
                                   ReservaService reservaService) {
        return args -> {
            if (repo.count() == 0) {

                // 1. CREACIÓN DE USUARIOS
                Usuario admin = new Usuario("Adam Entrenador", "admin", "admin@gimnasio.com", "11111111", "admin123", "ADMIN");
                usuarioService.crear(admin);
                
                Usuario maria = new Usuario("Maria Cliente", "maria", "maria@gimnasio.com", "22222222", "maria123", "CLIENTE");
                usuarioService.crear(maria);
                
                Usuario kendall = new Usuario("Kendall Cliente", "kendall", "kendall@gimnasio.com", "303330333", "kendall123", "CLIENTE");
                usuarioService.crear(kendall);
                
                System.out.println("Usuarios de prueba creados exitosamente.");

                // 2. CREACIÓN DE PAGOS C1 y C2
                // Maria está al dia (paga hoy y vence en 1 mes)
                Pago pagoMaria = new Pago(LocalDate.now(), new BigDecimal("50.00"), LocalDate.now().plusMonths(1), maria);
                pagoService.registrarPago(pagoMaria);

                // Kendall está MOROSO (pago vencido hace 1 mes)
                Pago pagoKendall = new Pago(LocalDate.now().minusMonths(2), new BigDecimal("50.00"), LocalDate.now().minusMonths(1), kendall);
                pagoService.registrarPago(pagoKendall);
                
                System.out.println("Pagos de prueba creados exitosamente.");

                // 3. CREACIÓN DE CLASES C3, C4, C7
                
                // Clase 1: Normal 
                Clase yoga = new Clase("Yoga", admin, LocalDateTime.now().plusDays(2).withHour(10).withMinute(0), 10);
                claseService.guardar(yoga);

                // Clase 2: clase llena (Caso C3) Cupo 1, María la reservará
                Clase spinning = new Clase("Spinning", admin, LocalDateTime.now().plusDays(3).withHour(18).withMinute(0), 1);
                claseService.guardar(spinning);

                // Clase 3: clase finalizada (Caso C4) - No dejará reservar
                Clase crossfit = new Clase("CrossFit", admin, LocalDateTime.now().minusDays(1), 15);
                claseService.guardar(crossfit);

                // Clase 4: Clase a punto de empezar (Caso C6 y C7) - Empieza en 10 min para probar el límite de 15min
                Clase funcional = new Clase("Funcional", admin, LocalDateTime.now().plusMinutes(10), 15);
                claseService.guardar(funcional);
                
                System.out.println("Clases de prueba creadas exitosamente.");

                // 4. CREACIÓN DE RESERVAS (Módulo 5)
                // Maria reservará Spinning para dejarla LLENA (Caso C3)
                reservaService.matricular(spinning, maria);
                
                // Maria reservará Funcional (Para probar lo de los 15 minutos)
                reservaService.matricular(funcional, maria);
                
                System.out.println("Reservas de prueba creadas exitosamente.");
            }
        };
    }
}