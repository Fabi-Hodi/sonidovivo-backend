package cl.duoc.sonidovivo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** confirmacion de compra desde la pantalla de pago. El dueño del pedido sale del token, no del cuerpo. */
public record PedidoRequest(
        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Valid
        List<ItemPedidoRequest> items,

        @Schema(example = "RETIRO", allowableValues = {"RETIRO", "DOMICILIO"})
        @NotBlank(message = "El tipo de entrega es obligatorio")
        String tipoEntrega,

        @Schema(example = "Av. Siempre Viva 742, Santiago",
                description = "Obligatoria para DOMICILIO. Si no se envía, se usa la dirección guardada del usuario.")
        @Size(max = 200)
        String direccionDespacho,

        @Schema(example = "1234", description = "Solo los 4 últimos dígitos. El frontend NO debe enviar el número completo ni el CVV.")
        @NotBlank(message = "Los últimos 4 dígitos de la tarjeta son obligatorios")
        @Pattern(regexp = "^\\d{4}$", message = "Debe tener exactamente 4 dígitos")
        String ultimosDigitosTarjeta
) { }
