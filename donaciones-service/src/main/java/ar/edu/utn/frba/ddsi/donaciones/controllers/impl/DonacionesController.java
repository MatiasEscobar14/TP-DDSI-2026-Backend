package ar.edu.utn.frba.ddsi.donaciones.controllers.impl;

import ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces.IDonacionesController;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donaciones")
@RequiredArgsConstructor
public class DonacionesController
    implements IDonacionesController {

    private final IDonacionService service;

    @Override
    @GetMapping
    public List<DonacionDTO> obtenerTodas() {
        return service.obtenerTodas();
    }

    @Override
    @GetMapping("/{id}")
    public DonacionDTO obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionDTO crear(@Valid @RequestBody DonacionCreateDTO dto) {
        return service.crear(dto);
    }

    @Override
    @PatchMapping("/{id}")
    public DonacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody DonacionUpdateDTO dto) {
        return service.actualizar(id, dto);
    }

    @Override
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @PatchMapping("/{id}/estado")
    public DonacionDTO cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoDonacionDTO dto) {
        return service.cambiarEstado(id, dto);
    }

}