package cl.duoc.esfocar_api;

import java.util.List;
import java.util.Optional;

import cl.duoc.esfocar_api.model.Cuestionario;
import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.CuestionarioRepository;
import cl.duoc.esfocar_api.repository.ModuloRepository;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.service.CuestionarioService;
import cl.duoc.esfocar_api.web.dto.AlternativaRequestDTO;
import cl.duoc.esfocar_api.web.dto.AlternativaResolverDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioRequestDTO;
import cl.duoc.esfocar_api.web.dto.PreguntaRequestDTO;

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
class CuestionarioServiceTest {

    @Mock
    private CuestionarioRepository cuestionarioRepository;

    @Mock
    private ModuloRepository moduloRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CuestionarioService cuestionarioService;

    @Test
    void creaCuestionarioConPreguntasYAlternativasMedianteCascada() {
        Modulo modulo = new Modulo();
        modulo.setId(7L);
        Usuario profesor = new Usuario();
        profesor.setId(4L);
        profesor.setCorreo("profesor@example.com");
        profesor.setRol(Rol.PROFESOR);
        when(moduloRepository.findById(7L)).thenReturn(Optional.of(modulo));
        when(usuarioRepository.findByCorreoIgnoreCase("profesor@example.com"))
                .thenReturn(Optional.of(profesor));
        when(cuestionarioRepository.save(any(Cuestionario.class))).thenAnswer(invocation -> {
            Cuestionario cuestionario = invocation.getArgument(0);
            cuestionario.setId(1L);
            cuestionario.getPreguntas().get(0).setId(2L);
            cuestionario.getPreguntas().get(0).getAlternativas()
                    .forEach(alternativa -> alternativa.setId(3L));
            return cuestionario;
        });

        var respuesta = cuestionarioService.crear(solicitudValida(), "profesor@example.com");

        assertEquals(1L, respuesta.id());
        assertEquals(7L, respuesta.moduloId());
        assertEquals(1, respuesta.preguntas().size());
        assertEquals(4, respuesta.preguntas().get(0).alternativas().size());
        assertEquals(1, respuesta.preguntas().get(0).alternativas().stream()
                .filter(alternativa -> alternativa.correcta())
                .count());

        ArgumentCaptor<Cuestionario> captor = ArgumentCaptor.forClass(Cuestionario.class);
        verify(cuestionarioRepository).save(captor.capture());
        assertSame(modulo, captor.getValue().getModulo());
        assertSame(profesor, captor.getValue().getProfesor());
        assertSame(captor.getValue(), captor.getValue().getPreguntas().get(0).getCuestionario());
        assertSame(captor.getValue().getPreguntas().get(0),
                captor.getValue().getPreguntas().get(0).getAlternativas().get(0).getPregunta());
    }

    @Test
    void rechazaPreguntaSinCuatroAlternativas() {
        CuestionarioRequestDTO solicitud = new CuestionarioRequestDTO(
                "Evaluación",
                null,
                7L,
                List.of(new PreguntaRequestDTO(
                        "Pregunta",
                        List.of(new AlternativaRequestDTO("Una", true)))));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> cuestionarioService.crear(solicitud, "profesor@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(moduloRepository, cuestionarioRepository, usuarioRepository);
    }

    @Test
    void rechazaPreguntaSinUnaUnicaAlternativaCorrecta() {
        CuestionarioRequestDTO solicitud = new CuestionarioRequestDTO(
                "Evaluación",
                null,
                7L,
                List.of(new PreguntaRequestDTO(
                        "Pregunta",
                        List.of(
                                new AlternativaRequestDTO("Una", false),
                                new AlternativaRequestDTO("Dos", false),
                                new AlternativaRequestDTO("Tres", false),
                                new AlternativaRequestDTO("Cuatro", false)))));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> cuestionarioService.crear(solicitud, "profesor@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(moduloRepository, cuestionarioRepository, usuarioRepository);
    }

    @Test
    void cuestionarioParaResolverNoIncluyeIndicadorDeRespuestaCorrecta() {
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setId(1L);
        cuestionario.setTitulo("Evaluación");

        var pregunta = new cl.duoc.esfocar_api.model.Pregunta();
        pregunta.setId(2L);
        pregunta.setEnunciado("Pregunta");
        var alternativa = new cl.duoc.esfocar_api.model.Alternativa();
        alternativa.setId(3L);
        alternativa.setTexto("Opción");
        alternativa.setCorrecta(true);
        pregunta.agregarAlternativa(alternativa);
        cuestionario.agregarPregunta(pregunta);

        when(cuestionarioRepository.findById(1L)).thenReturn(Optional.of(cuestionario));

        var respuesta = cuestionarioService.buscarParaResolver(1L);

        assertEquals(1L, respuesta.id());
        assertEquals(1, respuesta.preguntas().size());
        AlternativaResolverDTO alternativaRespuesta =
                respuesta.preguntas().get(0).alternativas().get(0);
        assertEquals("Opción", alternativaRespuesta.texto());
        assertFalse(java.util.Arrays.stream(alternativaRespuesta.getClass().getRecordComponents())
                .anyMatch(component -> component.getName().equals("correcta")));
    }

    private CuestionarioRequestDTO solicitudValida() {
        return new CuestionarioRequestDTO(
                " Evaluación ",
                "Descripción",
                7L,
                List.of(new PreguntaRequestDTO(
                        " Pregunta ",
                        List.of(
                                new AlternativaRequestDTO("Una", true),
                                new AlternativaRequestDTO("Dos", false),
                                new AlternativaRequestDTO("Tres", false),
                                new AlternativaRequestDTO("Cuatro", false)))));
    }
}
