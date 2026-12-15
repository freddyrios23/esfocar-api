package cl.duoc.esfocar_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.service.UsuarioService;
import cl.duoc.esfocar_api.web.dto.LoginResponseDTO;
import cl.duoc.esfocar_api.web.dto.RegistroRequestDTO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<LoginResponseDTO> registrar(
            @Valid @RequestBody RegistroRequestDTO solicitud) {
        Usuario usuario = usuarioService.registrar(solicitud);
        LoginResponseDTO respuesta = new LoginResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}
