package ar.edu.utn.frba.ddsi.donaciones.config;

import ar.edu.utn.frba.ddsi.donaciones.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.ddsi.donaciones.utils.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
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

/**
 * Valida el access token de autenticacion-service. Los permisos de cada operacion se declaran
 * con @PreAuthorize en los controllers.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, JwtUtil jwtUtil) throws Exception {
    httpSecurity
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(autorizaciones -> autorizaciones
            .requestMatchers(HttpMethod.GET,
                "/donaciones-service/donaciones",
                "/donaciones-service/donaciones/*",
                "/donaciones-service/estadisticas",
                "/donaciones-service/categorias/**",
                "/donaciones-service/subcategorias/**",
                "/donaciones-service/images/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/donaciones-service/registro-donaciones/*").permitAll()
            .requestMatchers(HttpMethod.POST,
                "/donaciones-service/personas-humanas",
                "/donaciones-service/personas-juridicas",
                "/donaciones-service/entidades-beneficiarias").permitAll()
            .requestMatchers("/error").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(excepciones -> excepciones
            .authenticationEntryPoint((request, response, ex) ->
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Se requiere autenticación")))
        .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

    return httpSecurity.build();
  }
}
