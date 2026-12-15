package cl.duoc.esfocar_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.esfocar_api.model.Intento;

@Repository
public interface IntentoRepository extends JpaRepository<Intento, Long> {

    @EntityGraph(attributePaths = {"usuario", "cuestionario"})
    List<Intento> findAllByUsuario_IdOrderByFechaRealizacionDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "cuestionario"})
    List<Intento> findAllByCuestionario_IdOrderByFechaRealizacionDesc(Long cuestionarioId);

    @EntityGraph(attributePaths = {
            "usuario",
            "cuestionario",
            "cuestionario.profesor",
            "respuestas",
            "respuestas.pregunta",
            "respuestas.alternativaSeleccionada"
    })
    Optional<Intento> findWithRespuestasById(Long id);
}
