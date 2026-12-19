/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ClaseController.java 
 * Descripción: Rutas de gestión de clases (listado y creación por parte del ADMIN). 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.model.Clase;
import com.gimnasio.model.Usuario;
import com.gimnasio.service.ClaseService;
import com.gimnasio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador de las clases del gimnasio.
 * Lista las clases en la oferta y permite al ADMIN crearlas.
 * La validación de horarios y traslapes vive en ClaseService, no aquí.
 */
@Controller
@RequestMapping("/clases")
public class ClaseController {

    //Servicios, uno para las clases y otro para buscar a ls entrenadores
    private final ClaseService claseService;
    private final UsuarioService usuarioService;

    public ClaseController(ClaseService claseService, UsuarioService usuarioService) {
        this.claseService = claseService;
        this.usuarioService = usuarioService;
    }

    /**
     * Muestra la lista de todas las clases programadas.
     *
     * @param model modelo para la vista
     * @return nombre de la vista de listado
     */
    //Muestra la lista de todas las calses programadas
    @GetMapping
    public String listar(Model model) {
        //Se obtienen las clases ordenadas por fecha de inicio
        model.addAttribute("clases", claseService.listarTodas());
        return "clases/lista";
    }

    /**
     * Muestra el formulario para crear una nueva clase.
     * Filtro la lista de usuarios para que en el select solo aparezcan los ADMIN,
     * porque solo un entrenador puede dictar una clase.
     *
     * @param model modelo para la vista
     * @return nombre de la vista del formulario
     */
    //Muestra el formulario para crear una nueva clase
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("clase", new Clase());
        // Se obtienen solo los usuarios que son ADMIN para que aparezcan en el select de entrenadores
        List<Usuario> entrenadores = usuarioService.listarTodos().stream()
                .filter(u -> u.getRol().equals("ADMIN"))
                .toList();
        model.addAttribute("entrenadores", entrenadores);
        return "clases/formulario";
    }

    /**
     * Procesa el formulario de creación de una clase.
     * Si el servicio lanza un error (por ejemplo, choque de horario del entrenador),
     * lo muestro en rojo en el formulario y recargo la lista de entrenadores
     * para que el select no quede vacío.
     *
     * @param clase datos del formulario
     * @param errores resultado de la validación de formato
     * @param model modelo para la vista
     * @param flash atributos flash para mensajes
     * @return redirección al listado si guarda bien, o el formulario con error
     */
    //Procesa el formulario cuando el usuario guarda la clase
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("clase") Clase clase, BindingResult errores, Model model, RedirectAttributes flash) {
        
        //Valida si hay errores
        if (errores.hasErrors()) {
            
            List<Usuario> entrenadores = usuarioService.listarTodos().stream()
                    .filter(u -> u.getRol().equals("ADMIN"))
                    .toList();
            model.addAttribute("entrenadores", entrenadores);
            return "clases/formulario";
        }
        try {
            //Se calcula la hora de fin para ver si hay choque de horario
            claseService.guardar(clase);
            flash.addFlashAttribute("mensaje", "Clase registrada exitosamente");
            return "redirect:/clases";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            List<Usuario> entrenadores = usuarioService.listarTodos().stream()
                    .filter(u -> u.getRol().equals("ADMIN"))
                    .toList();
            model.addAttribute("entrenadores", entrenadores);
            return "clases/formulario";
        }
    }
}