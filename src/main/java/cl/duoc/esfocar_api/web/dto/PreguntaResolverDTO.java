package cl.duoc.esfocar_api.web.dto;

import java.util.List;

public record PreguntaResolverDTO(
        Long id,
        String enunciado,
        List<AlternativaResolverDTO> alternativas) {
}
