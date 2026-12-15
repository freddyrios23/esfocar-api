package cl.duoc.esfocar_api;

import java.util.Optional;

import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.service.AuthService;
import cl.duoc.esfocar_api.service.UsuarioService;
import cl.duoc.esfocar_api.web.dto.LoginRequestDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void iniciaSesionYDevuelveSoloDatosBasicos() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana");
        usuario.setCorreo("ana@example.com");
        usuario.setContrasena("$2a$hash");
        usuario.setRol(Rol.ESTUDIANTE);
        when(usuarioService.buscarPorCorreo("ana@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave-segura", "$2a$hash")).thenReturn(true);

        var respuesta = authService.iniciarSesion(
                new LoginRequestDTO("ana@example.com", "clave-segura"));

        assertEquals(1L, respuesta.id());
        assertEquals("Ana", respuesta.nombre());
        assertEquals("ana@example.com", respuesta.correo());
        assertEquals(Rol.ESTUDIANTE, respuesta.rol());
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() {
        Usuario usuario = new Usuario();
        usuario.setContrasena("$2a$hash");
        when(usuarioService.buscarPorCorreo("ana@example.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("incorrecta", "$2a$hash")).thenReturn(false);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> authService.iniciarSesion(
                        new LoginRequestDTO("ana@example.com", "incorrecta")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }
}
