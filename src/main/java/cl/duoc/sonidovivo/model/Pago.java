package cl.duoc.sonidovivo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * tabla "pago": un pago por pedido (1:1).
 * NO se guarda el numero completo de la tarjeta, la fecha de vencimiento ni el CVV:
 * la norma PCI DSS prohíbe almacenar el CVV y exige proteger el numero. Solo se guardan los 4 ultimos digitos
 * para mostrarlos en el comprobante (ej. "**** 1234").
 */
@Entity
@Table(name = "pago", uniqueConstraints = @UniqueConstraint(name = "uk_pago_pedido", columnNames = "pedido_id"))
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, foreignKey = @ForeignKey(name = "fk_pago_pedido"))
    private Pedido pedido;

    @Column(nullable = false, length = 20)
    private String metodo = "TARJETA";

    @Column(name = "ultimos_digitos", nullable = false, length = 4)
    private String ultimosDigitos;

    @Column(nullable = false)
    private Integer monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estado = EstadoPago.APROBADO;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected Pago() { }

    public Pago(String ultimosDigitos, int monto) {
        this.ultimosDigitos = ultimosDigitos;
        this.monto = monto;
    }

    @PrePersist
    void alCrear() {
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    void setPedido(Pedido pedido) { this.pedido = pedido; }
    public String getMetodo() { return metodo; }
    public String getUltimosDigitos() { return ultimosDigitos; }
    public Integer getMonto() { return monto; }
    public EstadoPago getEstado() { return estado; }
    public void setEstado(EstadoPago estado) { this.estado = estado; }
    public LocalDateTime getFecha() { return fecha; }
}
