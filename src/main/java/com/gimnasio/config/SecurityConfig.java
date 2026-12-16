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

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UsuarioDetailsService usuarioDetailsService;

    public SecurityConfig(UsuarioDetailsService usuarioDetailsService) {
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(usuarioDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // 2 avance: Reeglas de acceso para pagos y reservas 
    // Solo el admi puede ingresar a pagos
    // Y ell cliente solo a su cuenta y reservas 
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // 1. Rutas públicas
                .requestMatchers("/login", "/registro", "/recuperar", "/error", "/css/**", "/js/**").permitAll()
                
                // 2. Rutas de Administrador 
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/clases/nuevo", "/clases/guardar").hasRole("ADMIN")
                .requestMatchers("/pagos", "/pagos/nuevo", "/pagos/guardar").hasRole("ADMIN")
                .requestMatchers("/reportes/**").hasRole("ADMIN")
                
                // 3. Rutas de Clientes y usuarios logueados
                .requestMatchers("/clases/**", "/perfil").authenticated()
                .requestMatchers("/pagos/mis-pagos").hasRole("CLIENTE")

                .requestMatchers("/reservas/admin", "/reservas/admin/cancelar/**").hasRole("ADMIN")
                .requestMatchers("/reservas/mis-reservas", "/reservas/cancelar/**", "/reservas/matricular/**").hasRole("CLIENTE")
                
                .anyRequest().authenticated()
            )
            
            // ESTA ES LA LÍNEA QUE TE MUESTRA EL ERROR 403 EN VEZ DEL LOGIN
            .exceptionHandling(ex -> ex.accessDeniedPage("/error"))
            
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}