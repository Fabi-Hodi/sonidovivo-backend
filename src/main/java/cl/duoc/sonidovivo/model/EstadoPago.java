package cl.duoc.sonidovivo.model;

/** el pago es simulado: se aprueba al crear el pedido y se anula si el pedido se cancela. */
public enum EstadoPago {
    APROBADO,
    ANULADO
}
