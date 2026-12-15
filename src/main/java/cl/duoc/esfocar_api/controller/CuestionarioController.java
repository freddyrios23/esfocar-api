package cl.duoc.esfocar_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.esfocar_api.service.CuestionarioService;
import cl.duoc.esfocar_api.web.dto.CuestionarioRequestDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResolverDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResponseDTO;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
public class CuestionarioController {

    private final CuestionarioService cuestionarioService;

    public CuestionarioController(CuestionarioService cuestionarioService) {
        this.cuestionarioService = cuestionarioService;
    }

    @GetMapping("/api/cuestionarios")
    public List<CuestionarioResolverDTO> listar() {
        return cuestionarioService.listar();
    }

    @GetMapping("/api/cuestionarios/{id}")
    public CuestionarioResolverDTO buscarPorId(@PathVariable Long id) {
        return cuestionarioService.buscarPorId(id);
    }

    @GetMapping("/api/cuestionarios/{id}/resolver")
    public CuestionarioResolverDTO buscarParaResolver(@PathVariable Long id) {
        return cuestionarioService.buscarParaResolver(id);
    }

    @GetMapping("/api/modulos/{moduloId}/cuestionarios")
    public List<CuestionarioResolverDTO> listarPorModulo(@PathVariable Long moduloId) {
        return cuestionarioService.listarPorModulo(moduloId);
    }

    @PostMapping("/api/cuestionarios")
    public ResponseEntity<CuestionarioResponseDTO> crear(
            @AuthenticationPrincipal UserDetails usuarioAutenticado,
            @Valid @RequestBody CuestionarioRequestDTO solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cuestionarioService.crear(
                        solicitud,
                        usuarioAutenticado.getUsername()));
    }

    @PutMapping("/api/cuestionarios/{id}")
    public CuestionarioResponseDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuestionarioRequestDTO solicitud) {
        return cuestionarioService.actualizar(id, solicitud);
    }

    @DeleteMapping("/api/cuestionarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cuestionarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
