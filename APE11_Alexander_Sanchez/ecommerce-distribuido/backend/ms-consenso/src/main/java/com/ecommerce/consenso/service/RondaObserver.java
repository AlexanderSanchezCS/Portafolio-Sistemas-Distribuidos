package com.ecommerce.consenso.service;

import com.ecommerce.consenso.dto.ConsensoDtos.RondaResultado;

// Observer: permite registrar una ronda sin acoplar los observadores al servicio.
public interface RondaObserver {
    void observar(RondaResultado resultado, int bizantinos, boolean experimento);
}
