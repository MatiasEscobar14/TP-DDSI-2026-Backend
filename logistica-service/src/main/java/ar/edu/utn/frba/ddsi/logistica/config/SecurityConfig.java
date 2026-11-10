package ar.edu.utn.frba.ddsi.logistica.config;

import ar.edu.utn.frba.ddsi.logistica.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.ddsi.common.utils.JwtUtil; // ¡Importado desde la common-lib!
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, JwtUtil jwtUtil) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizaciones -> {
                    autorizaciones.requestMatchers("/error").permitAll();
                    autorizaciones.requestMatchers(org.springframework.http.HttpMethod.POST, "/api/logistica/callback").permitAll();
                    autorizaciones.anyRequest().authenticated(); // Exige token para todo
                })
                .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }
}