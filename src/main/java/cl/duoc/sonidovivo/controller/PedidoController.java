package cl.duoc.sonidovivo.controller;

import cl.duoc.sonidovivo.dto.CambioEstadoPedidoRequest;
import cl.duoc.sonidovivo.dto.ErrorResponse;
import cl.duoc.sonidovivo.dto.PedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoResponse;
import cl.duoc.sonidovivo.dto.TipoEntregaResponse;
import cl.duoc.sonidovivo.dto.HistorialEstadoResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import cl.duoc.sonidovivo.security.UsuarioAutenticado;
import cl.duoc.sonidovivo.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "4. Pedidos", description = "Solicitud principal del caso. Regla: un pedido no puede superar el stock (409)")
@ApiResponse(responseCode = "401", description = "Sin token, token alterado o vencido", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "403", description = "Rol insuficiente o pedido de otra persona", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/tipos-entrega")
    @SecurityRequirements
    @Operation(summary = "Tipos de entrega", description = "Público. Opciones de la pantalla de Pago.")
    public List<TipoEntregaResponse> tiposEntrega() {
        return pedidoService.listarTiposEntrega();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido", description = "Cualquier usuario autenticado compra para sí mismo. Pantalla: Pago → Resultado. Registra un pago simulado con los 4 últimos dígitos.")
    @ApiResponse(responseCode = "201", description = "Pedido creado y stock descontado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos (ej. falta dirección para despacho)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Producto inexistente", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Stock insuficiente", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest req, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return pedidoService.crear(req, yo);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos",
        description = "Cliente: solo los suyos. Administrador y Vendedor: todos, o los de un usuario con ?usuarioId=.")
    public List<PedidoResponse> listar(@RequestParam(required = false) Long usuarioId,
    @AuthenticationPrincipal UsuarioAutenticado yo) {
        return pedidoService.listar(yo, usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver detalle de un pedido", description = "Cliente: solo si es suyo (403 si no). Administrador y Vendedor: cualquiera.")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PedidoResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return pedidoService.obtener(id, yo);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @Operation(summary = "Cambiar estado", description = "Administrador o Vendedor. PENDIENTE→PAGADO→ENVIADO→ENTREGADO, o CANCELADO (devuelve stock).")
    @ApiResponse(responseCode = "409", description = "Transición de estado no permitida", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoPedidoRequest req,
        @AuthenticationPrincipal UsuarioAutenticado yo) {
            return pedidoService.cambiarEstado(id, req.estado(), yo);
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar mi pedido", description = "El dueño cancela su pedido mientras esté PENDIENTE; el stock se devuelve.")
    @ApiResponse(responseCode = "409", description = "El pedido ya no está PENDIENTE", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PedidoResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return pedidoService.cancelarPropio(id, yo);
    }

    @GetMapping("/{id}/historial")
    @Operation(summary = "Historial de estados del pedido",
    description = "Cliente: solo si es suyo (403 si no). Administrador y Vendedor: cualquiera.")
    public List<HistorialEstadoResponse> historial(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado yo) {
        return pedidoService.historial(id, yo);
    }
}
