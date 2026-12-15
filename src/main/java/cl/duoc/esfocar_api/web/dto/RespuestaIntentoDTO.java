package cl.duoc.esfocar_api.web.dto;

public record RespuestaIntentoDTO(
        Long preguntaId,
        String enunciado,
        Long alternativaId,
        String alternativaSeleccionada) {
}
