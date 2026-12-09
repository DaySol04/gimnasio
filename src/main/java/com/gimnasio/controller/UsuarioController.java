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

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Mostrar la lista de todos los usuarios
    @GetMapping
    public String listarUsuarios(Model model, Authentication authentication) {
        List<Usuario> usuarios = usuarioService.listarTodos();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usernameActual", authentication.getName()); 
        return "usuarios/lista"; 
    }

    // 1.  Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("modo", "crear"); // Para que el HTML sepa que es nuevo
        return "usuarios/formulario"; 
    }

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

    // Desactivar un usuario (Borrado lógico)
    @PostMapping("/desactivar/{id}")
    public String desactivarUsuario(@PathVariable("id") Long id) {
        usuarioService.desactivar(id);
        return "redirect:/usuarios"; 
    }

    // 3.  Muestra el formulario de edición
    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id);
        usuario.setPassword(""); // Limpiamos la contraseña por seguridad
        model.addAttribute("usuario", usuario);
        model.addAttribute("modo", "editar"); // Para que el HTML sepa que es editar
        return "usuarios/formulario"; 
    }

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
