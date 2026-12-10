package cl.duoc.sonidovivo.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_estado")
public class HistorialEstado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, foreignKey = @ForeignKey(name = "fk_historial_pedido"))
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "cambiado_por", length = 100)
    private String cambiadoPor;

    protected HistorialEstado() { }

    public HistorialEstado(Pedido pedido, EstadoPedido estado, String cambiadoPor) {
        this.pedido = pedido;
        this.estado = estado;
        this.cambiadoPor = cambiadoPor;
        this.fecha = LocalDateTime.now();
    }

    public EstadoPedido getEstado() { return estado; }
    public LocalDateTime getFecha() { return fecha; }
    public String getCambiadoPor() { return cambiadoPor; }
}