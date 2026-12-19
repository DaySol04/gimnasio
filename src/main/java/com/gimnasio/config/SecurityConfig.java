/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (CÉDULA) 
 * Archivo: SecurityConfig.java 
 * Descripción: Configuración de Spring Security: encriptación BCrypt, autenticación y reglas de acceso por rol. 
 * Fecha: 16/12/2026 
 */

package com.gimnasio.config;

import com.gimnasio.service.UsuarioDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración central de seguridad del sistema.
 * Aquí defino el encriptador de contraseñas, el proveedor de autenticación
 * y las reglas de acceso a cada ruta según el rol del usuario.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UsuarioDetailsService usuarioDetailsService;

    public SecurityConfig(UsuarioDetailsService usuarioDetailsService) {
        this.usuarioDetailsService = usuarioDetailsService;
    }

    /**
     * Define el encriptador de contraseñas.
     * Uso BCrypt porque es un algoritmo de hash de una sola vía:
     * la contraseña original no se puede recuperar desde la base de datos.
     *
     * @return el encriptador BCrypt configurado
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Conecto el servicio de búsqueda de usuarios con el encriptador.
     * Así, cuando alguien hace login, Spring busca al usuario por su username
     * y compara la contraseña ingresada contra el hash almacenado.
     *
     * @return el proveedor de autenticación configurado
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(usuarioDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Defino las reglas de acceso del sistema.
     * Las rutas se evalúan de arriba hacia abajo: la primera coincidencia gana.
     * Por eso pongo las reglas más específicas antes que anyRequest().
     *
     * @param http objeto de configuración de seguridad web
     * @return la cadena de filtros de seguridad
     * @throws Exception si ocurre un error al construir la cadena
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // 1. Rutas públicas: accesibles sin iniciar sesión.
                //    Incluyo /error para que Spring pueda mostrar la página 403.
                .requestMatchers("/login", "/registro", "/recuperar", "/error", "/css/**", "/js/**").permitAll()

                // 2. Rutas exclusivas del ADMIN:
                //    gestión de usuarios, creación de clases, registro de pagos,
                //    monitoreo de reservas y reportes.
                //    Las protejo aquí (no solo en la vista) porque el PDF exige
                //    que la seguridad real esté en el servidor, no solo botones ocultos.
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/clases/nuevo", "/clases/guardar").hasRole("ADMIN")
                .requestMatchers("/pagos", "/pagos/nuevo", "/pagos/guardar").hasRole("ADMIN")
                .requestMatchers("/reservas/admin", "/reservas/admin/cancelar/**").hasRole("ADMIN")
                .requestMatchers("/reportes/**").hasRole("ADMIN")

                // 3. Rutas compartidas: cualquier usuario autenticado puede ver
                //    la oferta de clases y editar su propio perfil.
                .requestMatchers("/clases/**", "/perfil").authenticated()

                // 4. Rutas exclusivas del CLIENTE: su estado de cuenta,
                //    sus reservas y las acciones de matrícula/cancelación.
                .requestMatchers("/pagos/mis-pagos").hasRole("CLIENTE")
                .requestMatchers("/reservas/mis-reservas", "/reservas/cancelar/**", "/reservas/matricular/**").hasRole("CLIENTE")

                // 5. Cualquier otra ruta requiere estar autenticado.
                .anyRequest().authenticated()
            )

            // Si un cliente intenta entrar a una ruta de admin, Spring devuelve 403.
            // Con accessDeniedPage evito que lo redirija al login por defecto.
            .exceptionHandling(ex -> ex.accessDeniedPage("/error"))

            // Configuración del formulario de login personalizado.
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            // Configuración del cierre de sesión.
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}