package cl.duoc.esfocar_api.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.esfocar_api.model.Alternativa;
import cl.duoc.esfocar_api.model.Cuestionario;
import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.model.Pregunta;
import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.repository.CuestionarioRepository;
import cl.duoc.esfocar_api.repository.ModuloRepository;
import cl.duoc.esfocar_api.repository.UsuarioRepository;
import cl.duoc.esfocar_api.web.dto.AlternativaRequestDTO;
import cl.duoc.esfocar_api.web.dto.AlternativaResolverDTO;
import cl.duoc.esfocar_api.web.dto.AlternativaResponseDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioRequestDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResolverDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResponseDTO;
import cl.duoc.esfocar_api.web.dto.PreguntaRequestDTO;
import cl.duoc.esfocar_api.web.dto.PreguntaResolverDTO;
import cl.duoc.esfocar_api.web.dto.PreguntaResponseDTO;

@Service
public class CuestionarioService {

    private final CuestionarioRepository cuestionarioRepository;
    private final ModuloRepository moduloRepository;
    private final UsuarioRepository usuarioRepository;

    public CuestionarioService(
            CuestionarioRepository cuestionarioRepository,
            ModuloRepository moduloRepository,
            UsuarioRepository usuarioRepository) {
        this.cuestionarioRepository = cuestionarioRepository;
        this.moduloRepository = moduloRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<CuestionarioResolverDTO> listar() {
        return cuestionarioRepository.findAll().stream()
                .map(this::convertirParaResolver)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuestionarioResolverDTO buscarPorId(Long id) {
        return cuestionarioRepository.findById(id)
                .map(this::convertirParaResolver)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));
    }

    @Transactional(readOnly = true)
    public CuestionarioResolverDTO buscarParaResolver(Long id) {
        Cuestionario cuestionario = cuestionarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));

        return convertirParaResolver(cuestionario);
    }

    private CuestionarioResolverDTO convertirParaResolver(Cuestionario cuestionario) {
        List<PreguntaResolverDTO> preguntas = cuestionario.getPreguntas().stream()
                .map(pregunta -> new PreguntaResolverDTO(
                        pregunta.getId(),
                        pregunta.getEnunciado(),
                        pregunta.getAlternativas().stream()
                                .map(alternativa -> new AlternativaResolverDTO(
                                        alternativa.getId(),
                                        alternativa.getTexto()))
                                .toList()))
                .toList();

        return new CuestionarioResolverDTO(
                cuestionario.getId(),
                cuestionario.getTitulo(),
                cuestionario.getDescripcion(),
                preguntas);
    }

    @Transactional(readOnly = true)
    public List<CuestionarioResolverDTO> listarPorModulo(Long moduloId) {
        if (!moduloRepository.existsById(moduloId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Módulo no encontrado");
        }

        return cuestionarioRepository.findAllByModulo_Id(moduloId).stream()
                .map(this::convertirParaResolver)
                .toList();
    }

    @Transactional
    public CuestionarioResponseDTO crear(CuestionarioRequestDTO solicitud, String correoProfesor) {
        validarSolicitud(solicitud);
        Modulo modulo = buscarModulo(solicitud.moduloId());
        Usuario profesor = usuarioRepository.findByCorreoIgnoreCase(correoProfesor)
                .filter(usuario -> usuario.getRol() == Rol.PROFESOR)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Solo un profesor puede crear cuestionarios"));
        Cuestionario cuestionario = crearEntidad(solicitud, modulo, profesor);

        return convertirRespuesta(cuestionarioRepository.save(cuestionario));
    }

    @Transactional
    public CuestionarioResponseDTO actualizar(Long id, CuestionarioRequestDTO solicitud) {
        validarSolicitud(solicitud);
        Modulo modulo = buscarModulo(solicitud.moduloId());
        Cuestionario cuestionario = cuestionarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));

        cuestionario.setTitulo(solicitud.titulo().trim());
        cuestionario.setDescripcion(solicitud.descripcion());
        cuestionario.setModulo(modulo);
        cuestionario.getPreguntas().clear();
        agregarPreguntas(cuestionario, solicitud.preguntas());

        return convertirRespuesta(cuestionarioRepository.save(cuestionario));
    }

    @Transactional
    public void eliminar(Long id) {
        Cuestionario cuestionario = cuestionarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cuestionario no encontrado"));
        cuestionarioRepository.delete(cuestionario);
    }

    private Cuestionario crearEntidad(
            CuestionarioRequestDTO solicitud,
            Modulo modulo,
            Usuario profesor) {
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setTitulo(solicitud.titulo().trim());
        cuestionario.setDescripcion(solicitud.descripcion());
        cuestionario.setModulo(modulo);
        cuestionario.setProfesor(profesor);
        agregarPreguntas(cuestionario, solicitud.preguntas());
        return cuestionario;
    }

    private void agregarPreguntas(
            Cuestionario cuestionario,
            List<PreguntaRequestDTO> preguntasSolicitud) {
        for (PreguntaRequestDTO preguntaSolicitud : preguntasSolicitud) {
            Pregunta pregunta = new Pregunta();
            pregunta.setEnunciado(preguntaSolicitud.enunciado().trim());

            for (AlternativaRequestDTO alternativaSolicitud : preguntaSolicitud.alternativas()) {
                Alternativa alternativa = new Alternativa();
                alternativa.setTexto(alternativaSolicitud.texto().trim());
                alternativa.setCorrecta(Boolean.TRUE.equals(alternativaSolicitud.correcta()));
                pregunta.agregarAlternativa(alternativa);
            }

            cuestionario.agregarPregunta(pregunta);
        }
    }

    private void validarSolicitud(CuestionarioRequestDTO solicitud) {
        if (solicitud.titulo() == null || solicitud.titulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título es obligatorio");
        }
        if (solicitud.moduloId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El módulo es obligatorio");
        }
        if (solicitud.preguntas() == null || solicitud.preguntas().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cuestionario debe tener al menos una pregunta");
        }

        for (PreguntaRequestDTO pregunta : solicitud.preguntas()) {
            if (pregunta == null || pregunta.enunciado() == null || pregunta.enunciado().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El enunciado es obligatorio");
            }
            if (pregunta.alternativas() == null || pregunta.alternativas().size() != 4) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada pregunta debe tener exactamente cuatro alternativas");
            }

            long correctas = pregunta.alternativas().stream()
                    .filter(alternativa -> alternativa != null && Boolean.TRUE.equals(alternativa.correcta()))
                    .count();
            boolean alternativaInvalida = pregunta.alternativas().stream()
                    .anyMatch(alternativa -> alternativa == null
                            || alternativa.texto() == null
                            || alternativa.texto().isBlank()
                            || alternativa.correcta() == null);

            if (alternativaInvalida) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada alternativa debe tener texto e indicar si es correcta");
            }
            if (correctas != 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada pregunta debe tener exactamente una alternativa correcta");
            }
        }
    }

    private Modulo buscarModulo(Long moduloId) {
        return moduloRepository.findById(moduloId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Módulo no encontrado"));
    }

    private CuestionarioResponseDTO convertirRespuesta(Cuestionario cuestionario) {
        List<PreguntaResponseDTO> preguntas = cuestionario.getPreguntas().stream()
                .map(pregunta -> new PreguntaResponseDTO(
                        pregunta.getId(),
                        pregunta.getEnunciado(),
                        pregunta.getAlternativas().stream()
                                .map(alternativa -> new AlternativaResponseDTO(
                                        alternativa.getId(),
                                        alternativa.getTexto(),
                                        alternativa.isCorrecta()))
                                .toList()))
                .toList();

        return new CuestionarioResponseDTO(
                cuestionario.getId(),
                cuestionario.getTitulo(),
                cuestionario.getDescripcion(),
                cuestionario.getModulo().getId(),
                preguntas);
    }
}
