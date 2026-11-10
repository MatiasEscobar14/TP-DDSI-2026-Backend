package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IDonacionService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.util.List;
import java.util.UUID;
import static org.mockito.Mockito.*;

class CambioEstadoDonacionPublicacionTest {
    @Test void todosLosCambiosUsanElPublicadorYLaRoutingKeyExistentes() {
        RabbitTemplate rabbit = mock(RabbitTemplate.class);
        LogisticaEventPublisher publisher = new LogisticaEventPublisher(
                rabbit, "exchange", "inicio", "exitosa", "fallida", "cambio-estado");
        LogisticaEventListener listener = new LogisticaEventListener(publisher, mock(IDonacionService.class));
        for (String estado : List.of("LISTA_PARA_ENTREGAR", "EN_TRASLADO", "ENTREGADA", "ENTREGA_FALLIDA", "EN_DEPOSITO")) {
            var evento = new CambioEstadoDonacionEvent(UUID.randomUUID(), null, 15L, estado);
            listener.handleCambioEstado(evento);
            verify(rabbit).convertAndSend("exchange", "cambio-estado", evento);
        }
    }
}
