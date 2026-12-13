package cl.duoc.veterinaria.clinica.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http, FiltroJwt filtroJwt) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) 
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/api/estado", "/error").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        
                        .requestMatchers(HttpMethod.GET, "/api/servicios", "/api/servicios/**").permitAll()
                        .requestMatchers("/api/servicios", "/api/servicios/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/categorias", "/api/categorias/**").permitAll()
                        .requestMatchers("/api/categorias", "/api/categorias/**").hasRole("ADMIN")
                        
                        .requestMatchers(HttpMethod.GET, "/api/citas", "/api/citas/criticos").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers(HttpMethod.PUT, "/api/citas/*").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers("/api/citas/*/confirmar", "/api/citas/*/rechazar", "/api/citas/*/reprogramar")
                        .hasAnyRole("ADMIN", "RECEPCIONISTA")

                        .requestMatchers(HttpMethod.GET, "/api/mascotas", "/api/mascotas/duenos").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers(HttpMethod.POST, "/api/mascotas/*/atenciones").hasAnyRole("ADMIN", "RECEPCIONISTA")

                        .requestMatchers("/api/reportes", "/api/reportes/**").hasRole("ADMIN")

                        .anyRequest().authenticated())
                .exceptionHandling(manejo -> manejo
                        .authenticationEntryPoint((solicitud, respuesta, excepcion) -> RespuestaErrorJson.escribir(respuesta, 401,
                                "Unauthorized", "Debes iniciar sesión o tu sesión venció"))
                        .accessDeniedHandler((solicitud, respuesta, excepcion) -> RespuestaErrorJson.escribir(respuesta, 403,
                                "Forbidden", "No tienes permiso para esta acción")))
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origenes-permitidos}") String origenes) {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(Arrays.stream(origenes.split(",")).map(String::trim).toList());
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}
