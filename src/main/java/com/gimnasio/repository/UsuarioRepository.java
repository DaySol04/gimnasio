/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: UsuarioRepository.java 
 * Descripción: Acceso a datos de usuarios con consultas derivadas de JPA. 
 * Fecha: 16/12/2026 
 */

package com.gimnasio.repository;

import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de acceso a datos de los usuarios.
 * No escribo SQL a mano: uso consultas derivadas de Spring Data JPA,
 * que se generan a partir del nombre del método.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busco un usuario por su nombre de usuario exacto.
     * Lo uso en el login (UsuarioDetailsService) y en el perfil.
     *
     * @param username nombre de usuario a buscar
     * @return un Optional con el usuario si existe, o vacío si no
     */
    Optional<Usuario> findByUsername(String username);

    /**
     * Busco un usuario por su correo electrónico.
     * Lo uso para validar que el correo no se repita al crear y al editar,
     * y también en la recuperación de contraseña.
     *
     * @param email correo electrónico a buscar
     * @return un Optional con el usuario si existe, o vacío si no
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Verifico si ya existe un usuario con ese correo.
     * Lo uso en la validación de correo único del servicio.
     *
     * @param email correo a verificar
     * @return true si ya existe, false si está disponible
     */
    boolean existsByEmail(String email);

    /**
     * Verifico si ya existe un usuario con esa cédula.
     * Lo uso en la validación de cédula única del servicio.
     *
     * @param cedula cédula a verificar
     * @return true si ya existe, false si está disponible
     */
    boolean existsByCedula(String cedula);

    /**
     * Busco un usuario por su cédula.
     * Lo uso en la validación de unicidad al editar, para saber
     * a quién pertenece la cédula.
     *
     * @param cedula cédula a buscar
     * @return un Optional con el usuario si existe, o vacío si no
     */
    Optional<Usuario> findByCedula(String cedula);
}