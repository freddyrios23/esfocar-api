
package cl.duoc.esfocar_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.esfocar_api.model.Modulo;

// Utilizo JpaRepository para realizar las operaciones
// de acceso a la base de datos sin escribir SQL manualmente.
@Repository
public interface ModuloRepository extends JpaRepository<Modulo, Long> {

}
