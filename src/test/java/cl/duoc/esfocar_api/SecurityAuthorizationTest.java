package cl.duoc.esfocar_api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import cl.duoc.esfocar_api.controller.AuthController;
import cl.duoc.esfocar_api.controller.CuestionarioController;
import cl.duoc.esfocar_api.controller.IntentoController;
import cl.duoc.esfocar_api.controller.ModuloController;
import cl.duoc.esfocar_api.controller.UsuarioController;
import cl.duoc.esfocar_api.model.Modulo;
import cl.duoc.esfocar_api.model.Rol;
import cl.duoc.esfocar_api.model.Usuario;
import cl.duoc.esfocar_api.service.AuthService;
import cl.duoc.esfocar_api.service.CuestionarioService;
import cl.duoc.esfocar_api.service.IntentoService;
import cl.duoc.esfocar_api.service.ModuloService;
import cl.duoc.esfocar_api.service.UsuarioService;
import cl.duoc.esfocar_api.web.dto.AlternativaResolverDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResolverDTO;
import cl.duoc.esfocar_api.web.dto.CuestionarioResponseDTO;
import cl.duoc.esfocar_api.web.dto.LoginResponseDTO;
import cl.duoc.esfocar_api.web.dto.PreguntaResolverDTO;
import cl.duoc.esfocar_api.web.dto.IntentoDetalleDTO;
import cl.duoc.esfocar_api.web.dto.ResultadoIntentoDTO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.esfocar_api.config.PasswordConfig;
import cl.duoc.esfocar_api.config.SecurityConfig;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        UsuarioController.class,
        ModuloController.class,
        CuestionarioController.class,
        IntentoController.class
})
@Import({SecurityConfig.class, PasswordConfig.class, SecurityAuthorizationTest.TestUsers.class})
class SecurityAuthorizationTest {

    @TestConfiguration
    static class TestUsers {

        @Bean
        UserDetailsService testUserDetailsService(PasswordEncoder passwordEncoder) {
            Map<String, String> contrasenas = Map.of(
                    "profesor@example.com", passwordEncoder.encode("profesor-pass"),
                    "estudiante@example.com", passwordEncoder.encode("estudiante-pass"));

            return correo -> {
                String contrasena = contrasenas.get(correo);
                if (contrasena == null) {
                    throw new UsernameNotFoundException("Usuario no encontrado");
                }
                String rol = correo.startsWith("profesor") ? "PROFESOR" : "ESTUDIANTE";
                return User.withUsername(correo)
                        .password(contrasena)
                        .roles(rol)
                        .build();
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private ModuloService moduloService;

    @MockitoBean
    private CuestionarioService cuestionarioService;

    @MockitoBean
    private IntentoService intentoService;

    @Test
    void modulosSonConsultablesPorAmbosRolesPeroSoloProfesorPuedeCrearlos() throws Exception {
        when(moduloService.listar()).thenReturn(List.of());
        when(moduloService.buscarPorId(1L)).thenReturn(new Modulo());
        when(moduloService.guardar(any(Modulo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(moduloService.actualizar(eq(1L), any(Modulo.class)))
                .thenAnswer(invocation -> invocation.getArgument(1));
        when(moduloService.eliminar(1L)).thenReturn(true);

        mockMvc.perform(get("/api/modulos")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/modulos")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/modulos/1")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/modulos/1")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());

        String moduloJson = "{\"nombre\":\"Modulo nuevo\"}";
        mockMvc.perform(post("/api/modulos")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduloJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/modulos")
                        .with(httpBasic("profesor@example.com", "profesor-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduloJson))
                .andExpect(status().isCreated());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/modulos/1")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduloJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/modulos/1")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/modulos/1")
                        .with(httpBasic("profesor@example.com", "profesor-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduloJson))
                .andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/modulos/1")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isNoContent());
    }

    @Test
    void cuestionariosSePuedenConsultarSinExponerLaRespuestaCorrecta() throws Exception {
        CuestionarioResolverDTO cuestionarioSeguro = new CuestionarioResolverDTO(
                5L,
                "Evaluación",
                null,
                List.of(new PreguntaResolverDTO(
                        9L,
                        "Pregunta",
                        List.of(new AlternativaResolverDTO(11L, "Opción")))));
        when(cuestionarioService.buscarParaResolver(5L)).thenReturn(cuestionarioSeguro);
        when(cuestionarioService.buscarPorId(5L)).thenReturn(cuestionarioSeguro);
        when(cuestionarioService.listar()).thenReturn(List.of(cuestionarioSeguro));
        when(cuestionarioService.listarPorModulo(2L)).thenReturn(List.of(cuestionarioSeguro));

        mockMvc.perform(get("/api/cuestionarios/5/resolver")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preguntas[0].alternativas[0].texto").value("Opción"))
                .andExpect(jsonPath("$.preguntas[0].alternativas[0].correcta").doesNotExist());
        mockMvc.perform(get("/api/cuestionarios/5/resolver")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/cuestionarios")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/cuestionarios/5")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preguntas[0].alternativas[0].correcta").doesNotExist());
        mockMvc.perform(get("/api/cuestionarios/5")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/cuestionarios")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].preguntas[0].alternativas[0].correcta").doesNotExist());
        mockMvc.perform(get("/api/modulos/2/cuestionarios")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].preguntas[0].alternativas[0].correcta").doesNotExist());
    }

    @Test
    void soloProfesorPuedeCrearCuestionarios() throws Exception {
        when(cuestionarioService.crear(any(), eq("profesor@example.com")))
                .thenReturn(new CuestionarioResponseDTO(1L, "Quiz", null, 2L, List.of()));
        when(cuestionarioService.actualizar(eq(1L), any()))
                .thenReturn(new CuestionarioResponseDTO(1L, "Quiz", null, 2L, List.of()));

        String cuestionarioJson = """
                {
                  "titulo": "Quiz",
                  "moduloId": 2,
                  "preguntas": [{
                    "enunciado": "Pregunta",
                    "alternativas": [
                      {"texto": "A", "correcta": true},
                      {"texto": "B", "correcta": false},
                      {"texto": "C", "correcta": false},
                      {"texto": "D", "correcta": false}
                    ]
                  }]
                }
                """;

        mockMvc.perform(post("/api/cuestionarios")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuestionarioJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/cuestionarios")
                        .with(httpBasic("profesor@example.com", "profesor-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuestionarioJson))
                .andExpect(status().isCreated());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/cuestionarios/1")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuestionarioJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/cuestionarios/1")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/cuestionarios/1")
                        .with(httpBasic("profesor@example.com", "profesor-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuestionarioJson))
                .andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/cuestionarios/1")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isNoContent());
    }

    @Test
    void loginPermanecePublicoYAmbosRolesPuedenRegistrarIntentosYConsultarSusResultados()
            throws Exception {
        when(authService.iniciarSesion(any())).thenReturn(
                new LoginResponseDTO(3L, "Estudiante", "estudiante@example.com", Rol.ESTUDIANTE));
        Usuario estudiante = new Usuario();
        estudiante.setId(3L);
        estudiante.setNombre("Estudiante");
        estudiante.setCorreo("estudiante@example.com");
        estudiante.setRol(Rol.ESTUDIANTE);
        when(usuarioService.registrar(any())).thenReturn(estudiante);
        when(intentoService.registrar(any(), eq("estudiante@example.com"))).thenReturn(
                new ResultadoIntentoDTO(
                        7L,
                        3L,
                        5L,
                        "Evaluación",
                        LocalDateTime.now(),
                        1,
                        1,
                        BigDecimal.valueOf(100)));
        when(intentoService.registrar(any(), eq("profesor@example.com"))).thenReturn(
                new ResultadoIntentoDTO(
                        8L,
                        4L,
                        5L,
                        "Evaluación",
                        LocalDateTime.now(),
                        1,
                        1,
                        BigDecimal.valueOf(100)));
        when(intentoService.historialPorUsuario(3L, "estudiante@example.com")).thenReturn(List.of());
        when(intentoService.historialPorUsuario(4L, "profesor@example.com")).thenReturn(List.of());
        when(intentoService.buscarDetalle(7L, "estudiante@example.com")).thenReturn(
                new IntentoDetalleDTO(
                        new ResultadoIntentoDTO(
                                7L,
                                3L,
                                5L,
                                "Evaluación",
                                LocalDateTime.now(),
                                1,
                                1,
                                BigDecimal.valueOf(100)),
                        List.of()));
        when(intentoService.buscarDetalle(8L, "profesor@example.com")).thenReturn(
                new IntentoDetalleDTO(
                        new ResultadoIntentoDTO(
                                8L,
                                4L,
                                5L,
                                "Evaluación",
                                LocalDateTime.now(),
                                1,
                                1,
                                BigDecimal.valueOf(100)),
                        List.of()));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"estudiante@example.com\",\"contrasena\":\"clave\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Estudiante",
                                  "correo": "nuevo@example.com",
                                  "contrasena": "clave-segura"
                                }
                                """))
                .andExpect(status().isCreated());
        String respuestas = """
                {
                  "usuarioId": 3,
                  "cuestionarioId": 5,
                  "respuestas": [{"preguntaId": 9, "alternativaId": 11}]
                }
                """;
        mockMvc.perform(post("/api/intentos")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(respuestas))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/intentos")
                        .with(httpBasic("profesor@example.com", "profesor-pass"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(respuestas.replace("\"usuarioId\": 3", "\"usuarioId\": 4")))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/resultados/usuario/3")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/resultados/usuario/4")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/resultados/7")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/resultados/8")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
    }

    @Test
    void unEstudianteNoPuedeConsultarResultadosDeCuestionarios() throws Exception {
        when(intentoService.resultadosPorCuestionario(5L, "profesor@example.com"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/resultados/cuestionario/5")
                        .with(httpBasic("estudiante@example.com", "estudiante-pass")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/resultados/cuestionario/5")
                        .with(httpBasic("profesor@example.com", "profesor-pass")))
                .andExpect(status().isOk());
    }

    @Test
    void rutasProtegidasRechazanSolicitudesSinCredenciales() throws Exception {
        mockMvc.perform(get("/api/modulos"))
                .andExpect(status().isUnauthorized());
    }
}
