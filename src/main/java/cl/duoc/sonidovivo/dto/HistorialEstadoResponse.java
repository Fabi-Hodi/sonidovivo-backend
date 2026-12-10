package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.HistorialEstado;

import java.time.LocalDateTime;

public record HistorialEstadoResponse(String estado, LocalDateTime fecha, String cambiadoPor) {
    public static HistorialEstadoResponse desde(HistorialEstado h) {
        return new HistorialEstadoResponse(h.getEstado().name(), h.getFecha(), h.getCambiadoPor());
    }
}