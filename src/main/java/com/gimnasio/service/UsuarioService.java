/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: UsuarioService.java 
 * Descripción: Lógica de negocio de usuarios: encriptación, unicidad, actualización y recuperación de contraseña. 
 * Fecha: 18/12/2026 
 */

// Aquí va la lógica, donde se encriptará la contraseña y se validará que no se dupliquen correos y cédulas

package com.gimnasio.service;

import com.gimnasio.model.Usuario;
import com.gimnasio.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de lógica de negocio de los usuarios.
 * Se encarga de encriptar contraseñas, validar unicidad de correo/cédula/username,
 * hacer el borrado lógico y generar contraseñas temporales.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Dependencias por el constructor
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Listo todos los usuarios del sistema.
     *
     * @return lista de todos los usuarios
     */
    // Listar todos los usuarios (usado pro el admin)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    /**
     * Busco un usuario por su ID.
     *
     * @param id id del usuario
     * @return el usuario encontrado
     * @throws IllegalArgumentException si el usuario no existe
     */
    // Buscar por ID
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    /**
     * Busco un usuario por su username. Si no existe, devuelvo null.
     * Lo uso para obtener el usuario de la sesión en perfil y reservas.
     *
     * @param username nombre de usuario
     * @return el usuario encontrado o null si no existe
     */
    // Buscar por Username (para el Login)
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username).orElse(null);
    }

    /**
     * Creo un usuario nuevo validando que el correo y la cédula no estén repetidos.
     * Antes de guardar, encripto la contraseña con BCrypt.
     *
     * @param usuario usuario a crear
     * @throws IllegalArgumentException si el correo o la cédula ya están registrados
     */
    // CREAR USUARIO (validaciones del Módulo 1 y 2)
    public void crear(Usuario usuario) {
        // Validar correo único
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        // Validar cédula única
        if (usuarioRepository.existsByCedula(usuario.getCedula())) {
            throw new IllegalArgumentException("La cédula ya está registrada");
        }
        
        // Encriptar la contraseña antes de guardarla
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        // Guardar en la base de datos
        usuarioRepository.save(usuario);
    }

    /**
     * Desactivo un usuario aplicando borrado lógico.
     * No lo elimino de la base de datos: solo lo marco como inactivo
     * para que no pueda iniciar sesión y conservar su historial.
     *
     * @param id id del usuario a desactivar
     */
    // DESACTIVAR (Borrado lógico)
    public void desactivar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    /**
     * Genero una contraseña temporal para un usuario a partir de su correo.
     * La encripto y la guardo en la base de datos, y devuelvo el texto plano
     * para mostrarlo en pantalla (en un sistema real se enviaría por correo).
     *
     * @param email correo del usuario
     * @return la contraseña temporal en texto plano
     * @throws IllegalArgumentException si no existe una cuenta con ese correo
     */
    //Genera una contraseña temporal
    public String recuperarPassword(String email) {
    Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("No existe una cuenta con ese correo"));
    
    // Genera una contraseña temporal aleatoria (ej: "temp1234")
    String passTemporal = "temp" + (int)(Math.random() * 9000 + 1000);
    
    // Se encripta y se guarda
    usuario.setPassword(passwordEncoder.encode(passTemporal));
    usuarioRepository.save(usuario);
    
    return passTemporal; // Se retorna la contraseña en texto plano para mostrarla en pantalla
}


    /**
     * Actualizo los datos de un usuario existente.
     * Valido que el correo, la cédula y el username no pertenezcan a otro usuario.
     * Si la contraseña viene vacía, conservo la que ya tenía; si viene con texto,
     * la encripto antes de guardar.
     * Guardo el usuario original de la base de datos para no perder sus pagos ni reservas.
     *
     * @param usuarioEditado datos nuevos del usuario
     * @throws IllegalArgumentException si el correo, la cédula o el username ya están en uso por otro usuario
     */
    public void actualizar(Usuario usuarioEditado) {
        // 1. Se busca el usuario original en la base de datos
        Usuario usuarioDB = buscarPorId(usuarioEditado.getId());

        // 2. Validar correo único (que no sea el mismo de este usuario)
        usuarioRepository.findByEmail(usuarioEditado.getEmail()).ifPresent(u -> {
            if (!u.getId().equals(usuarioEditado.getId())) {
                throw new IllegalArgumentException("El correo ya está registrado por otro usuario");
            }
        });

        // 3. Validar cédula única
        usuarioRepository.findByCedula(usuarioEditado.getCedula()).ifPresent(u -> {
            if (!u.getId().equals(usuarioEditado.getId())) {
                throw new IllegalArgumentException("La cédula ya está registrada por otro usuario");
            }
        });

        // 4. Validar username único
        usuarioRepository.findByUsername(usuarioEditado.getUsername()).ifPresent(u -> {
            if (!u.getId().equals(usuarioEditado.getId())) {
                throw new IllegalArgumentException("El nombre de usuario ya está en uso");
            }
        });

        // 5. Manejo de la contraseña: si viene vacía, se mantiene la que ya tenía
        if (usuarioEditado.getPassword() == null || usuarioEditado.getPassword().trim().isEmpty()) {
            usuarioEditado.setPassword(usuarioDB.getPassword());
        } else {
            // Si escribió una nueva, se encripta
            usuarioEditado.setPassword(passwordEncoder.encode(usuarioEditado.getPassword()));
        }

        // 6. Se mantiene el rol y el estado original 
        usuarioEditado.setRol(usuarioDB.getRol());
        usuarioEditado.setActivo(usuarioDB.isActivo());

        // 7. Se actualizan los datos del usuario original de la BD
        usuarioDB.setNombre(usuarioEditado.getNombre());
        usuarioDB.setUsername(usuarioEditado.getUsername());
        usuarioDB.setEmail(usuarioEditado.getEmail());
        usuarioDB.setCedula(usuarioEditado.getCedula());
        usuarioDB.setPassword(usuarioEditado.getPassword());
        usuarioDB.setRol(usuarioEditado.getRol());
        usuarioDB.setActivo(usuarioEditado.isActivo());

        // 8. Se guarda el usuario que está conectado a la base de datos (con sus pagos y reservas intactos)
        usuarioRepository.save(usuarioDB);
    }
}