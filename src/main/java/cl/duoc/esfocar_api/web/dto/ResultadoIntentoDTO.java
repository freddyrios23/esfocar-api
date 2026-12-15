package cl.duoc.esfocar_api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResultadoIntentoDTO(
        Long intentoId,
        Long usuarioId,
        Long cuestionarioId,
        String tituloCuestionario,
        LocalDateTime fechaRealizacion,
        int puntaje,
        int totalPreguntas,
        BigDecimal porcentaje) {
}
