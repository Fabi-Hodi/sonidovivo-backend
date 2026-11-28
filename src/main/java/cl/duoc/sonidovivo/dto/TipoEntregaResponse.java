package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.TipoEntrega;

public record TipoEntregaResponse(Long id, String codigo, String descripcion) {
    public static TipoEntregaResponse desde(TipoEntrega t) {
        return new TipoEntregaResponse(t.getId(), t.getCodigo(), t.getDescripcion());
    }
}
