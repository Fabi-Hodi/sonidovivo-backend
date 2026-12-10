package cl.duoc.sonidovivo.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReporteVentasResponse(
        LocalDate desde,
        LocalDate hasta,
        int totalPedidos,
        long montoVendido,
        Map<String, Long> pedidosPorEstado,
        List<VentaDia> ventasPorDia
) {
    public record VentaDia(LocalDate fecha, int pedidos, long monto) { }
}