package cl.duoc.esfocar_api.web.dto;

public record AlternativaResponseDTO(
        Long id,
        String texto,
        boolean correcta) {
}
