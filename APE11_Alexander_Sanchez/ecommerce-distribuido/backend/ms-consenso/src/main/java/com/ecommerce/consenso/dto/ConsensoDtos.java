package com.ecommerce.consenso.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Map;

public final class ConsensoDtos {
    private ConsensoDtos() { }

    public record NodosRequest(@Min(4) Integer n) { }
    public record BizantinosRequest(@NotNull List<@NotNull @Positive Integer> ids) { }
    public record RondasRequest(
        @NotNull @Positive Long ordenId,
        @NotNull Double monto,
        @NotNull @Min(1) Integer rondas) { }
    public record ExperimentoRequest(@NotNull @Min(4) Integer n, @NotNull @Min(1) Integer rondas) { }

    public record NodoResponse(int id, String estado, String comportamiento) { }
    public record NodosResponse(int n, List<NodoResponse> nodos, Integer coordinadorId) { }
    public record CoordinadorResponse(Integer coordinadorId) { }
    public record RondaResultado(
        int numero,
        Map<Integer, Map<Integer, String>> votosRecibidos,
        Map<Integer, String> decisionesLocales,
        String decisionFinal,
        boolean consenso,
        List<Integer> inconsistencias,
        boolean cumpleNMayorIgual3FMas1) { }
    public record RondasResponse(
        long ordenId,
        int n,
        int bizantinos,
        boolean cumpleNMayorIgual3FMas1,
        List<RondaResultado> rondas) { }
    public record ResumenExperimento(
        int bizantinos,
        int rondasConConsenso,
        double porcentajeConsenso,
        boolean cumpleNMayorIgual3FMas1) { }
    public record ExperimentoResponse(int n, int rondas, List<ResumenExperimento> resumen) { }
    public record ErrorResponse(String error) { }
}
