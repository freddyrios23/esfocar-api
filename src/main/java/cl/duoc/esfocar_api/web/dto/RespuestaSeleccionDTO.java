package cl.duoc.esfocar_api.web.dto;

import jakarta.validation.constraints.NotNull;

public record RespuestaSeleccionDTO(
        @NotNull(message = "El ID de la pregunta es obligatorio")
        Long preguntaId,
        @NotNull(message = "El ID de la alternativa es obligatorio")
        Long alternativaId) {
}
