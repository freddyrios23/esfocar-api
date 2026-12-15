package cl.duoc.esfocar_api.web.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record IntentoRequestDTO(
        @NotNull(message = "El ID del usuario es obligatorio")
        Long usuarioId,
        @NotNull(message = "El ID del cuestionario es obligatorio")
        Long cuestionarioId,
        @NotEmpty(message = "Debe responder todas las preguntas")
        List<@Valid RespuestaSeleccionDTO> respuestas) {
}
