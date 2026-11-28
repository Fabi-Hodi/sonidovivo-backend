package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.Categoria;

public record CategoriaResponse(Long id, String nombre) {
    public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre());
    }
}
