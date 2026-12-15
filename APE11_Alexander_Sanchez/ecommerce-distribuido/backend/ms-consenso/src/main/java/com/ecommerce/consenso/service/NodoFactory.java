package com.ecommerce.consenso.service;

import org.springframework.stereotype.Component;

// Factory: centraliza la creación de nodos y la asignación de su estrategia.
@Component
public class NodoFactory {
    private final ComportamientoHonesto honesto;
    private final ComportamientoBizantino bizantino;

    public NodoFactory(ComportamientoHonesto honesto, ComportamientoBizantino bizantino) {
        this.honesto = honesto;
        this.bizantino = bizantino;
    }

    public Nodo crear(int id) {
        return new Nodo(id, honesto);
    }

    public ComportamientoNodo comportamiento(boolean esBizantino) {
        return esBizantino ? bizantino : honesto;
    }
}
