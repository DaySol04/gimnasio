/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ReservaController.java 
 * Descripción: Rutas de matrícula, cancelación y monitoreo de reservas. 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.model.*;
import com.gimnasio.service.ClaseService;
import com.gimnasio.service.ReservaService;
import com.gimnasio.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador de las reservas (matrículas).
 * El CLIENTE se matricula y cancela sus propias reservas; el ADMIN monitorea
 * todas las reservas y puede cancelar cualquiera. Las reglas R1 a R9 las
 * valida ReservaService, no este controlador.
 */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final ClaseService claseService;
    private final UsuarioService usuarioService;

    public ReservaController(ReservaService reservaService, ClaseService claseService, UsuarioService usuarioService) {
        this.reservaService = reservaService;
        this.claseService = claseService;
        this.usuarioService = usuarioService;
    }

    // --- ENDPOINTS PARA EL CLIENTE ---

    /**
     * Matricula al cliente logueado en una clase.
     * El servicio evalúa las reglas R1 a R5 (morosidad, cupo, clase finalizada,
     * duplicados y traslapes). Si algo falla, capturo el error y lo muestro
     * como mensaje flash rojo en la lista de clases.
     *
     * @param claseId ID de la clase a la que se quiere matricular
     * @param authentication usuario autenticado de la sesión actual
     * @param flash atributos flash para el mensaje de éxito o error
     * @return redirección a la lista de clases
     */
    // 1. Matricularse en una clase
    //Recibe el ID de la clase, busca al cliente logueado y llama al servicio
    @PostMapping("/matricular/{claseId}")
    public String matricular(@PathVariable Long claseId, Authentication authentication, RedirectAttributes flash) {
        try {
            Usuario cliente = usuarioService.buscarPorUsername(authentication.getName());
            Clase clase = claseService.buscarPorId(claseId); // Metodo en ClaseService
            // Aqui el servicio evalúa de la R1 a la R5
            reservaService.matricular(clase, cliente);
            flash.addFlashAttribute("mensaje", "¡Se ha matriculado exitosamente en la clase!");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clases"; // Se devuelve a la lista de clases
    }

    /**
     * Muestra las reservas del cliente logueado.
     *
     * @param authentication usuario autenticado de la sesión actual
     * @param model modelo para la vista
     * @return nombre de la vista de "Mis Reservas"
     */
    // 2. Ver mis reservas
    @GetMapping("/mis-reservas")
    public String misReservas(Authentication authentication, Model model) {
        Usuario cliente = usuarioService.buscarPorUsername(authentication.getName());
        model.addAttribute("reservas", reservaService.historialCliente(cliente));
        return "reservas/mis-reservas";
    }

    /**
     * Cancela una reserva del cliente logueado.
     * El servicio verifica que la reserva sea suya y que no hayan pasado
     * más de 15 minutos desde el inicio de la clase.
     *
     * @param id ID de la reserva a cancelar
     * @param authentication usuario autenticado de la sesión actual
     * @param flash atributos flash para el mensaje de éxito o error
     * @return redirección a "Mis Reservas"
     */
    // 3. Cancelar reserva del cliente
    @PostMapping("/cancelar/{id}")
    public String cancelarPorCliente(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {
        try {
            Usuario cliente = usuarioService.buscarPorUsername(authentication.getName());
            //El servicio valida que sea su reserva y que esté dentro de los 15 min
            reservaService.cancelarPorCliente(id, cliente);
            flash.addFlashAttribute("mensaje", "Reserva cancelada exitosamente.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas/mis-reservas";
    }

    // --- ENDPOINTS PARA EL ADMINISTRADOR ---

    /**
     * Panel del ADMIN con todas las reservas.
     * Acepto filtros opcionales por clase o por estado para que el admin
     * pueda monitorear solo un subconjunto.
     *
     * @param claseId filtro opcional por clase
     * @param estado filtro opcional por estado (ACTIVA o CANCELADA)
     * @param model modelo para la vista
     * @return nombre de la vista del panel de reservas
     */
    // 4. Panel de Administración de Reservas
    // Recibe filtros opcionales por clases o por estado
    @GetMapping("/admin")
    public String panelAdmin(@RequestParam(required = false) Long claseId, 
                             @RequestParam(required = false) EstadoReserva estado, 
                             Model model) {
        
        List<Reserva> reservas;
        if (claseId != null) {
            reservas = reservaService.listarPorClase(claseService.buscarPorId(claseId));
        } else if (estado != null) {
            reservas = reservaService.listarPorEstado(estado);
        } else {
            reservas = reservaService.listarTodas();
        }

        model.addAttribute("reservas", reservas);
        model.addAttribute("clases", claseService.listarTodas()); 
        model.addAttribute("estados", EstadoReserva.values()); 
        model.addAttribute("claseSeleccionada", claseId);
        model.addAttribute("estadoSeleccionado", estado);
        
        return "reservas/admin";
    }

    /**
     * Cancela una reserva desde el panel del ADMIN.
     * El admin puede cancelar sin límite de tiempo (a diferencia del cliente).
     *
     * @param id ID de la reserva a cancelar
     * @param flash atributos flash para el mensaje de éxito o error
     * @return redirección al panel de reservas
     */
    // 5. Cancelar reserva (Admin) sin limite de tiempo
    @PostMapping("/admin/cancelar/{id}")
    public String cancelarPorAdmin(@PathVariable Long id, RedirectAttributes flash) {
        try {
            reservaService.cancelarPorAdmin(id);
            flash.addFlashAttribute("mensaje", "Reserva cancelada por el administrador.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas/admin";
    }
}