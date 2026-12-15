package cl.duoc.esfocar_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/registro",
                                "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/modulos", "/api/modulos/**")
                        .hasAnyRole("PROFESOR", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/cuestionarios", "/api/cuestionarios/**")
                        .hasAnyRole("PROFESOR", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/resultados/cuestionario/**")
                        .hasRole("PROFESOR")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/resultados/usuario/**",
                                "/api/resultados/*")
                        .hasAnyRole("PROFESOR", "ESTUDIANTE")
                        .requestMatchers(HttpMethod.POST, "/api/intentos")
                        .hasAnyRole("PROFESOR", "ESTUDIANTE")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/modulos",
                                "/api/modulos/**",
                                "/api/cuestionarios",
                                "/api/cuestionarios/**")
                        .hasRole("PROFESOR")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/modulos",
                                "/api/modulos/**",
                                "/api/cuestionarios",
                                "/api/cuestionarios/**")
                        .hasRole("PROFESOR")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/modulos",
                                "/api/modulos/**",
                                "/api/cuestionarios",
                                "/api/cuestionarios/**")
                        .hasRole("PROFESOR")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
