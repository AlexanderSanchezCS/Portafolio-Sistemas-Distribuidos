package com.ecommerce.consenso.service;

import com.ecommerce.consenso.dto.ConsensoDtos.RondaResultado;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ResultadosObserver implements RondaObserver {
    private final Map<Integer, long[]> acumulados = new LinkedHashMap<>();

    @Override
    public synchronized void observar(RondaResultado resultado, int bizantinos, boolean experimento) {
        if (!experimento) {
            return;
        }
        long[] conteo = acumulados.computeIfAbsent(bizantinos, ignorado -> new long[2]);
        conteo[0]++;
        if (resultado.consenso()) {
            conteo[1]++;
        }
    }

    public synchronized Map<Integer, Double> porcentajesAcumulados() {
        Map<Integer, Double> porcentajes = new LinkedHashMap<>();
        for (int bizantinos = 0; bizantinos <= 2; bizantinos++) {
            long[] conteo = acumulados.get(bizantinos);
            porcentajes.put(bizantinos, conteo == null || conteo[0] == 0
                ? 0.0 : conteo[1] * 100.0 / conteo[0]);
        }
        return porcentajes;
    }
}
