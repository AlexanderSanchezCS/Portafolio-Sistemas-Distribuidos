package com.ecommerce.consenso.controller;

import com.ecommerce.consenso.dto.ConsensoDtos.*;
import com.ecommerce.consenso.service.ConsensoService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/consenso")
public class ConsensoController {
    private final ConsensoService servicio;

    public ConsensoController(ConsensoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/nodos")
    public NodosResponse crearNodos(@Valid @RequestBody NodosRequest request) {
        return servicio.crearNodos(request.n() == null ? 4 : request.n());
    }

    @GetMapping("/coordinador")
    public CoordinadorResponse obtenerCoordinador() {
        return servicio.obtenerCoordinador();
    }

    @PostMapping("/nodos/{id}/caer")
    public NodosResponse caer(@PathVariable int id) {
        return servicio.caer(id);
    }

    @PostMapping("/bizantinos")
    public NodosResponse marcarBizantinos(@Valid @RequestBody BizantinosRequest request) {
        return servicio.marcarBizantinos(request.ids());
    }

    @PostMapping("/rondas")
    public RondasResponse rondas(@Valid @RequestBody RondasRequest request) {
        return servicio.ejecutarRondas(request);
    }

    @PostMapping("/experimento")
    public ExperimentoResponse experimento(@Valid @RequestBody ExperimentoRequest request) {
        return servicio.ejecutarExperimento(request);
    }

    @GetMapping(value = "/experimento/grafico", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> grafico() throws IOException {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(servicio.generarGrafico());
    }
}
