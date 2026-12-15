package com.ecommerce.consenso.service;

public class Nodo {
    private final int id;
    private boolean activo = true;
    private ComportamientoNodo comportamiento;

    Nodo(int id, ComportamientoNodo comportamiento) {
        this.id = id;
        this.comportamiento = comportamiento;
    }

    public int getId() {
        return id;
    }

    public boolean isActivo() {
        return activo;
    }

    public void caer() {
        activo = false;
    }

    public ComportamientoNodo getComportamiento() {
        return comportamiento;
    }

    public void setComportamiento(ComportamientoNodo comportamiento) {
        this.comportamiento = comportamiento;
    }

    public boolean esBizantino() {
        return "BIZANTINO".equals(comportamiento.nombre());
    }
}
