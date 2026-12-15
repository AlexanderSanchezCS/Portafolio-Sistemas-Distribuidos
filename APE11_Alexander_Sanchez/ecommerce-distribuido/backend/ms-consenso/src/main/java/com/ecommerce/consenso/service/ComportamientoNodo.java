package com.ecommerce.consenso.service;

// Strategy: cada comportamiento decide el voto que un nodo envía a un destinatario.
public interface ComportamientoNodo {
    String votar(double monto, int idDestinatario);

    String nombre();
}
