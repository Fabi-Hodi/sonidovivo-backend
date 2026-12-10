package cl.duoc.sonidovivo.service;

import cl.duoc.sonidovivo.dto.CategoriaResponse;
import cl.duoc.sonidovivo.dto.MarcaResponse;
import cl.duoc.sonidovivo.dto.ProductoRequest;
import cl.duoc.sonidovivo.dto.ProductoResponse;
import cl.duoc.sonidovivo.exception.ConflictoException;
import cl.duoc.sonidovivo.exception.RecursoNoEncontradoException;
import cl.duoc.sonidovivo.exception.SolicitudInvalidaException;
import cl.duoc.sonidovivo.model.Categoria;
import cl.duoc.sonidovivo.model.Marca;
import cl.duoc.sonidovivo.model.Producto;
import cl.duoc.sonidovivo.repository.CategoriaRepository;
import cl.duoc.sonidovivo.repository.MarcaRepository;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.duoc.sonidovivo.dto.CategoriaRequest;

import java.util.List;
import java.util.Locale;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId) {
        List<Producto> productos = categoriaId == null
                ? productoRepository.findByActivoTrueOrderByCodigoAsc()
                : productoRepository.findByActivoTrueAndCategoria_IdOrderByCodigoAsc(categoriaId);
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscarActivo(id));
    }

    /** busqueda por código (GA001...), que es lo que usa hoy la ruta /detalles/:codigo del frontend. */
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorCodigo(String codigo) {
        Producto p = productoRepository.findByCodigoIgnoreCase(codigo)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + codigo + " no encontrado"));
        return ProductoResponse.desde(p);
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo);
        }
        Producto p = new Producto();
        p.setCodigo(codigo);
        aplicarDatos(p, req);
        return ProductoResponse.desde(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = buscarActivo(id);
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        if (!codigo.equalsIgnoreCase(p.getCodigo()) && productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo);
        }
        p.setCodigo(codigo);
        aplicarDatos(p, req);
        return ProductoResponse.desde(p);
    }

    @Transactional
    public ProductoResponse actualizarStock(Long id, int stock) {
        Producto p = buscarActivo(id);
        p.setStock(stock);
        return ProductoResponse.desde(p);
    }

    /** eliminacion logica: el producto deja de aparecer en el catalogo, pero los pedidos antiguos lo conservan. */
    @Transactional
    public void eliminar(Long id) {
        Producto p = buscarActivo(id);
        p.setActivo(false);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAll().stream().map(CategoriaResponse::desde).toList();
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest req) {
        String nombre = req.nombre().trim();
        if (categoriaRepository.findByNombreIgnoreCase(nombre).isPresent()) {
            throw new ConflictoException("Ya existe la categoría " + nombre);
        }
        return CategoriaResponse.desde(categoriaRepository.save(new Categoria(nombre)));
    }

    @Transactional
    public CategoriaResponse actualizarCategoria(Long id, CategoriaRequest req) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no encontrada"));
        String nombre = req.nombre().trim();
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> { throw new ConflictoException("Ya existe la categoría " + nombre); });
        c.setNombre(nombre);
        return CategoriaResponse.desde(c);
    }

    @Transactional
    public void eliminarCategoria(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no encontrada"));
        if (productoRepository.existsByCategoria_Id(id)) {
            throw new ConflictoException("No se puede eliminar: la categoría tiene productos asociados");
        }
        categoriaRepository.delete(c);
    }

    @Transactional(readOnly = true)
    public List<MarcaResponse> listarMarcas() {
        return marcaRepository.findAllByOrderByNombreAsc().stream().map(MarcaResponse::desde).toList();
    }

    private void aplicarDatos(Producto p, ProductoRequest req) {
        Categoria categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría " + req.categoriaId() + " no existe"));
        p.setNombre(req.nombre().trim());
        // la marca se busca por nombre, si es nueva se agrega a la tabla marca.
        String nombreMarca = req.marca().trim();
        Marca marca = marcaRepository.findByNombreIgnoreCase(nombreMarca)
                .orElseGet(() -> marcaRepository.save(new Marca(nombreMarca)));
        p.setMarca(marca);
        p.setModelo(req.modelo());
        p.setDescripcion(req.descripcion());
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        p.setImagen(req.imagen());
        p.setCategoria(categoria);
    }

    private Producto buscarActivo(Long id) {
        return productoRepository.findById(id)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no encontrado"));
    }
}
