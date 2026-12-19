/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ReporteController.java 
 * Descripción: Rutas web para mostrar y exportar los reportes (solo ADMIN). 
 * Fecha: 15/12/2026 
 */

package com.gimnasio.controller;

import com.gimnasio.service.ReporteService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Controlador de los reportes del gimnasio.
 * Todas las rutas de esta clase están protegidas para ADMIN en SecurityConfig.
 */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    /** Muestra el menú de reportes. */
    @GetMapping
    public String index() {
        return "reportes/index";
    }

    /**
     * Muestra en pantalla el Reporte 1 (clases por rango de fechas).
     * Valida que la fecha inicial no sea posterior a la final.
     *
     * @param inicio fecha inicial en formato yyyy-MM-dd (opcional)
     * @param fin fecha final en formato yyyy-MM-dd (opcional)
     * @param model modelo para la vista
     * @return nombre de la vista
     */
    @GetMapping("/clases")
    public String reporteClases(@RequestParam(required = false) String inicio,
                                @RequestParam(required = false) String fin,
                                Model model) {
        if (inicio != null && fin != null && !inicio.isBlank() && !fin.isBlank()) {
            try {
                LocalDate dInicio = LocalDate.parse(inicio);
                LocalDate dFin = LocalDate.parse(fin);

                if (dInicio.isAfter(dFin)) {
                    model.addAttribute("error", "La fecha inicial no puede ser posterior a la final.");
                } else {
                    model.addAttribute("reporte", reporteService.generarReporteClases(dInicio, dFin));
                    model.addAttribute("inicio", inicio);
                    model.addAttribute("fin", fin);
                }
            } catch (Exception e) {
                model.addAttribute("error", "Formato de fecha inválido.");
            }
        }

        return "reportes/clases";
    }

    /**
     * Descarga el Reporte 1 en formato Excel.
     *
     * @param inicio fecha inicial del rango
     * @param fin fecha final del rango
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si ocurre un error al escribir el archivo
     */
    @GetMapping("/clases/excel")
    public void reporteClasesExcel(@RequestParam String inicio,
                                   @RequestParam String fin,
                                   HttpServletResponse response) throws IOException {
        LocalDate dInicio = LocalDate.parse(inicio);
        LocalDate dFin = LocalDate.parse(fin);

        reporteService.exportarClasesExcel(
                reporteService.generarReporteClases(dInicio, dFin),
                response
        );
    }

    /**
     * Descarga el Reporte 1 en formato PDF.
     *
     * @param inicio fecha inicial del rango
     * @param fin fecha final del rango
     * @param response respuesta HTTP donde se escribe el PDF
     * @throws IOException si ocurre un error al escribir el archivo
     */
    @GetMapping("/clases/pdf")
    public void reporteClasesPdf(@RequestParam String inicio,
                                 @RequestParam String fin,
                                 HttpServletResponse response) throws IOException {
        LocalDate dInicio = LocalDate.parse(inicio);
        LocalDate dFin = LocalDate.parse(fin);

        reporteService.exportarClasesPdf(
                reporteService.generarReporteClases(dInicio, dFin),
                response
        );
    }

    /**
     * Muestra en pantalla el Reporte 2 (clientes morosos a la fecha actual).
     *
     * @param model modelo para la vista
     * @return nombre de la vista
     */
    @GetMapping("/morosos")
    public String reporteMorosos(Model model) {
        model.addAttribute("morosos", reporteService.generarReporteMorosos());
        return "reportes/morosos";
    }

    /**
     * Descarga el Reporte 2 en formato Excel.
     *
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si ocurre un error al escribir el archivo
     */
    @GetMapping("/morosos/excel")
    public void reporteMorososExcel(HttpServletResponse response) throws IOException {
        reporteService.exportarMorososExcel(
                reporteService.generarReporteMorosos(),
                response
        );
    }

    /**
     * Descarga el Reporte 2 en formato PDF.
     *
     * @param response respuesta HTTP donde se escribe el PDF
     * @throws IOException si ocurre un error al escribir el archivo
     */
    @GetMapping("/morosos/pdf")
    public void reporteMorososPdf(HttpServletResponse response) throws IOException {
        reporteService.exportarMorososPdf(
                reporteService.generarReporteMorosos(),
                response
        );
    }
}