package cl.duoc.sonidovivo.config;

import cl.duoc.sonidovivo.model.*;
import cl.duoc.sonidovivo.repository.CategoriaRepository;
import cl.duoc.sonidovivo.repository.MarcaRepository;
import cl.duoc.sonidovivo.repository.TipoEntregaRepository;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import cl.duoc.sonidovivo.repository.RolRepository;
import cl.duoc.sonidovivo.repository.UsuarioRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Carga datos iniciales SOLO si faltan (no duplica nada al reiniciar):
 *  1. Los tres roles del caso.
 *  2. Los tipos de entrega (RETIRO, DOMICILIO), las categorías, las marcas y los 51 productos que el frontend tenía en src/data/productos.json.
 *  3. Cuentas de demostración (admin, vendedor, cliente) si se definió DEMO_PASSWORD.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final MarcaRepository marcaRepository;
    private final TipoEntregaRepository tipoEntregaRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final String demoPassword;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                           MarcaRepository marcaRepository, TipoEntregaRepository tipoEntregaRepository,
                           PasswordEncoder passwordEncoder, ObjectMapper objectMapper,
                           @Value("${app.seed.demo-password:}") String demoPassword) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.marcaRepository = marcaRepository;
        this.tipoEntregaRepository = tipoEntregaRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        crearRolSiFalta(NombreRol.ADMINISTRADOR, "Gestiona usuarios, roles, catálogo y pedidos");
        crearRolSiFalta(NombreRol.VENDEDOR, "Actualiza stock y estados de pedidos");
        crearRolSiFalta(NombreRol.CLIENTE, "Compra productos y ve solo sus pedidos");

        crearTipoEntregaSiFalta(TipoEntrega.RETIRO, "Retiro en tienda");
        crearTipoEntregaSiFalta(TipoEntrega.DOMICILIO, "Despacho a domicilio");

        if (productoRepository.count() == 0) {
            cargarCatalogo();
        }

        if (demoPassword == null || demoPassword.isBlank()) {
            log.warn("DEMO_PASSWORD no está definido: no se crean cuentas de demostración.");
        } else {
            crearUsuarioSiFalta("Fabian", "fabian@sonidovivo.cl", NombreRol.ADMINISTRADOR, "/img/usuarios/Fabian.png");
            crearUsuarioSiFalta("Jonathan", "jonathan@sonidovivo.cl", NombreRol.ADMINISTRADOR, "/img/usuarios/Jona.png");
            crearUsuarioSiFalta("Vendedor Demo", "vendedor@sonidovivo.cl", NombreRol.VENDEDOR, null);
            crearUsuarioSiFalta("Cliente Demo", "cliente@sonidovivo.cl", NombreRol.CLIENTE, null);
        }
    }

    private void crearRolSiFalta(NombreRol nombre, String descripcion) {
        if (rolRepository.findByNombre(nombre).isEmpty()) {
            rolRepository.save(new Rol(nombre, descripcion));
        }
    }

    private void crearTipoEntregaSiFalta(String codigo, String descripcion) {
        if (tipoEntregaRepository.findByCodigo(codigo).isEmpty()) {
            tipoEntregaRepository.save(new TipoEntrega(codigo, descripcion));
        }
    }

    private void cargarCatalogo() throws Exception {
        try (InputStream in = new ClassPathResource("data/productos.json").getInputStream()) {
            List<Map<String, Object>> productos = objectMapper.readValue(in, new TypeReference<List<Map<String, Object>>>() { });
            for (Map<String, Object> p : productos) {
                String nombreCategoria = (String) p.get("categoria");
                Categoria categoria = categoriaRepository.findByNombreIgnoreCase(nombreCategoria)
                        .orElseGet(() -> categoriaRepository.save(new Categoria(nombreCategoria)));

                String nombreMarca = (String) p.get("marca");
                Marca marca = marcaRepository.findByNombreIgnoreCase(nombreMarca)
                        .orElseGet(() -> marcaRepository.save(new Marca(nombreMarca)));

                Producto producto = new Producto();
                producto.setCodigo((String) p.get("codigo"));
                producto.setNombre((String) p.get("nombre"));
                producto.setMarca(marca);
                producto.setModelo((String) p.get("modelo"));
                producto.setDescripcion((String) p.get("descripcion"));
                producto.setPrecio(((Number) p.get("precio")).intValue());
                producto.setStock(((Number) p.get("stock")).intValue());
                producto.setImagen((String) p.get("imagen"));
                producto.setCategoria(categoria);
                productoRepository.save(producto);
            }
            log.info("Catálogo inicial cargado: {} productos en {} categorías.",
                    productos.size(), categoriaRepository.count());
        }
    }

    private void crearUsuarioSiFalta(String nombre, String correo, NombreRol nombreRol, String foto) {
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        Rol rol = rolRepository.findByNombre(nombreRol).orElseThrow();
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setPasswordHash(passwordEncoder.encode(demoPassword));
        u.setRol(rol);
        u.setFoto(foto);
        usuarioRepository.save(u);
        log.info("Usuario de demostración creado: {} ({})", correo, nombreRol);
    }
}
