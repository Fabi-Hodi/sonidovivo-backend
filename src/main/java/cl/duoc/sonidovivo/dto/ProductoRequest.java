package cl.duoc.sonidovivo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record ProductoRequest(
        @Schema(example = "GA006")
        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^[A-Za-z]{1,4}\\d{3}$", message = "El código debe tener el formato letras + 3 dígitos, ej. GA006")
        String codigo,

        @Schema(example = "Guitarra Acústica Parlor")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120)
        String nombre,

        @Schema(example = "Yamaha", description = "Nombre de la marca. Si no existe en la tabla marca, se crea.")
        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 60)
        String marca,

        @Schema(example = "CSF1M")
        @Size(max = 60)
        String modelo,

        @Schema(example = "Guitarra de viaje con tapa sólida de pícea.")
        @Size(max = 500)
        String descripcion,

        @Schema(example = "299990")
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        Integer precio,

        @Schema(example = "7")
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock,

        @Schema(example = "/img/guitarras/GA1.png")
        @Size(max = 255)
        String imagen,

        @Schema(example = "1")
        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) { }
