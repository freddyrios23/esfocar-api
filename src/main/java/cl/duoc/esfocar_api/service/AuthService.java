package cl.duoc.esfocar_api.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.web.dto.LoginRequestDTO;
import cl.duoc.esfocar_api.web.dto.LoginResponseDTO;

@Service
public class AuthService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioService usuarioService,
            PasswordEncoder passwordEncoder) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponseDTO iniciarSesion(LoginRequestDTO solicitud) {
        Usuario usuario = usuarioService.buscarPorCorreo(solicitud.correo())
                .orElseThrow(this::credencialesInvalidas);

        if (!passwordEncoder.matches(solicitud.contrasena(), usuario.getContrasena())) {
            throw credencialesInvalidas();
        }

        return new LoginResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());
    }

    private ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Correo o contraseña incorrectos");
    }
}
