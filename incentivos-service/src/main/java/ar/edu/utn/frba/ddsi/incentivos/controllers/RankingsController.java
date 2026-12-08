package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService;
import ar.edu.utn.frba.ddsi.incentivos.models.analitica.Periodo;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import java.util.Map;

@RestController
@RequestMapping("/api/incentivos/rankings")
@RequiredArgsConstructor
public class RankingsController {
    private final RankingService rankings;

    @GetMapping("/actual")
    public RankingResponse actual() { return RankingResponse.de(rankings.calcularActual(), true); }

    @GetMapping("/{anio}/{mes}")
    public RankingResponse consultar(@PathVariable int anio, @PathVariable int mes) {
        return rankings.consultar(new Periodo(anio, mes));
    }

    @GetMapping
    public Page<RankingResumenResponse> historial(@RequestParam(defaultValue = "0") int pagina,
                                                  @RequestParam(defaultValue = "12") int cantidad) {
        return rankings.historial(pagina, cantidad);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RankingResponse generar(@RequestParam int anio, @RequestParam int mes) {
        return rankings.generar(new Periodo(anio, mes));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> parametrosInvalidos(IllegalArgumentException ex) {
        return Map.of("error", ex.getMessage());
    }
}
