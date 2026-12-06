package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaFiltroDTO;
import ar.edu.utn.frba.ddsi.logistica.services.impl.EntregaConsultaGraphQlService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class EntregaGraphQlController {

    private final EntregaConsultaGraphQlService entregaConsultaGraphQlService;

    @QueryMapping
    public List<EntregaFiltroDTO> entregas(
            @Argument String estado,
            @Argument String patenteCamion,
            @Argument String rutaId) {
        return entregaConsultaGraphQlService.buscarEntregas(estado, patenteCamion, rutaId);
    }
}