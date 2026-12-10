package cl.duoc.sonidovivo.controller;

import cl.duoc.sonidovivo.dto.*;
import cl.duoc.sonidovivo.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "3. Catálogo", description = "Productos y categorías. Lectura pública; escritura con permisos por rol")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorías", description = "Público. Pantalla: Inicio / filtro del catálogo.")
    public List<CategoriaResponse> categorias() {
        return productoService.listarCategorias();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear categoría", description = "Solo Administrador.")
    @ApiResponse(responseCode = "409", description = "Nombre duplicado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaRequest req) {
        return productoService.crearCategoria(req);
    }

    @PutMapping("/categorias/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Modificar categoría", description = "Solo Administrador.")
    public CategoriaResponse actualizarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return productoService.actualizarCategoria(id, req);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar categoría", description = "Solo Administrador. 409 si tiene productos asociados.")
    public void eliminarCategoria(@PathVariable Long id) {
        productoService.eliminarCategoria(id);
    }

    @GetMapping("/marcas")
    @Operation(summary = "Listar marcas", description = "Público. Útil para el formulario de Agregar/Editar producto.")
    public List<MarcaResponse> marcas() {
        return productoService.listarMarcas();
    }

    @GetMapping("/productos")
    @Operation(summary = "Listar productos", description = "Público. Filtro opcional ?categoriaId=1. Pantalla: Catálogo.")
    public List<ProductoResponse> listar(@RequestParam(required = false) Long categoriaId) {
        return productoService.listar(categoriaId);
    }

    @GetMapping("/productos/{id}")
    @Operation(summary = "Ver producto por id", description = "Público.")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @GetMapping("/productos/codigo/{codigo}")
    @Operation(summary = "Ver producto por código", description = "Público. Pantalla: Detalles (/detalles/:codigo).")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ProductoResponse obtenerPorCodigo(@PathVariable String codigo) {
        return productoService.obtenerPorCodigo(codigo);
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear producto", description = "Solo Administrador. Pantalla: Agregar producto.")
    @ApiResponse(responseCode = "409", description = "Código duplicado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req) {
        return productoService.crear(req);
    }

    @PutMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Modificar producto", description = "Solo Administrador. Pantalla: Editar producto.")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @PatchMapping("/productos/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar stock", description = "Administrador o Vendedor.")
    public ProductoResponse actualizarStock(@PathVariable Long id, @Valid @RequestBody StockRequest req) {
        return productoService.actualizarStock(id, req.stock());
    }

    @DeleteMapping("/productos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar producto", description = "Solo Administrador. Eliminación lógica (deja de mostrarse en el catálogo).")
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
