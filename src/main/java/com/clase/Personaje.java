package com.clase;

public abstract class Personaje extends Elemento{
    protected String nombre;
    protected int puntosDeVida;

    public Personaje(String nombre, Escenario escenario, Posicion posicion) {
        super(posicion, escenario);
        this.nombre = nombre;
        this.puntosDeVida = 100;
    }

    public String getNombre() {
        return nombre;
    }
}
