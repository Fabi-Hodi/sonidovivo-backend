package cl.duoc.sonidovivo.dto;

import cl.duoc.sonidovivo.model.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoPedidoRequest(
        @Schema(example = "ENVIADO")
        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado
) { }
