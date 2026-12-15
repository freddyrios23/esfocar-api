package cl.duoc.esfocar_api.web.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PreguntaRequestDTO(
        @NotBlank(message = "El enunciado es obligatorio")
        String enunciado,
        @Size(min = 4, max = 4, message = "Cada pregunta debe tener exactamente cuatro alternativas")
        List<@Valid AlternativaRequestDTO> alternativas) {
}
