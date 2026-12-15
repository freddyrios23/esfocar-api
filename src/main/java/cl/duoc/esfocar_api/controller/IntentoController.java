package cl.duoc.esfocar_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.esfocar_api.service.IntentoService;
import cl.duoc.esfocar_api.web.dto.IntentoDetalleDTO;
import cl.duoc.esfocar_api.web.dto.IntentoRequestDTO;
import cl.duoc.esfocar_api.web.dto.ResultadoIntentoDTO;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
public class IntentoController {

    private final IntentoService intentoService;

    public IntentoController(IntentoService intentoService) {
        this.intentoService = intentoService;
    }

    @PostMapping("/api/intentos")
    public ResponseEntity<ResultadoIntentoDTO> registrar(
            @AuthenticationPrincipal UserDetails usuarioAutenticado,
            @Valid @RequestBody IntentoRequestDTO solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(intentoService.registrar(
                        solicitud,
                        usuarioAutenticado.getUsername()));
    }

    @GetMapping("/api/resultados/usuario/{usuarioId}")
    public List<ResultadoIntentoDTO> historial(
            @PathVariable Long usuarioId,
            @AuthenticationPrincipal UserDetails usuarioAutenticado) {
        return intentoService.historialPorUsuario(
                usuarioId,
                usuarioAutenticado.getUsername());
    }

    @GetMapping("/api/resultados/{intentoId}")
    public IntentoDetalleDTO detalle(
            @PathVariable Long intentoId,
            @AuthenticationPrincipal UserDetails usuarioAutenticado) {
        return intentoService.buscarDetalle(
                intentoId,
                usuarioAutenticado.getUsername());
    }

    @GetMapping("/api/resultados/cuestionario/{cuestionarioId}")
    public List<ResultadoIntentoDTO> resultadosPorCuestionario(
            @PathVariable Long cuestionarioId,
            @AuthenticationPrincipal UserDetails usuarioAutenticado) {
        return intentoService.resultadosPorCuestionario(
                cuestionarioId,
                usuarioAutenticado.getUsername());
    }
}
