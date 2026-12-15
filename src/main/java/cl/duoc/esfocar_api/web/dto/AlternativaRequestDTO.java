package cl.duoc.esfocar_api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlternativaRequestDTO(
        @NotBlank(message = "El texto de la alternativa es obligatorio")
        String texto,
        @NotNull(message = "Debe indicar si la alternativa es correcta")
        Boolean correcta) {
}
