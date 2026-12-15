package cl.duoc.esfocar_api.web.dto;

import java.util.List;

public record PreguntaResponseDTO(
        Long id,
        String enunciado,
        List<AlternativaResponseDTO> alternativas) {
}
