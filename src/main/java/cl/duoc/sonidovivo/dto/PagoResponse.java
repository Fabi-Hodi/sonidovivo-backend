package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.Pago;

import java.time.LocalDateTime;

/** datos del pago para el comprobante. La tarjeta se muestra enmascarada. */
public record PagoResponse(Long id, String metodo, String tarjeta, Integer monto, String estado, LocalDateTime fecha) {
    public static PagoResponse desde(Pago p) {
        if (p == null) {
            return null;
        }
        return new PagoResponse(p.getId(), p.getMetodo(), "**** " + p.getUltimosDigitos(),
                p.getMonto(), p.getEstado().name(), p.getFecha());
    }
}
