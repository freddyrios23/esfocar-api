
package cl.duoc.esfocar_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.repository.ModuloRepository;

// Creo este servicio para manejar la lógica de los módulos.
@Service
public class ModuloService {

    private final ModuloRepository moduloRepository;

    // Recibo el repositorio mediante inyección de dependencias.
    public ModuloService(ModuloRepository moduloRepository) {
        this.moduloRepository = moduloRepository;
    }

    // Obtengo todos los módulos registrados.
    public List<Modulo> listar() {
        return moduloRepository.findAll();
    }

    // Busco un módulo por su identificador.
    public Modulo buscarPorId(Long id) {
        return moduloRepository.findById(id).orElse(null);
    }

    // Guardo un nuevo módulo.
    public Modulo guardar(Modulo modulo) {
        return moduloRepository.save(modulo);
    }

    // Actualizo el nombre de un módulo existente.
    public Modulo actualizar(Long id, Modulo datos) {
        Modulo modulo = buscarPorId(id);

        if (modulo == null) {
            return null;
        }

        modulo.setNombre(datos.getNombre());

        return moduloRepository.save(modulo);
    }

    // Elimino un módulo utilizando su ID.
    public boolean eliminar(Long id) {
        if (!moduloRepository.existsById(id)) {
            return false;
        }

        moduloRepository.deleteById(id);
        return true;
    }
}
