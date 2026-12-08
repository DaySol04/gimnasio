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

@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagoService;
    private final UsuarioService usuarioService;

    public PagoController(PagoService pagoService, UsuarioService usuarioService) {
        this.pagoService = pagoService;
        this.usuarioService = usuarioService;
    }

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