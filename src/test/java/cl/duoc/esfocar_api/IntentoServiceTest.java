package cl.duoc.esfocar_api;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import cl.duoc.esfocar_api.model.Alternativa;
import cl.duoc.esfocar_api.model.Cuestionario;
import cl.duoc.esfocar_api.model.Intento;
import cl.duoc.esfocar_api.model.Pregunta;
import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.CuestionarioRepository;
import cl.duoc.esfocar_api.repository.IntentoRepository;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.service.IntentoService;
import cl.duoc.esfocar_api.web.dto.IntentoRequestDTO;
import cl.duoc.esfocar_api.web.dto.RespuestaSeleccionDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntentoServiceTest {

    @Mock
    private IntentoRepository intentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CuestionarioRepository cuestionarioRepository;

    @InjectMocks
    private IntentoService intentoService;

    private Usuario usuario;
    private Cuestionario cuestionario;

    @BeforeEach
    void configurar() {
        usuario = new Usuario();
        usuario.setId(3L);
        usuario.setCorreo("estudiante@example.com");
        usuario.setRol(Rol.ESTUDIANTE);

        cuestionario = crearCuestionario();
    }

    private void prepararEntidades() {
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));
        when(cuestionarioRepository.findById(8L)).thenReturn(Optional.of(cuestionario));
    }

    private void prepararPersistencia() {
        prepararEntidades();
        when(intentoRepository.save(any(Intento.class))).thenAnswer(invocation -> {
            Intento intento = invocation.getArgument(0);
            intento.setId(20L);
            return intento;
        });
    }

    @Test
    void registraIntentoConTodasLasRespuestasCorrectas() {
        prepararPersistencia();

        var resultado = intentoService.registrar(solicitud(
                new RespuestaSeleccionDTO(10L, 100L),
                new RespuestaSeleccionDTO(11L, 110L)),
                "estudiante@example.com");

        assertEquals(2, resultado.puntaje());
        assertEquals(2, resultado.totalPreguntas());
        assertEquals(0, resultado.porcentaje().compareTo(new java.math.BigDecimal("100.00")));
        assertNotNull(resultado.fechaRealizacion());
    }

    @Test
    void calculaPuntajeYPorcentajeConRespuestasIncorrectas() {
        prepararPersistencia();

        var resultado = intentoService.registrar(solicitud(
                new RespuestaSeleccionDTO(10L, 101L),
                new RespuestaSeleccionDTO(11L, 110L)),
                "estudiante@example.com");

        assertEquals(1, resultado.puntaje());
        assertEquals(2, resultado.totalPreguntas());
        assertEquals(0, resultado.porcentaje().compareTo(new java.math.BigDecimal("50.00")));
    }

    @Test
    void rechazaUnaPreguntaQueNoPerteneceAlCuestionario() {
        prepararEntidades();

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.registrar(solicitud(
                        new RespuestaSeleccionDTO(99L, 100L),
                        new RespuestaSeleccionDTO(11L, 110L)),
                        "estudiante@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(intentoRepository, never()).save(any(Intento.class));
    }

    @Test
    void rechazaUnaAlternativaQueNoPerteneceALaPregunta() {
        prepararEntidades();

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.registrar(solicitud(
                        new RespuestaSeleccionDTO(10L, 110L),
                        new RespuestaSeleccionDTO(11L, 111L)),
                        "estudiante@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(intentoRepository, never()).save(any(Intento.class));
    }

    @Test
    void rechazaRespuestasIncompletas() {
        prepararEntidades();

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.registrar(solicitud(
                        new RespuestaSeleccionDTO(10L, 100L)),
                        "estudiante@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(intentoRepository, never()).save(any(Intento.class));
    }

    @Test
    void rechazaPreguntasRespondidasMasDeUnaVez() {
        prepararEntidades();

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.registrar(solicitud(
                        new RespuestaSeleccionDTO(10L, 100L),
                        new RespuestaSeleccionDTO(10L, 101L)),
                        "estudiante@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(intentoRepository, never()).save(any(Intento.class));
    }

    @Test
    void persisteElIntentoConRespuestasMedianteCascada() {
        prepararPersistencia();

        intentoService.registrar(solicitud(
                new RespuestaSeleccionDTO(10L, 100L),
                new RespuestaSeleccionDTO(11L, 110L)),
                "estudiante@example.com");

        ArgumentCaptor<Intento> captor = ArgumentCaptor.forClass(Intento.class);
        verify(intentoRepository).save(captor.capture());
        Intento intento = captor.getValue();

        assertEquals(2, intento.getRespuestas().size());
        assertSame(intento, intento.getRespuestas().get(0).getIntento());
        assertSame(cuestionario, intento.getCuestionario());
        assertSame(usuario, intento.getUsuario());
    }

    @Test
    void noPermiteRegistrarUnIntentoEnNombreDeOtroUsuario() {
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.registrar(
                        new IntentoRequestDTO(
                                99L,
                                8L,
                                List.of(new RespuestaSeleccionDTO(10L, 100L))),
                        "estudiante@example.com"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(cuestionarioRepository, intentoRepository);
    }

    @Test
    void estudianteSoloPuedeConsultarSuPropioHistorial() {
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.historialPorUsuario(99L, "estudiante@example.com"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(intentoRepository);
    }

    @Test
    void estudiantePuedeConsultarSuPropioHistorial() {
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));
        when(intentoRepository.findAllByUsuario_IdOrderByFechaRealizacionDesc(3L))
                .thenReturn(List.of());

        assertEquals(
                List.of(),
                intentoService.historialPorUsuario(3L, "estudiante@example.com"));
    }

    @Test
    void profesorPuedeConsultarResultadosDeUnCuestionarioPropio() {
        Usuario profesor = new Usuario();
        profesor.setId(4L);
        profesor.setCorreo("profesor@example.com");
        profesor.setRol(Rol.PROFESOR);
        cuestionario.setProfesor(profesor);
        when(usuarioRepository.findByCorreoIgnoreCase("profesor@example.com"))
                .thenReturn(Optional.of(profesor));
        when(cuestionarioRepository.findById(8L)).thenReturn(Optional.of(cuestionario));
        when(intentoRepository.findAllByCuestionario_IdOrderByFechaRealizacionDesc(8L))
                .thenReturn(List.of());

        assertEquals(
                List.of(),
                intentoService.resultadosPorCuestionario(8L, "profesor@example.com"));
    }

    @Test
    void profesorNoPuedeConsultarResultadosDeUnCuestionarioAjeno() {
        Usuario profesorAutenticado = new Usuario();
        profesorAutenticado.setId(4L);
        profesorAutenticado.setCorreo("profesor@example.com");
        profesorAutenticado.setRol(Rol.PROFESOR);
        Usuario otroProfesor = new Usuario();
        otroProfesor.setId(5L);
        cuestionario.setProfesor(otroProfesor);
        when(usuarioRepository.findByCorreoIgnoreCase("profesor@example.com"))
                .thenReturn(Optional.of(profesorAutenticado));
        when(cuestionarioRepository.findById(8L)).thenReturn(Optional.of(cuestionario));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.resultadosPorCuestionario(8L, "profesor@example.com"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(intentoRepository, never())
                .findAllByCuestionario_IdOrderByFechaRealizacionDesc(anyLong());
    }

    @Test
    void estudiantePuedeConsultarElDetalleDeSuIntento() {
        Intento intento = crearIntentoDelEstudiante();
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));
        when(intentoRepository.findWithRespuestasById(20L)).thenReturn(Optional.of(intento));

        var detalle = intentoService.buscarDetalle(20L, "estudiante@example.com");

        assertEquals(20L, detalle.resultado().intentoId());
    }

    @Test
    void estudianteNoPuedeConsultarElDetalleDeOtroUsuario() {
        Usuario otroUsuario = new Usuario();
        otroUsuario.setId(99L);
        Intento intento = crearIntentoDelEstudiante();
        intento.setUsuario(otroUsuario);
        when(usuarioRepository.findByCorreoIgnoreCase("estudiante@example.com"))
                .thenReturn(Optional.of(usuario));
        when(intentoRepository.findWithRespuestasById(20L)).thenReturn(Optional.of(intento));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> intentoService.buscarDetalle(20L, "estudiante@example.com"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    private IntentoRequestDTO solicitud(RespuestaSeleccionDTO... respuestas) {
        return new IntentoRequestDTO(3L, 8L, List.of(respuestas));
    }

    private Cuestionario crearCuestionario() {
        Cuestionario resultado = new Cuestionario();
        resultado.setId(8L);
        resultado.setTitulo("Cuestionario de prueba");

        Pregunta primera = new Pregunta();
        primera.setId(10L);
        primera.setEnunciado("Pregunta uno");
        primera.agregarAlternativa(alternativa(100L, true));
        primera.agregarAlternativa(alternativa(101L, false));
        resultado.agregarPregunta(primera);

        Pregunta segunda = new Pregunta();
        segunda.setId(11L);
        segunda.setEnunciado("Pregunta dos");
        segunda.agregarAlternativa(alternativa(110L, true));
        segunda.agregarAlternativa(alternativa(111L, false));
        resultado.agregarPregunta(segunda);

        return resultado;
    }

    private Alternativa alternativa(Long id, boolean correcta) {
        Alternativa alternativa = new Alternativa();
        alternativa.setId(id);
        alternativa.setTexto("Alternativa " + id);
        alternativa.setCorrecta(correcta);
        return alternativa;
    }

    private Intento crearIntentoDelEstudiante() {
        Intento intento = new Intento();
        intento.setId(20L);
        intento.setUsuario(usuario);
        intento.setCuestionario(cuestionario);
        intento.setFechaRealizacion(LocalDateTime.now());
        intento.setPuntaje(1);
        intento.setTotalPreguntas(2);
        intento.setPorcentaje(new BigDecimal("50.00"));
        return intento;
    }
}
