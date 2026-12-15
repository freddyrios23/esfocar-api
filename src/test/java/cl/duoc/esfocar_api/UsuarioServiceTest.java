package cl.duoc.esfocar_api;

import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.service.UsuarioService;
import cl.duoc.esfocar_api.web.dto.RegistroRequestDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registraEstudianteConCorreoNormalizadoYContrasenaProtegida() {
        RegistroRequestDTO solicitud =
                new RegistroRequestDTO(" Ana ", " ANA@EXAMPLE.COM ", "clave-segura");
        when(usuarioRepository.existsByCorreoIgnoreCase("ana@example.com")).thenReturn(false);
        when(passwordEncoder.encode("clave-segura")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(1L);
            return usuario;
        });

        Usuario resultado = usuarioService.registrar(solicitud);

        assertEquals(1L, resultado.getId());
        assertEquals(Rol.ESTUDIANTE, resultado.getRol());
        assertEquals("ana@example.com", resultado.getCorreo());
        assertEquals("$2a$hash", resultado.getContrasena());
        verify(passwordEncoder).encode("clave-segura");
    }

    @Test
    void rechazaUnCorreoYaRegistrado() {
        when(usuarioRepository.existsByCorreoIgnoreCase("ana@example.com")).thenReturn(true);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.registrar(
                        new RegistroRequestDTO("Ana", "ana@example.com", "clave-segura")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
}
