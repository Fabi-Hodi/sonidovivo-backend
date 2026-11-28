package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.Producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        Long marcaId,
        String marca,
        String modelo,
        String descripcion,
        Integer precio,
        Integer stock,
        String imagen,
        Long categoriaId,
        String categoria
) {
    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCodigo(), p.getNombre(), p.getMarca().getId(), p.getMarca().getNombre(), p.getModelo(),
                p.getDescripcion(), p.getPrecio(), p.getStock(), p.getImagen(),
                p.getCategoria().getId(), p.getCategoria().getNombre()
        );
    }
}
