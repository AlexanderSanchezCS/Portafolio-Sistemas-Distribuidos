package com.ecommerce.consenso.service;

import org.springframework.stereotype.Component;

@Component
public class ComportamientoBizantino implements ComportamientoNodo {
    @Override
    public String votar(double monto, int idDestinatario) {
        return idDestinatario % 2 == 0 ? "SI" : "NO";
    }

    @Override
    public String nombre() {
        return "BIZANTINO";
    }
}
