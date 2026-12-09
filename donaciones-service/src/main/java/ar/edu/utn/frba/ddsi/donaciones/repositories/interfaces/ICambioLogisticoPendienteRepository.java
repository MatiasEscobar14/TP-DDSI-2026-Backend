package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;
import ar.edu.utn.frba.ddsi.donaciones.events.CambioLogisticoPendiente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ICambioLogisticoPendienteRepository extends JpaRepository<CambioLogisticoPendiente, UUID> {}
