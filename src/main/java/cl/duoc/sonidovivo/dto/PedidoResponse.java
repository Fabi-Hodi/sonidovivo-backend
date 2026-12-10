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
        String etapa,
        String tipoEntrega,
        String direccionDespacho,
        String codigoSeguimiento,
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
                etapa(p),
                p.getTipoEntrega().getCodigo(),
                p.getDireccionDespacho(),
                p.getCodigoSeguimiento(),
                p.getTotal(),
                p.getDetalles().stream().map(DetallePedidoResponse::desde).toList(),
                PagoResponse.desde(p.getPago())
        );
    }

    private static String etapa(Pedido p) {
        boolean retiro = "RETIRO".equals(p.getTipoEntrega().getCodigo());
        return switch (p.getEstado()) {
            case PENDIENTE -> "Pedido recibido";
            case PAGADO -> "En preparación";
            case ENVIADO -> retiro ? "Listo para retiro" : "Despachado";
            case ENTREGADO -> "Entregado";
            case CANCELADO -> "Cancelado";
        };
    }
}