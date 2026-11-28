package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.DetallePedido;

public record DetallePedidoResponse(
        Long productoId,
        String codigo,
        String nombre,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal
) {
    public static DetallePedidoResponse desde(DetallePedido d) {
        return new DetallePedidoResponse(
                d.getProducto().getId(), d.getProducto().getCodigo(), d.getProducto().getNombre(),
                d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()
        );
    }
}
