
package cl.duoc.esfocar_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.service.ModuloService;

// Creo este controlador para recibir las peticiones HTTP
// que llegan desde Postman o desde nuestra app Android.
@RestController
@RequestMapping("/api/modulos")
@CrossOrigin(origins = "*")
public class ModuloController {

    private final ModuloService moduloService;

    // Conecto el controlador con el servicio.
    public ModuloController(ModuloService moduloService) {
        this.moduloService = moduloService;
    }

    // Muestro todos los módulos registrados.
    @GetMapping
    public List<Modulo> listar() {
        return moduloService.listar();
    }

    // Busco un módulo por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Modulo> buscar(@PathVariable Long id) {
        Modulo modulo = moduloService.buscarPorId(id);

        if (modulo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(modulo);
    }

    // Registro un nuevo módulo.
    @PostMapping
    public ResponseEntity<Modulo> guardar(@Valid @RequestBody Modulo modulo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(moduloService.guardar(modulo));
    }

    // Actualizo un módulo existente.
    @PutMapping("/{id}")
    public ResponseEntity<Modulo> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Modulo modulo) {

        Modulo actualizado = moduloService.actualizar(id, modulo);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizado);
    }

    // Elimino un módulo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!moduloService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
