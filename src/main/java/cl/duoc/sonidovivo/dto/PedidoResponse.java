package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        LocalDateTime fecha,
        String estado,
        String tipoEntrega,
        String direccionDespacho,
        Integer total,
        List<DetallePedidoResponse> detalles,
        PagoResponse pago
) {
    public static PedidoResponse desde(Pedido p) {
        return new PedidoResponse(
                p.getId(),
                p.getUsuario().getId(),
                p.getUsuario().getNombre(),
                p.getFecha(),
                p.getEstado().name(),
                p.getTipoEntrega().getCodigo(),
                p.getDireccionDespacho(),
                p.getTotal(),
                p.getDetalles().stream().map(DetallePedidoResponse::desde).toList(),
                PagoResponse.desde(p.getPago())
        );
    }
}
