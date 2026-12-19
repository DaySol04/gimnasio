/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: PagoController.java 
 * Descripción: Rutas de gestión de pagos y estado de cuenta (ADMIN y CLIENTE). 
 * Fecha: 17/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import com.gimnasio.service.PagoService;
import com.gimnasio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de pagos y morosidad.
 * El ADMIN registra los pagos y consulta los morosos; el CLIENTE ve su propio
 * estado de cuenta. El cálculo de morosidad lo hace PagoService, no este controlador.
 */
@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagoService;
    private final UsuarioService usuarioService;

    public PagoController(PagoService pagoService, UsuarioService usuarioService) {
        this.pagoService = pagoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Panel del ADMIN con todos los pagos y la lista de clientes morosos.
     *
     * @param model modelo para la vista
     * @return nombre de la vista de listado de pagos
     */
    // 1. Panel de Admin
    // Muestra todos los pagos y calcula quienes estan morosos 
    @GetMapping
    public String listarPagos(Model model) {
        model.addAttribute("pagos", pagoService.listarTodos());
        
        // Filtra a los clientes morosos para mostrarlos en alerta
        List<Usuario> morosos = usuarioService.listarTodos().stream()
                .filter(u -> u.getRol().equals("CLIENTE") && pagoService.estaMoroso(u))
                .toList();
        model.addAttribute("morosos", morosos);
        return "pagos/lista";
    }

    /**
     * Muestra el formulario para registrar un nuevo pago.
     * Precargo la fecha de hoy y solo dejo elegir clientes (no admins)
     * porque solo los clientes tienen membresía.
     *
     * @param model modelo para la vista
     * @return nombre de la vista del formulario
     */
    // 2. Formulario Nuevo Pago
    @GetMapping("/nuevo")
    public String nuevoPago(Model model) {
        Pago pago = new Pago();
        pago.setFechaPago(LocalDate.now()); //Fecha de hoy
        model.addAttribute("pago", pago);
        
        //Muestra solo clientes
        List<Usuario> clientes = usuarioService.listarTodos().stream()
                .filter(u -> u.getRol().equals("CLIENTE")).toList();
        model.addAttribute("clientes", clientes);
        return "pagos/formulario";
    }

    /**
     * Procesa el registro de un pago.
     * El servicio valida monto, fechas y que el cliente esté activo.
     * Si hay error, lo muestro en rojo y recargo los clientes para el select.
     *
     * @param pago datos del formulario
     * @param errores resultado de la validación de formato
     * @param model modelo para la vista
     * @param flash atributos flash para mensajes
     * @return redirección al listado si guarda bien, o el formulario con error
     */
    // 3. Procesa el Pago
    @PostMapping("/guardar")
    public String guardarPago(@Valid @ModelAttribute("pago") Pago pago, BindingResult errores, Model model, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            List<Usuario> clientes = usuarioService.listarTodos().stream()
                    .filter(u -> u.getRol().equals("CLIENTE")).toList();
            model.addAttribute("clientes", clientes);
            return "pagos/formulario";
        }
        try { // el servicio valida el monto y fechas 
            pagoService.registrarPago(pago);
            flash.addFlashAttribute("mensaje", "Pago registrado exitosamente");
            return "redirect:/pagos";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            List<Usuario> clientes = usuarioService.listarTodos().stream()
                    .filter(u -> u.getRol().equals("CLIENTE")).toList();
            model.addAttribute("clientes", clientes);
            return "pagos/formulario";
        }
    }

    /**
     * Muestra el estado de cuenta del cliente logueado.
     * Le paso su historial de pagos y el cálculo de si está moroso o al día.
     *
     * @param authentication usuario autenticado de la sesión actual
     * @param model modelo para la vista
     * @return nombre de la vista del estado de cuenta
     */
    // 4. Panel del Cliente (Mi Estado de Cuenta)
    @GetMapping("/mis-pagos")
    public String misPagos(Authentication authentication, Model model) {
        String username = authentication.getName();
        Usuario cliente = usuarioService.buscarPorUsername(username);
        
        model.addAttribute("pagos", pagoService.historialPagos(cliente));
        model.addAttribute("estaMoroso", pagoService.estaMoroso(cliente)); // Calcula si esta al dia o moroso
        model.addAttribute("cliente", cliente);
        return "pagos/mis-pagos";
    }
}