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

    // 2. Ver mis reservas
    @GetMapping("/mis-reservas")
    public String misReservas(Authentication authentication, Model model) {
        Usuario cliente = usuarioService.buscarPorUsername(authentication.getName());
        model.addAttribute("reservas", reservaService.historialCliente(cliente));
        return "reservas/mis-reservas";
    }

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