package cl.duoc.esfocar_api.web.dto;

import java.util.List;

public record IntentoDetalleDTO(
        ResultadoIntentoDTO resultado,
        List<RespuestaIntentoDTO> respuestas) {
}
