/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: AuthController.java 
 * Descripción: Rutas de registro, recuperación de contraseña y perfil del usuario logueado. 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.model.Usuario;
import com.gimnasio.service.UsuarioService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

/**
 * Controlador de autenticación y perfil.
 * Maneja el registro de clientes, la recuperación de contraseña y la edición
 * del perfil del usuario que tiene la sesión activa.
 */
@Controller

public class AuthController {
    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    //---------------------Metodo Registro-------------------------

    /**
     * Muestra el formulario de registro con un Usuario vacío.
     *
     * @param model modelo para la vista
     * @return nombre de la vista de registro
     */
    // 1. Mostrar el formulario de registro
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro"; // Buscará registro.html
    }

    /**
     * Procesa el registro de un nuevo cliente.
     * Fuerza el rol a CLIENTE para que nadie pueda registrarse como administrador
     * desde la web, y captura los errores de unicidad del servicio para mostrarlos
     * en el formulario.
     *
     * @param usuario datos del formulario
     * @param result resultado de la validación de formato
     * @param model modelo para la vista
     * @return redirección al login si todo sale bien, o la vista de registro con error
     */
    // 2. Procesar el formulario
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result, Model model) {
        // Si hay errores de formato 
        if (result.hasErrors()) {
            return "registro"; // Vuelve al formulario con los errores
        }

        try {
            //Se fuerza el rol a CLIENTE por seguridad, para que no puedan registrarse como admin
            usuario.setRol("CLIENTE");
            usuarioService.crear(usuario); 
            return "redirect:/login?exito";
        } catch (IllegalArgumentException e) {
            // Captura del "El correo ya está registrado" o "Cédula ya registrada"
            model.addAttribute("errorRegistro", e.getMessage());
            return "registro";
        }
    }
    // --------------------Recuperar contraseña --------------   

    /**
     * Muestra la vista de recuperación de contraseña.
     *
     * @return nombre de la vista
     */
    @GetMapping("/recuperar")
    public String mostrarRecuperar() {
        return "recuperar";
    }

    /**
     * Procesa la recuperación de contraseña.
     * Le pide al servicio una contraseña temporal, la encripta en la BD
     * y la muestra en pantalla para que el usuario pueda entrar.
     *
     * @param email correo ingresado en el formulario
     * @param model modelo para la vista
     * @return la vista de recuperación con el mensaje o el error
     */
    @PostMapping("/recuperar")
    public String procesarRecuperar(@RequestParam("email") String email, Model model) {
        System.out.println("--> Recibí el correo: " + email); 
        try {
            //Se genera una contraseña temporal y la encripta en la BD
            String passTemp = usuarioService.recuperarPassword(email);
            model.addAttribute("mensajeExito", "Contraseña restablecida. Tu nueva contraseña temporal es: " + passTemp); //Muestra la contraseña temporal en pantalla
            System.out.println("--> Contraseña generada: " + passTemp);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorRecuperar", e.getMessage());
        }
        return "recuperar";
    }
    //------------------------Perfil----------------------------

    /**
     * Muestra el perfil del usuario que tiene la sesión activa.
     * Uso el username de Authentication para no depender de un ID que pueda
     * ser manipulado desde el HTML.
     *
     * @param authentication usuario autenticado de la sesión actual
     * @param model modelo para la vista
     * @return nombre de la vista de perfil
     */
    //Muestra los datos del usuario que tiene la sesión activa
    @GetMapping("/perfil")
    public String verPerfil(Authentication authentication, Model model) {
        String username = authentication.getName(); // Devuelve el username del usuario actual
        Usuario usuario = usuarioService.buscarPorUsername(username); 
        model.addAttribute("usuario", usuario);
        return "perfil";
    }

    /**
     * Procesa la edición del perfil del usuario logueado.
     * Fuerzo el ID con el del usuario autenticado para que solo pueda editar
     * su propio perfil y no el de otro usuario manipulando el formulario.
     *
     * @param usuario datos enviados desde el formulario
     * @param authentication usuario autenticado de la sesión actual
     * @param model modelo para la vista
     * @return redirección al inicio si guarda bien, o la vista de perfil con error
     */
    //Procesa la edición del perfil del usuario logueado 
    @PostMapping("/perfil")
    public String actualizarPerfil(@ModelAttribute("usuario") Usuario usuario, Authentication authentication, Model model) {
        try {
            //Se busca al usuario original en la BD usando el username de la sesión
            Usuario usuarioActual = usuarioService.buscarPorUsername(authentication.getName());
            
            //Se fuerza al ID para que el usuario solo pueda ditar su propio perfil
            usuario.setId(usuarioActual.getId()); 
            usuarioService.actualizar(usuario);
            return "redirect:/?perfilActualizado";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorPerfil", e.getMessage());
            return "perfil";
        }
    }
}