package com.ecommerce.consenso.service;

import com.ecommerce.consenso.dto.ConsensoDtos.RondaResultado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LoggerRondaObserver implements RondaObserver {
    private static final Logger log = LoggerFactory.getLogger(LoggerRondaObserver.class);

    @Override
    public void observar(RondaResultado resultado, int bizantinos, boolean experimento) {
        for (Map.Entry<Integer, Map<Integer, String>> nodo : resultado.votosRecibidos().entrySet()) {
            String decision = resultado.decisionesLocales().get(nodo.getKey());
            if (decision == null) {
                continue;
            }
            String recibidos = nodo.getValue().entrySet().stream()
                .map(voto -> voto.getKey() + ":" + voto.getValue())
                .collect(Collectors.joining(", ", "{", "}"));
            log.info("[RONDA {}] Nodo {} recibió: {} -> decisión local: {}",
                resultado.numero(), nodo.getKey(), recibidos, decision);
        }
    }
}
