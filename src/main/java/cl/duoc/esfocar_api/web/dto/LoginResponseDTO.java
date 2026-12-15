package cl.duoc.esfocar_api.web.dto;

import cl.duoc.esfocar_api.model.Rol;

public record LoginResponseDTO(
        Long id,
        String nombre,
        String correo,
        Rol rol) {
}
