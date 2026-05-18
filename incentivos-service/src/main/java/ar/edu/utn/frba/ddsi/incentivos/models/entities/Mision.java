import java.util.Date;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class Mision {
    private String nombre;
    private Date fechaOtorgamiento;
    private String descripcion;
    private Integer puntosOtorgados;
}
