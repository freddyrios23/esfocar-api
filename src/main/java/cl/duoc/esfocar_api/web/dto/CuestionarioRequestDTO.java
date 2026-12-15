package cl.duoc.esfocar_api.web.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CuestionarioRequestDTO(
        @NotBlank(message = "El título es obligatorio")
        String titulo,
        String descripcion,
        @NotNull(message = "El módulo es obligatorio")
        Long moduloId,
        @NotEmpty(message = "El cuestionario debe tener al menos una pregunta")
        List<@Valid PreguntaRequestDTO> preguntas) {
}
