package cl.duoc.sonidovivo.controller;

import cl.duoc.sonidovivo.dto.ProductoResponse;
import cl.duoc.sonidovivo.dto.ReporteVentasResponse;
import cl.duoc.sonidovivo.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "5. Reportes", description = "Stock critico y ventas por periodo")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/stock-critico")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @Operation(summary = "Productos con stock crítico",
            description = "Administrador o Vendedor. Productos activos con stock menor o igual al umbral (por defecto 5).")
    public List<ProductoResponse> stockCritico(@RequestParam(defaultValue = "5") int umbral) {
        return reporteService.stockCritico(Math.max(0, umbral));
    }

    @GetMapping("/ventas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Ventas por período",
            description = "Solo Administrador. Fechas en formato AAAA-MM-DD. Sin fechas: desde el día 1 del mes hasta hoy.")
    public ReporteVentasResponse ventas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.withDayOfMonth(1);
        return reporteService.ventas(inicio, fin);
    }
}