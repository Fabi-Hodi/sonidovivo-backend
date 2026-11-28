package cl.duoc.sonidovivo.model;

import jakarta.persistence.*;

/**
 * tabla "tipo_entrega": opciones de la pantalla de pago (RETIRO = retiro en tienda, DOMICILIO = despacho).
 * al ser tabla, se puede agregar otra opcion sin cambiar la estructura.
 */
@Entity
@Table(name = "tipo_entrega", uniqueConstraints = @UniqueConstraint(name = "uk_tipo_entrega_codigo", columnNames = "codigo"))
public class TipoEntrega {

    public static final String RETIRO = "RETIRO";
    public static final String DOMICILIO = "DOMICILIO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String descripcion;

    protected TipoEntrega() { }

    public TipoEntrega(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public boolean esDomicilio() {
        return DOMICILIO.equals(codigo);
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
}
