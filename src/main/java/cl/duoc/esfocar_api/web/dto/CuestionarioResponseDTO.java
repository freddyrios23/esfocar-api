package cl.duoc.esfocar_api.web.dto;

import java.util.List;

public record CuestionarioResponseDTO(
        Long id,
        String titulo,
        String descripcion,
        Long moduloId,
        List<PreguntaResponseDTO> preguntas) {
}
