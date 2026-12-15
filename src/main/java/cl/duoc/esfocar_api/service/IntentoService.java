package cl.duoc.esfocar_api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.esfocar_api.model.Alternativa;
import cl.duoc.esfocar_api.model.Cuestionario;
import cl.duoc.esfocar_api.model.Intento;
import cl.duoc.esfocar_api.model.Pregunta;
import cl.duoc.esfocar_api.model.Respuesta;
import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.CuestionarioRepository;
import cl.duoc.esfocar_api.repository.IntentoRepository;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.web.dto.IntentoDetalleDTO;
import cl.duoc.esfocar_api.web.dto.IntentoRequestDTO;
import cl.duoc.esfocar_api.web.dto.RespuestaIntentoDTO;
import cl.duoc.esfocar_api.web.dto.RespuestaSeleccionDTO;
import cl.duoc.esfocar_api.web.dto.ResultadoIntentoDTO;

@Service
public class IntentoService {

    private final IntentoRepository intentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CuestionarioRepository cuestionarioRepository;

    public IntentoService(
            IntentoRepository intentoRepository,
            UsuarioRepository usuarioRepository,
            CuestionarioRepository cuestionarioRepository) {
        this.intentoRepository = intentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cuestionarioRepository = cuestionarioRepository;
    }

    @Transactional
    public ResultadoIntentoDTO registrar(IntentoRequestDTO solicitud, String correoAutenticado) {
        validarSolicitud(solicitud);

        Usuario usuario = buscarUsuarioAutenticado(correoAutenticado);
        if (!usuario.getId().equals(solicitud.usuarioId())) {
            throw accesoDenegado();
        }

        Cuestionario cuestionario = cuestionarioRepository.findById(solicitud.cuestionarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));

        Map<Long, Pregunta> preguntas = cuestionario.getPreguntas().stream()
                .collect(Collectors.toMap(Pregunta::getId, Function.identity()));

        if (preguntas.isEmpty()) {
            throw solicitudInvalida("El cuestionario no tiene preguntas");
        }
        if (solicitud.respuestas().size() != preguntas.size()) {
            throw solicitudInvalida("Debe responder todas las preguntas una sola vez");
        }

        Intento intento = new Intento();
        intento.setUsuario(usuario);
        intento.setCuestionario(cuestionario);
        intento.setFechaRealizacion(LocalDateTime.now());
        intento.setTotalPreguntas(preguntas.size());

        Set<Long> preguntasRespondidas = new HashSet<>();
        int puntaje = 0;

        for (RespuestaSeleccionDTO seleccion : solicitud.respuestas()) {
            if (seleccion == null || seleccion.preguntaId() == null || seleccion.alternativaId() == null) {
                throw solicitudInvalida("Cada respuesta debe indicar pregunta y alternativa");
            }
            if (!preguntasRespondidas.add(seleccion.preguntaId())) {
                throw solicitudInvalida("No se puede responder una pregunta más de una vez");
            }

            Pregunta pregunta = preguntas.get(seleccion.preguntaId());
            if (pregunta == null) {
                throw solicitudInvalida("La pregunta no pertenece al cuestionario");
            }

            Alternativa alternativa = pregunta.getAlternativas().stream()
                    .filter(opcion -> opcion.getId().equals(seleccion.alternativaId()))
                    .findFirst()
                    .orElseThrow(() -> solicitudInvalida(
                            "La alternativa no pertenece a la pregunta"));

            if (alternativa.isCorrecta()) {
                puntaje++;
            }

            Respuesta respuesta = new Respuesta();
            respuesta.setPregunta(pregunta);
            respuesta.setAlternativaSeleccionada(alternativa);
            intento.agregarRespuesta(respuesta);
        }

        if (preguntasRespondidas.size() != preguntas.size()) {
            throw solicitudInvalida("Debe responder todas las preguntas");
        }

        intento.setPuntaje(puntaje);
        intento.setPorcentaje(BigDecimal.valueOf(puntaje)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(preguntas.size()), 2, RoundingMode.HALF_UP));

        return convertirResultado(intentoRepository.save(intento));
    }

    @Transactional(readOnly = true)
    public List<ResultadoIntentoDTO> historialPorUsuario(Long usuarioId, String correoAutenticado) {
        Usuario usuarioAutenticado = buscarUsuarioAutenticado(correoAutenticado);
        if (!usuarioAutenticado.getId().equals(usuarioId)) {
            throw accesoDenegado();
        }

        return intentoRepository.findAllByUsuario_IdOrderByFechaRealizacionDesc(usuarioId).stream()
                .map(this::convertirResultado)
                .toList();
    }

    @Transactional(readOnly = true)
    public IntentoDetalleDTO buscarDetalle(Long intentoId, String correoAutenticado) {
        Usuario usuarioAutenticado = buscarUsuarioAutenticado(correoAutenticado);
        Intento intento = intentoRepository.findWithRespuestasById(intentoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Intento no encontrado"));

        boolean esPropio = intento.getUsuario().getId().equals(usuarioAutenticado.getId());
        boolean perteneceASuCuestionario = usuarioAutenticado.getRol() == Rol.PROFESOR
                && intento.getCuestionario().getProfesor() != null
                && intento.getCuestionario().getProfesor().getId().equals(usuarioAutenticado.getId());
        if (!esPropio && !perteneceASuCuestionario) {
            throw accesoDenegado();
        }

        List<RespuestaIntentoDTO> respuestas = intento.getRespuestas().stream()
                .map(respuesta -> new RespuestaIntentoDTO(
                        respuesta.getPregunta().getId(),
                        respuesta.getPregunta().getEnunciado(),
                        respuesta.getAlternativaSeleccionada().getId(),
                        respuesta.getAlternativaSeleccionada().getTexto()))
                .toList();

        return new IntentoDetalleDTO(convertirResultado(intento), respuestas);
    }

    @Transactional(readOnly = true)
    public List<ResultadoIntentoDTO> resultadosPorCuestionario(
            Long cuestionarioId,
            String correoAutenticado) {
        Usuario usuarioAutenticado = buscarUsuarioAutenticado(correoAutenticado);
        if (usuarioAutenticado.getRol() != Rol.PROFESOR) {
            throw accesoDenegado();
        }

        Cuestionario cuestionario = cuestionarioRepository.findById(cuestionarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));
        if (cuestionario.getProfesor() == null
                || !cuestionario.getProfesor().getId().equals(usuarioAutenticado.getId())) {
            throw accesoDenegado();
        }

        return intentoRepository.findAllByCuestionario_IdOrderByFechaRealizacionDesc(cuestionarioId).stream()
                .map(this::convertirResultado)
                .toList();
    }

    private ResultadoIntentoDTO convertirResultado(Intento intento) {
        return new ResultadoIntentoDTO(
                intento.getId(),
                intento.getUsuario().getId(),
                intento.getCuestionario().getId(),
                intento.getCuestionario().getTitulo(),
                intento.getFechaRealizacion(),
                intento.getPuntaje(),
                intento.getTotalPreguntas(),
                intento.getPorcentaje());
    }

    private void validarSolicitud(IntentoRequestDTO solicitud) {
        if (solicitud == null || solicitud.usuarioId() == null || solicitud.cuestionarioId() == null) {
            throw solicitudInvalida("Debe indicar usuario y cuestionario");
        }
        if (solicitud.respuestas() == null || solicitud.respuestas().isEmpty()) {
            throw solicitudInvalida("Debe enviar las respuestas del cuestionario");
        }
    }

    private Usuario buscarUsuarioAutenticado(String correoAutenticado) {
        return usuarioRepository.findByCorreoIgnoreCase(correoAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario autenticado no encontrado"));
    }

    private ResponseStatusException accesoDenegado() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar estos datos");
    }

    private ResponseStatusException solicitudInvalida(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
