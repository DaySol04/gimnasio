/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: UsuarioController.java 
 * Descripción: Rutas de gestión de usuarios (listado, creación, edición y desactivación). 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.model.Usuario;
import com.gimnasio.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controlador de la gestión de usuarios (solo ADMIN).
 * Lista, crea, edita y desactiva usuarios. La desactivación es un borrado
 * lógico: se cambia el campo activo a false, no se elimina el registro.
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Muestra la lista de todos los usuarios.
     *
     * @param model modelo para la vista
     * @param authentication usuario autenticado, lo paso al modelo para saber
     *                       quién está logueado en la sesión
     * @return nombre de la vista de listado de usuarios
     */
    // Mostrar la lista de todos los usuarios
    @GetMapping
    public String listarUsuarios(Model model, Authentication authentication) {
        List<Usuario> usuarios = usuarioService.listarTodos();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usernameActual", authentication.getName()); 
        return "usuarios/lista"; 
    }

    /**
     * Muestra el formulario para crear un nuevo usuario.
     * Le paso un Usuario vacío y el modo "crear" para que el HTML sepa
     * que el formulario debe enviar a /usuarios/guardar.
     *
     * @param model modelo para la vista
     * @return nombre de la vista del formulario
     */
    // 1.  Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("modo", "crear"); // Para que el HTML sepa que es nuevo
        return "usuarios/formulario"; 
    }

    /**
     * Procesa la creación de un nuevo usuario.
     * Si el servicio lanza un error (correo o cédula duplicados), lo muestro
     * en rojo en el formulario para que el admin corrija.
     *
     * @param usuario datos del formulario
     * @param model modelo para la vista
     * @return redirección al listado si guarda bien, o el formulario con error
     */
    // 2.  Procesar la creación
    @PostMapping("/guardar")
    public String procesarCrear(@ModelAttribute("usuario") Usuario usuario, Model model) {
        try {
            usuarioService.crear(usuario);
            return "redirect:/usuarios";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("modo", "crear");
            return "usuarios/formulario";
        }
    }

    /**
     * Desactiva un usuario (borrado lógico).
     *
     * @param id ID del usuario a desactivar
     * @return redirección al listado de usuarios
     */
    // Desactivar un usuario (Borrado lógico)
    @PostMapping("/desactivar/{id}")
    public String desactivarUsuario(@PathVariable("id") Long id) {
        usuarioService.desactivar(id);
        return "redirect:/usuarios"; 
    }

    /**
     * Muestra el formulario de edición con los datos del usuario precargados.
     * Limpio la contraseña por seguridad para que el hash no se muestre en el HTML.
     * Le paso el modo "editar" para que el formulario sepa a dónde enviar.
     *
     * @param id ID del usuario a editar
     * @param model modelo para la vista
     * @return nombre de la vista del formulario
     */
    // 3.  Muestra el formulario de edición
    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id);
        usuario.setPassword(""); // Limpiamos la contraseña por seguridad
        model.addAttribute("usuario", usuario);
        model.addAttribute("modo", "editar"); // Para que el HTML sepa que es editar
        return "usuarios/formulario"; 
    }

    /**
     * Procesa la edición de un usuario.
     * Fuerzo el ID con el del path para que Spring actualice el registro correcto
     * y no cree uno nuevo. Si el servicio detecta un duplicado, lo muestro en rojo.
     *
     * @param id ID del usuario a editar
     * @param usuario datos del formulario
     * @param model modelo para la vista
     * @return redirección al listado si guarda bien, o el formulario con error
     */
    // 4. ARREGLADO: Procesa la edición 
    @PostMapping("/editar/{id}") 
    public String procesarEditar(@PathVariable("id") Long id, @ModelAttribute("usuario") Usuario usuario, Model model) {
        try {
            usuario.setId(id); 
            usuarioService.actualizar(usuario);
            return "redirect:/usuarios"; 
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorEdicion", e.getMessage());
            model.addAttribute("modo", "editar");
            return "usuarios/formulario"; 
        }
    }

    
}