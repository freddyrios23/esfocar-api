package cl.duoc.esfocar_api.web.dto;

import java.util.List;

public record CuestionarioResolverDTO(
        Long id,
        String titulo,
        String descripcion,
        List<PreguntaResolverDTO> preguntas) {
}
