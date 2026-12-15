package com.ecommerce.consenso.service;

import com.ecommerce.consenso.dto.ConsensoDtos.RondasRequest;
import com.ecommerce.consenso.dto.ConsensoDtos.RondasResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsensoServiceTest {
    private ConsensoService nuevoServicio() {
        ComportamientoHonesto honesto = new ComportamientoHonesto();
        ComportamientoBizantino bizantino = new ComportamientoBizantino();
        ResultadosObserver resultados = new ResultadosObserver();
        return new ConsensoService(
            new NodoFactory(honesto, bizantino),
            List.of(new LoggerRondaObserver(), resultados),
            resultados);
    }

    @Test
    void honestosConsientenUnaOrdenValidaYCumplenElUmbralBft() {
        ConsensoService servicio = nuevoServicio();
        servicio.crearNodos(4);
        servicio.marcarBizantinos(List.of());

        RondasResponse respuesta = servicio.ejecutarRondas(new RondasRequest(101L, 250.0, 1));

        assertTrue(respuesta.rondas().getFirst().consenso());
        assertEquals("SI", respuesta.rondas().getFirst().decisionFinal());
        assertTrue(respuesta.cumpleNMayorIgual3FMas1());
    }

    @Test
    void dosBizantinosPuedenProducirInconsistenciaYNoCumplenUmbral() {
        ConsensoService servicio = nuevoServicio();
        servicio.crearNodos(4);
        servicio.marcarBizantinos(List.of(1, 2));

        RondasResponse respuesta = servicio.ejecutarRondas(new RondasRequest(101L, 250.0, 1));

        assertFalse(respuesta.rondas().getFirst().consenso());
        assertEquals("SIN CONSENSO", respuesta.rondas().getFirst().decisionFinal());
        assertFalse(respuesta.cumpleNMayorIgual3FMas1());
        assertEquals("INDECISO", respuesta.rondas().getFirst().decisionesLocales().get(3));
    }
}
