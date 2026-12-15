package cl.duoc.esfocar_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.esfocar_api.model.Alternativa;

@Repository
public interface AlternativaRepository extends JpaRepository<Alternativa, Long> {
}
