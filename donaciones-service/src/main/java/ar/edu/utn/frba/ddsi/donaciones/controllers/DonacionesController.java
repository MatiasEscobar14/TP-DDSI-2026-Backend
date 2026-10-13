package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donaciones")
@RequiredArgsConstructor
public class DonacionesController {

    private final IDonacionService service;

    @GetMapping
    public List<DonacionDTO> obtener(@ModelAttribute DonacionFiltroDTO filtro) {
        return service.obtener(filtro);
    }

    @GetMapping("/{id}")
    public DonacionDTO obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('REGISTRAR_DONACIONES_EN_DEPOSITO')")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroDonacionDTO crear(@Valid @RequestBody DonacionCreateDTO dto) {
        return service.crear(dto, List.of());
    }

    // Alta con fotos: "donacion" lleva el mismo JSON y cada bien referencia su foto en "fotos" por indiceFoto
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('REGISTRAR_DONACIONES_EN_DEPOSITO')")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroDonacionDTO crearConFotos(@Valid @RequestPart("donacion") DonacionCreateDTO dto,
                                             @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {
        return service.crear(dto, fotos != null ? fotos : List.of());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DonacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody DonacionUpdateDTO dto) {
        return service.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('ACTUALIZAR_ESTADO_DONACIONES')")
    public DonacionDTO cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoDonacionDTO dto) {
        return service.cambiarEstado(id, dto);
    }

}