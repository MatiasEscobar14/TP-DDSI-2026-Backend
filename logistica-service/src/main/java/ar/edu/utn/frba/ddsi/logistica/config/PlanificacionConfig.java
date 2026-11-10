package ar.edu.utn.frba.ddsi.logistica.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
@EnableScheduling
public class PlanificacionConfig {}
