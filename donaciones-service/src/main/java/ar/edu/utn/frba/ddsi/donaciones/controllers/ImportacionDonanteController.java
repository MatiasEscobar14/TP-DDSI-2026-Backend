package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IImportacionDonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/donaciones-service/donantes")
@RequiredArgsConstructor
public class ImportacionDonanteController {

    private final IImportacionDonanteService importacionDonanteService;

    @PostMapping(value = "/importacion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('IMPORTAR_DONANTES_CSV')")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void importarDonantesDesdeCsv(@RequestParam("archivo") MultipartFile archivoCsv) {
        if (archivoCsv == null || archivoCsv.isEmpty()) {
            throw new BusinessException("El archivo CSV es obligatorio");
        }

        try {
            byte[] contenidoArchivo = archivoCsv.getBytes();
            importacionDonanteService.importarDonantes(new ByteArrayInputStream(contenidoArchivo));
        } catch (IOException excepcionLectura) {
            throw new BusinessException("No se pudo leer el archivo CSV");
        }
    }
}
