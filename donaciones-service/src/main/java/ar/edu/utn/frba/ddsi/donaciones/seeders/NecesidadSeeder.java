package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

import static ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.ENTREGADA;

@Component
@RequiredArgsConstructor
public class NecesidadSeeder {

  static final String SILLAS_APOYO_ESCOLAR = "Sillas para el salón de apoyo escolar";
  static final String MESA_COCINA = "Mesa para la cocina del comedor";
  static final String ARROZ_ALMUERZO = "Arroz para el almuerzo";

  private final INecesidadRepository necesidadRepository;
  private final IDonacionRepository donacionRepository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;
  private final IPersonaHumanaRepository personaHumanaRepository;

  public void seed() {
    EntidadBeneficiaria comedor = entidadRepository.findByUsuarioId(UsuariosSeeder.COMEDOR_LOS_PIBES)
        .stream().findFirst().orElse(null);
    PersonaHumana juan = personaHumanaRepository.findByUsuarioId(UsuariosSeeder.JUAN_PEREZ)
        .stream().findFirst().orElse(null);

    if (comedor == null || juan == null) return;

    SubCategoria sillas = subCategoria(SubCategoriaSeeder.SILLAS);
    SubCategoria mesas = subCategoria(SubCategoriaSeeder.MESAS);
    SubCategoria arroz = subCategoria(SubCategoriaSeeder.ARROZ);

    // EXTRAORDINARIA CON ENTREGA PARCIAL: 6 de 30
    if (noExiste(comedor, SILLAS_APOYO_ESCOLAR)) {
      Necesidad necesidad = necesidad(comedor, sillas, SILLAS_APOYO_ESCOLAR, TipoNecesidad.EXTRAORDINARIA, null, 30);
      necesidad.registrarCantidadSatisfecha(6);
      necesidadRepository.save(necesidad);

      donacionRepository.save(DonacionSeeder.donacion("Sillas de madera para el salón de apoyo escolar", sillas, juan,
          comedor, 12, ENTREGADA, "Recibidas por la coordinadora del comedor",
          DonacionSeeder.bien("Sillas de madera", Unidad.UNIDAD, 6, true, null, sillas)));
    }

    // EXTRAORDINARIA SATISFECHA: no vuelve a demandar bienes
    if (noExiste(comedor, MESA_COCINA)) {
      Necesidad necesidad = necesidad(comedor, mesas, MESA_COCINA, TipoNecesidad.EXTRAORDINARIA, null, 1);
      necesidad.registrarCantidadSatisfecha(1);
      necesidadRepository.save(necesidad);

      donacionRepository.save(DonacionSeeder.donacion("Mesa de cocina", mesas, juan,
          comedor, 15, ENTREGADA, "Recibida por la coordinadora del comedor",
          DonacionSeeder.bien("Mesa de cocina de 6 personas", Unidad.UNIDAD, 1, false, null, mesas)));
    }

    // RECURRENTE CUBIERTA CON EL PERIODO VENCIDO: al reiniciar periodos vuelve a demandar 50
    if (noExiste(comedor, ARROZ_ALMUERZO)) {
      Necesidad necesidad = necesidad(comedor, arroz, ARROZ_ALMUERZO, TipoNecesidad.RECURRENTE, 7, 50);
      necesidad.setFechaInicioPeriodo(LocalDate.now().minusDays(7));
      necesidad.registrarCantidadSatisfecha(50);
      necesidadRepository.save(necesidad);

      donacionRepository.save(DonacionSeeder.donacion("Arroz para el almuerzo de la semana", arroz, juan,
          comedor, 6, ENTREGADA, "Recibido por la coordinadora del comedor",
          DonacionSeeder.bien("Paquetes de arroz 1 kg", Unidad.UNIDAD, 50, false, LocalDate.now().plusMonths(10), arroz)));
    }
  }

  private boolean noExiste(EntidadBeneficiaria entidad, String descripcion) {
    return !necesidadRepository.existsByEntidadBeneficiariaIdAndDescripcion(entidad.getId(), descripcion);
  }

  private SubCategoria subCategoria(String nombre) {
    return subCategoriaRepository.findByNombre(nombre).orElseThrow();
  }

  private Necesidad necesidad(EntidadBeneficiaria entidad, SubCategoria subCategoria, String descripcion,
                              TipoNecesidad tipo, Integer frecuenciaEnDias, int cantidadRequerida) {
    Necesidad necesidad = new Necesidad();
    necesidad.setEntidadBeneficiaria(entidad);
    necesidad.setSubCategoria(subCategoria);
    necesidad.setDescripcion(descripcion);
    necesidad.setTipoNecesidad(tipo);
    necesidad.setFrecuenciaEnDias(frecuenciaEnDias);
    necesidad.setCantidadRequerida(cantidadRequerida);
    return necesidad;
  }
}
