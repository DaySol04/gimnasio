/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: UsuarioDetailsService.java 
 * Descripción: Puente entre la base de datos y Spring Security para autenticar usuarios. 
 * Fecha: 18/12/2026 
 */

// Conexion entre BD y sprin security, le dice al sistema como buscarl al usuario y que rol tiene

package com.gimnasio.service;

import com.gimnasio.model.Usuario;
import com.gimnasio.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Servicio que conecta la base de datos con Spring Security.
 * Busca al usuario por su username, arma el objeto UserDetails con su rol
 * y su estado activo, y se lo entrega a Spring Security para que haga la autenticación.
 */
//Contiene la logica de negocio para la seguridad
@Service 

public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Busca al usuario en la base de datos y lo convierte en un UserDetails
     * que Spring Security pueda entender.
     * Uso el prefijo "ROLE_" porque Spring Security lo exige para reconocer los roles.
     * Si el usuario está inactivo, Spring Security bloquea el login.
     *
     * @param username nombre de usuario ingresado en el login
     * @return los datos del usuario para Spring Security
     * @throws UsernameNotFoundException si el usuario no existe
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Se busca al usuario en la base de datos
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // Spring Security necesita saber el rol, por lo que en la BD se guarda como "ADMIN" o "CLIENTE"
        // Spring Security espera que empiece con "ROLE_"
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + usuario.getRol());

        return new User(
                usuario.getUsername(),
                usuario.getPassword(), //Contraseña encriptada
                usuario.isActivo(), // Si es false, no lo deja entrar
                true, // accountNonExpired, la cuenta no ha expirado
                true, // credentialsNonExpired, las credenciales no han expirado
                true, // accountNonLocked, la cuenta no esta bloqueada
                Collections.singletonList(authority)
        );
    }
}