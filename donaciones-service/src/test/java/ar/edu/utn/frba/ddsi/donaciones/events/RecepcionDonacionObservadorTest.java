package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.RecepcionDonacionConfirmada;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.event.TransactionalEventListenerFactory;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RecepcionDonacionObservadorTest {
  @Test
  void registraSoloDespuesDelCommitYNuncaEnRollback() {
    Logger logger = (Logger) LoggerFactory.getLogger(RecepcionDonacionObservador.class);
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    try (var context = new AnnotationConfigApplicationContext()) {
      context.registerBean(TransactionalEventListenerFactory.class);
      context.registerBean(RecepcionDonacionObservador.class);
      context.refresh();
      var dataSource = new DriverManagerDataSource("jdbc:h2:mem:observabilidad", "sa", "");
      var transaction = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
      var evento = new RecepcionDonacionConfirmada(10L, List.of(20L, 21L), 3, 1, UUID.randomUUID());

      transaction.executeWithoutResult(status -> {
        context.publishEvent(evento);
        assertTrue(appender.list.isEmpty(), "No debe anunciar exito antes del commit");
      });
      assertEquals(3, appender.list.size());
      assertTrue(appender.list.getFirst().getFormattedMessage().contains("resultado=confirmada"));
      assertTrue(appender.list.get(1).getFormattedMessage().contains("donacionId=20"));
      assertTrue(appender.list.get(2).getFormattedMessage().contains("donacionId=21"));

      appender.list.clear();
      transaction.executeWithoutResult(status -> {
        context.publishEvent(evento);
        status.setRollbackOnly();
      });
      assertTrue(appender.list.isEmpty(), "Un rollback no debe producir logs de confirmacion");
      context.publishEvent(evento);
      assertTrue(appender.list.isEmpty(), "Sin transaccion no debe anunciar confirmacion");
    } finally {
      logger.detachAppender(appender);
      appender.stop();
    }
  }
}
