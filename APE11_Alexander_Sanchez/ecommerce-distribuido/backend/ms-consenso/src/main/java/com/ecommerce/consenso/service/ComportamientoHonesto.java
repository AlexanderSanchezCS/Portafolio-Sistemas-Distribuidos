package com.ecommerce.consenso.service;

import org.springframework.stereotype.Component;

@Component
public class ComportamientoHonesto implements ComportamientoNodo {
    @Override
    public String votar(double monto, int idDestinatario) {
        return monto > 0 && monto <= 5000 ? "SI" : "NO";
    }

    @Override
    public String nombre() {
        return "HONESTO";
    }
}
