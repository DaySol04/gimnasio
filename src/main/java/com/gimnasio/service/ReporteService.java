/* 
 * Universidad Central 
 * Curso: Programación de Lenguajes de Cuarta Generación 
 * Proyecto: Sistema de Reserva de Clases de Gimnasio 
 * Integrantes: Dahiana Solano (305450197) 
 * Archivo: ReporteService.java 
 * Descripción: Lógica de negocio para generar y exportar los reportes de clases y morosos. 
 * Fecha: 15/12/2026 
 */

package com.gimnasio.service;

import com.gimnasio.model.*;
import com.gimnasio.repository.*;
import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Servicio encargado de construir y exportar los reportes del gimnasio.
 * Centraliza los conteos (matriculados/cancelaciones) y los días de atraso
 * para que las vistas y los controladores no tengan que procesar los datos.
 */
@Service
public class ReporteService {

    private final ClaseRepository claseRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PagoRepository pagoRepository;

    public ReporteService(ClaseRepository claseRepository,
                          ReservaRepository reservaRepository,
                          UsuarioRepository usuarioRepository,
                          PagoRepository pagoRepository) {
        this.claseRepository = claseRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.pagoRepository = pagoRepository;
    }

    /** DTO con los datos agregados de una clase para el Reporte 1. */
    public static class ReporteClaseDTO {
        private final Clase clase;
        private final long activas;
        private final long canceladas;
        private final List<Usuario> clientes;

        public ReporteClaseDTO(Clase clase, long activas, long canceladas, List<Usuario> clientes) {
            this.clase = clase;
            this.activas = activas;
            this.canceladas = canceladas;
            this.clientes = clientes;
        }

        public Clase getClase() { return clase; }
        public long getActivas() { return activas; }
        public long getCanceladas() { return canceladas; }
        public List<Usuario> getClientes() { return clientes; }
    }

    /** DTO con los datos agregados de un cliente moroso para el Reporte 2. */
    public static class ReporteMorosoDTO {
        private final Usuario cliente;
        private final LocalDate fechaVencimiento;
        private final long diasAtraso;

        public ReporteMorosoDTO(Usuario cliente, LocalDate fechaVencimiento, long diasAtraso) {
            this.cliente = cliente;
            this.fechaVencimiento = fechaVencimiento;
            this.diasAtraso = diasAtraso;
        }

        public Usuario getCliente() { return cliente; }
        public LocalDate getFechaVencimiento() { return fechaVencimiento; }
        public long getDiasAtraso() { return diasAtraso; }
    }

    /**
     * Genera el Reporte 1: por cada clase del rango, calcula cupo máximo,
     * cantidad de reservas activas, cancelaciones y la lista de matriculados.
     *
     * @param inicio fecha inicial del rango (inclusive)
     * @param fin fecha final del rango (inclusive)
     * @return lista de DTOs con la información de cada clase
     */
    public List<ReporteClaseDTO> generarReporteClases(LocalDate inicio, LocalDate fin) {
        // Convertimos el rango a LocalDateTime para cubrir todo el día final
        // (de 00:00:00 del inicio a 23:59:59 del fin).
        LocalDateTime inicioDT = inicio.atStartOfDay();
        LocalDateTime finDT = fin.atTime(23, 59, 59);

        List<Clase> clases = claseRepository.findByFechaInicioBetweenOrderByFechaInicioAsc(inicioDT, finDT);
        List<ReporteClaseDTO> resultado = new ArrayList<ReporteClaseDTO>();

        for (Clase c : clases) {
            // Los conteos se calculan sobre las reservas ACTIVAS y CANCELADAS.
            // No usamos un campo en la clase porque una cancelación debe reflejarse
            // de inmediato en el reporte sin necesidad de actualizar la clase.
            long activas = reservaRepository.countByClaseAndEstado(c, EstadoReserva.ACTIVA);
            long canceladas = reservaRepository.countByClaseAndEstado(c, EstadoReserva.CANCELADA);

            List<Reserva> reservasActivas = reservaRepository.findByClaseAndEstado(c, EstadoReserva.ACTIVA);
            List<Usuario> clientes = new ArrayList<Usuario>();

            for (Reserva r : reservasActivas) {
                clientes.add(r.getCliente());
            }

            resultado.add(new ReporteClaseDTO(c, activas, canceladas, clientes));
        }

        return resultado;
    }

    /**
     * Genera el Reporte 2: clientes morosos a la fecha actual.
     * Un cliente es moroso si no tiene pagos o si su último pago venció antes de hoy.
     *
     * @return lista de DTOs con los datos del moroso y sus días de atraso
     */
    public List<ReporteMorosoDTO> generarReporteMorosos() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<ReporteMorosoDTO> resultado = new ArrayList<ReporteMorosoDTO>();
        LocalDate hoy = LocalDate.now();

        for (Usuario u : usuarios) {
            // Solo evaluamos clientes activos; un admin o un desactivado no entra al reporte.
            if (!"CLIENTE".equals(u.getRol()) || !u.isActivo()) {
                continue;
            }

            Optional<Pago> optPago = pagoRepository.findTopByClienteOrderByFechaVencimientoDesc(u);

            if (optPago.isEmpty()) {
                // Regla de negocio: un cliente sin pagos se considera moroso.
                resultado.add(new ReporteMorosoDTO(u, null, 0));
            } else {
                Pago ultimo = optPago.get();

                if (ultimo.getFechaVencimiento().isBefore(hoy)) {
                    // ChronoUnit.DAYS.between calcula la diferencia exacta de días
                    // entre el vencimiento y hoy, sin contar horas ni minutos.
                    long dias = ChronoUnit.DAYS.between(ultimo.getFechaVencimiento(), hoy);
                    resultado.add(new ReporteMorosoDTO(u, ultimo.getFechaVencimiento(), dias));
                }
            }
        }

        return resultado;
    }

    /**
     * Exporta el Reporte 1 a Excel (.xlsx) usando Apache POI.
     *
     * @param datos lista de clases a exportar
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si ocurre un error al escribir el flujo de salida
     */
    public void exportarClasesExcel(List<ReporteClaseDTO> datos, HttpServletResponse response) throws IOException {
        // Content-Disposition attachment obliga al navegador a descargar el archivo
        // en lugar de intentar mostrarlo en pantalla.
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_clases.xlsx");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        Workbook wb = new XSSFWorkbook();
        try {
            Sheet sheet = wb.createSheet("Clases");

            String[] headers = {"Clase", "Entrenador", "Fecha/Hora", "Cupo Max", "Matriculados", "Cancelaciones", "Clientes"};
            Row head = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }

            int rowIdx = 1;

            for (ReporteClaseDTO dto : datos) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(dto.getClase().getNombre());
                row.createCell(1).setCellValue(dto.getClase().getEntrenador().getNombre());
                row.createCell(2).setCellValue(fmt.format(dto.getClase().getFechaInicio()));
                row.createCell(3).setCellValue(dto.getClase().getCupoMaximo());
                row.createCell(4).setCellValue(dto.getActivas());
                row.createCell(5).setCellValue(dto.getCanceladas());

                StringBuilder sb = new StringBuilder();

                for (Usuario u : dto.getClientes()) {
                    sb.append(u.getNombre()).append(" (").append(u.getCedula()).append("); ");
                }

                row.createCell(6).setCellValue(sb.toString());
            }

            wb.write(response.getOutputStream());
        } finally {
            wb.close();
        }
    }

    /**
     * Exporta el Reporte 1 a PDF usando OpenPDF.
     *
     * @param datos lista de clases a exportar
     * @param response respuesta HTTP donde se escribe el PDF
     * @throws IOException si ocurre un error al generar el PDF
     */
    public void exportarClasesPdf(List<ReporteClaseDTO> datos, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_clases.pdf");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        // Usamos A4 en horizontal (rotate) porque la tabla tiene 7 columnas
        // y en vertical no se leería bien.
        Document doc = new Document(PageSize.A4.rotate());

        try {
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();

            doc.add(new Paragraph("Reporte de Clases", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2, 2, 2, 1, 1, 1, 4});

            String[] headers = {"Clase", "Entrenador", "Fecha/Hora", "Cupo", "Matric.", "Cancel.", "Clientes"};

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
                table.addCell(cell);
            }

            for (ReporteClaseDTO dto : datos) {
                table.addCell(dto.getClase().getNombre());
                table.addCell(dto.getClase().getEntrenador().getNombre());
                table.addCell(fmt.format(dto.getClase().getFechaInicio()));
                table.addCell(String.valueOf(dto.getClase().getCupoMaximo()));
                table.addCell(String.valueOf(dto.getActivas()));
                table.addCell(String.valueOf(dto.getCanceladas()));

                StringBuilder sb = new StringBuilder();

                for (Usuario u : dto.getClientes()) {
                    sb.append(u.getNombre()).append(" (").append(u.getCedula()).append(")\n");
                }

                table.addCell(sb.toString());
            }

            doc.add(table);
        } catch (Exception e) {
            throw new IOException("Error generando PDF", e);
        } finally {
            doc.close();
        }
    }

    /**
     * Exporta el Reporte 2 a Excel (.xlsx).
     *
     * @param datos lista de morosos a exportar
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si ocurre un error al escribir el flujo
     */
    public void exportarMorososExcel(List<ReporteMorosoDTO> datos, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_morosos.xlsx");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Workbook wb = new XSSFWorkbook();
        try {
            Sheet sheet = wb.createSheet("Morosos");

            String[] headers = {"Cédula", "Nombre", "Contacto", "Vencimiento", "Días de atraso"};
            Row head = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }

            int rowIdx = 1;

            for (ReporteMorosoDTO dto : datos) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(dto.getCliente().getCedula());
                row.createCell(1).setCellValue(dto.getCliente().getNombre());
                row.createCell(2).setCellValue(dto.getCliente().getEmail());
                row.createCell(3).setCellValue(dto.getFechaVencimiento() == null ? "Sin pagos" : fmt.format(dto.getFechaVencimiento()));
                row.createCell(4).setCellValue(dto.getFechaVencimiento() == null ? 0 : dto.getDiasAtraso());
            }

            wb.write(response.getOutputStream());
        } finally {
            wb.close();
        }
    }

    /**
     * Exporta el Reporte 2 a PDF.
     *
     * @param datos lista de morosos a exportar
     * @param response respuesta HTTP donde se escribe el PDF
     * @throws IOException si ocurre un error al generar el PDF
     */
    public void exportarMorososPdf(List<ReporteMorosoDTO> datos, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_morosos.pdf");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Document doc = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();

            doc.add(new Paragraph("Reporte de Clientes Morosos", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            String[] headers = {"Cédula", "Nombre", "Contacto", "Vencimiento", "Días atraso"};

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
                table.addCell(cell);
            }

            for (ReporteMorosoDTO dto : datos) {
                table.addCell(dto.getCliente().getCedula());
                table.addCell(dto.getCliente().getNombre());
                table.addCell(dto.getCliente().getEmail());
                table.addCell(dto.getFechaVencimiento() == null ? "Sin pagos" : fmt.format(dto.getFechaVencimiento()));
                table.addCell(dto.getFechaVencimiento() == null ? "N/A" : String.valueOf(dto.getDiasAtraso()));
            }

            doc.add(table);
        } catch (Exception e) {
            throw new IOException("Error generando PDF", e);
        } finally {
            doc.close();
        }
    }
}