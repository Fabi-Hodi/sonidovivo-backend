package cl.duoc.sonidovivo.model;

import jakarta.persistence.*;

/** tabla "marca": Yamaha, Fender, Squier... Una marca tiene muchos productos. */
@Entity
@Table(name = "marca", uniqueConstraints = @UniqueConstraint(name = "uk_marca_nombre", columnNames = "nombre"))
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    protected Marca() { }

    public Marca(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
