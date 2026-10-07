package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donaciones")
@RequiredArgsConstructor
public class DonacionesController {

    private final IDonacionService service;

    @GetMapping
    public List<DonacionDTO> obtener(
            @RequestParam(required = false) EstadoDonacion estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) Integer limite) {
        return service.obtener(estado, desde, limite);
    }

    @GetMapping("/{id}")
    public DonacionDTO obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroDonacionDTO crear(@Valid @RequestBody DonacionCreateDTO dto) {
        return service.crear(dto);
    }

    @PatchMapping("/{id}")
    public DonacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody DonacionUpdateDTO dto) {
        return service.actualizar(id, dto);
    }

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