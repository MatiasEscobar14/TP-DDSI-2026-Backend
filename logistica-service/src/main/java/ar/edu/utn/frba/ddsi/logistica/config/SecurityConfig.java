package ar.edu.utn.frba.ddsi.logistica.config;

import ar.edu.utn.frba.ddsi.logistica.filters.DispositivoApiKeyFilter;
import ar.edu.utn.frba.ddsi.logistica.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.ddsi.common.utils.JwtUtil; // ¡Importado desde la common-lib!
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, JwtUtil jwtUtil,
                                                   @Value("${app.dispositivos.api-key}") String apiKeyDispositivos) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizaciones -> {
                    autorizaciones.requestMatchers("/error", "/actuator/health", "/actuator/health/**").permitAll();
                    autorizaciones.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll();
                    autorizaciones.requestMatchers("/api/logistica/callback").permitAll();
                    // Simulador del GPS servido desde static/: mismo origen que la API, sin CORS.
                    autorizaciones.requestMatchers(HttpMethod.GET, "/simulador-gps.html").permitAll();
                    // Reportes de los dispositivos GPS: los autentica DispositivoApiKeyFilter (header X-Device-Key), no JWT.
                    autorizaciones.requestMatchers(HttpMethod.POST, "/api/logistica/*/ubicacion").permitAll();
                    // Handshake SockJS/STOMP del seguimiento en vivo: el navegador no puede mandar el JWT en el header.
                    autorizaciones.requestMatchers("/ws/**").permitAll();
                    autorizaciones.requestMatchers("/graphql", "/graphiql", "/graphiql/**").permitAll();
                    // Recepciones confirmadas y sus fotos: se muestran en el listado público de donaciones.
                    autorizaciones.requestMatchers(HttpMethod.GET, "/logistica-service/recepciones", "/logistica-service/recepciones/*/fotos/*").permitAll();
                    autorizaciones.anyRequest().authenticated();
                })
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint((request, response, ex) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Se requiere autenticación")))
                .addFilterBefore(new DispositivoApiKeyFilter(apiKeyDispositivos), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
