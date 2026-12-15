package cl.duoc.esfocar_api;

import java.util.Optional;

import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.service.UsuarioDetailsService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void cargaCorreoContrasenaCifradaYRolDesdeElUsuario() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("profesor@example.com");
        usuario.setContrasena("$2a$hash");
        usuario.setRol(Rol.PROFESOR);
        when(usuarioRepository.findByCorreoIgnoreCase("profesor@example.com"))
                .thenReturn(Optional.of(usuario));

        var usuarioCargado = usuarioDetailsService.loadUserByUsername("profesor@example.com");

        assertEquals("profesor@example.com", usuarioCargado.getUsername());
        assertEquals("$2a$hash", usuarioCargado.getPassword());
        assertTrue(usuarioCargado.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PROFESOR")));
    }

    @Test
    void cargaElRolEstudianteSinConcederPermisosDeProfesor() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("estudiante@example.com");
        usuario.setContrasena("$2a$hash");
        usuario.setRol(Rol.ESTUDIANTE);
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));

        var usuarioCargado = usuarioDetailsService.loadUserByUsername("estudiante@example.com");

        assertTrue(usuarioCargado.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ESTUDIANTE")));
        assertFalse(usuarioCargado.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PROFESOR")));
    }

    @Test
    void rechazaUnCorreoQueNoExiste() {
        when(usuarioRepository.findByCorreoIgnoreCase("desconocido@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("desconocido@example.com"));
    }
}
