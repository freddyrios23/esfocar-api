package cl.duoc.esfocar_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.esfocar_api.model.Cuestionario;

@Repository
public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {

    @Override
    @EntityGraph(attributePaths = {"preguntas", "preguntas.alternativas", "profesor"})
    List<Cuestionario> findAll();

    @Override
    @EntityGraph(attributePaths = {"preguntas", "preguntas.alternativas", "profesor"})
    Optional<Cuestionario> findById(Long id);

    @EntityGraph(attributePaths = {"preguntas", "preguntas.alternativas", "profesor"})
    List<Cuestionario> findAllByModulo_Id(Long moduloId);
}
