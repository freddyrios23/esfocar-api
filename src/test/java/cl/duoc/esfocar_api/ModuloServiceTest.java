
package cl.duoc.esfocar_api;

import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.repository.ModuloRepository;
import cl.duoc.esfocar_api.service.ModuloService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModuloServiceTest {

    @Mock
    private ModuloRepository moduloRepository;

    @InjectMocks
    private ModuloService moduloService;

    // Comprueba que se puedan listar los módulos.
    @Test
    void listarModulos() {
        when(moduloRepository.findAll())
                .thenReturn(Arrays.asList(new Modulo(), new Modulo()));

        assertEquals(2, moduloService.listar().size());
    }

    // Comprueba que se pueda buscar un módulo existente.
    @Test
    void buscarModulo() {
        Modulo modulo = new Modulo();

        when(moduloRepository.findById(1L))
                .thenReturn(Optional.of(modulo));

        assertNotNull(moduloService.buscarPorId(1L));
    }

    // Comprueba que la búsqueda devuelva null si no existe.
    @Test
    void buscarModuloInexistente() {
        when(moduloRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(moduloService.buscarPorId(99L));
    }

    // Comprueba que se pueda guardar un módulo.
    @Test
    void crearModulo() {
        Modulo modulo = new Modulo();

        when(moduloRepository.save(modulo)).thenReturn(modulo);

        assertNotNull(moduloService.guardar(modulo));
    }

    // Comprueba que se pueda actualizar un módulo.
    @Test
    void actualizarModulo() {
        Modulo modulo = new Modulo();
        Modulo datos = new Modulo();
        datos.setNombre("Formacion Institucional");

        when(moduloRepository.findById(1L))
                .thenReturn(Optional.of(modulo));
        when(moduloRepository.save(modulo)).thenReturn(modulo);

        assertNotNull(moduloService.actualizar(1L, datos));
        assertEquals("Formacion Institucional", modulo.getNombre());
    }

    // Comprueba que no se actualice un módulo inexistente.
    @Test
    void actualizarModuloInexistente() {
        when(moduloRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(moduloService.actualizar(99L, new Modulo()));
    }

    // Comprueba que se pueda eliminar un módulo.
    @Test
    void eliminarModulo() {
        when(moduloRepository.existsById(1L)).thenReturn(true);

        assertTrue(moduloService.eliminar(1L));

        verify(moduloRepository).deleteById(1L);
    }

    // Comprueba que no se elimine un módulo inexistente.
    @Test
    void eliminarModuloInexistente() {
        when(moduloRepository.existsById(99L)).thenReturn(false);

        assertFalse(moduloService.eliminar(99L));

        verify(moduloRepository, never()).deleteById(99L);
    }
}
