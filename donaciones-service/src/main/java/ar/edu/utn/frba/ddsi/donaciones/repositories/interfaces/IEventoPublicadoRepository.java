package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.events.EventoPublicado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IEventoPublicadoRepository extends JpaRepository<EventoPublicado, UUID>{
    java.util.Optional<EventoPublicado> findByEventoId(UUID eventoId);
    java.util.List<EventoPublicado> findTop50ByPendienteTrueOrderByFechaPublicacionAsc();
}
