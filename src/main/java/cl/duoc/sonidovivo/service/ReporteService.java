package cl.duoc.sonidovivo.service;

import cl.duoc.sonidovivo.dto.ProductoResponse;
import cl.duoc.sonidovivo.dto.ReporteVentasResponse;
import cl.duoc.sonidovivo.exception.SolicitudInvalidaException;
import cl.duoc.sonidovivo.model.EstadoPedido;
import cl.duoc.sonidovivo.model.Pedido;
import cl.duoc.sonidovivo.repository.PedidoRepository;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReporteService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public ReporteService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> stockCritico(int umbral) {
        return productoRepository.findByActivoTrueAndStockLessThanEqualOrderByStockAsc(umbral)
                .stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ReporteVentasResponse ventas(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new SolicitudInvalidaException("La fecha 'hasta' no puede ser anterior a 'desde'");
        }
        List<Pedido> pedidos = pedidoRepository.findByFechaBetweenOrderByFechaAsc(
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoPedido e : EstadoPedido.values()) {
            porEstado.put(e.name(), 0L);
        }
        Map<LocalDate, long[]> porDia = new TreeMap<>();
        long monto = 0;
        for (Pedido p : pedidos) {
            porEstado.merge(p.getEstado().name(), 1L, Long::sum);
            if (p.getEstado() == EstadoPedido.CANCELADO) {
                continue;
            }
            monto += p.getTotal();
            long[] acc = porDia.computeIfAbsent(p.getFecha().toLocalDate(), k -> new long[2]);
            acc[0]++;
            acc[1] += p.getTotal();
        }
        List<ReporteVentasResponse.VentaDia> dias = porDia.entrySet().stream()
                .map(e -> new ReporteVentasResponse.VentaDia(e.getKey(), (int) e.getValue()[0], e.getValue()[1]))
                .toList();
        return new ReporteVentasResponse(desde, hasta, pedidos.size(), monto, porEstado, dias);
    }
}