
package cl.duoc.esfocar_api;

import cl.duoc.esfocar_api.controller.ModuloController;
import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.service.ModuloService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModuloControllerTest {

    private ModuloService moduloService;
    private ModuloController moduloController;

    @BeforeEach
    void configurar() {
        moduloService = mock(ModuloService.class);
        moduloController = new ModuloController(moduloService);
    }

    // Comprueba que se puedan listar los módulos.
    @Test
    void listarModulos() {
        when(moduloService.listar()).thenReturn(List.of(new Modulo()));

        List<Modulo> resultado = moduloController.listar();

        assertEquals(1, resultado.size());
    }

    // Comprueba la búsqueda de un módulo existente.
    @Test
    void buscarModuloExistente() {
        Modulo modulo = new Modulo();

        when(moduloService.buscarPorId(1L)).thenReturn(modulo);

        ResponseEntity<Modulo> respuesta = moduloController.buscar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
    }

    // Comprueba la búsqueda de un módulo inexistente.
    @Test
    void buscarModuloInexistente() {
        when(moduloService.buscarPorId(99L)).thenReturn(null);

        ResponseEntity<Modulo> respuesta = moduloController.buscar(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }

    // Comprueba el registro de un módulo.
    @Test
    void guardarModulo() {
        Modulo modulo = new Modulo();

        when(moduloService.guardar(modulo)).thenReturn(modulo);

        ResponseEntity<Modulo> respuesta = moduloController.guardar(modulo);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
    }

    // Comprueba la actualización de un módulo existente.
    @Test
    void actualizarModuloExistente() {
        Modulo modulo = new Modulo();

        when(moduloService.actualizar(1L, modulo)).thenReturn(modulo);

        ResponseEntity<Modulo> respuesta =
                moduloController.actualizar(1L, modulo);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
    }

    // Comprueba la actualización de un módulo inexistente.
    @Test
    void actualizarModuloInexistente() {
        Modulo modulo = new Modulo();

        when(moduloService.actualizar(99L, modulo)).thenReturn(null);

        ResponseEntity<Modulo> respuesta =
                moduloController.actualizar(99L, modulo);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }

    // Comprueba la eliminación de un módulo existente.
    @Test
    void eliminarModuloExistente() {
        when(moduloService.eliminar(1L)).thenReturn(true);

        ResponseEntity<Void> respuesta = moduloController.eliminar(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
    }

    // Comprueba la eliminación de un módulo inexistente.
    @Test
    void eliminarModuloInexistente() {
        when(moduloService.eliminar(99L)).thenReturn(false);

        ResponseEntity<Void> respuesta = moduloController.eliminar(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }
}
