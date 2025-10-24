package com.clase;

public class Bomba extends Elemento implements Destruible {
    private int radio;

    public Bomba(Escenario e, Posicion p, int r) {
        super(p, e);
        this.radio = r;
    }

    public void explotar(){
        System.out.println("La bomba ha explotado");
        escenario.destruirElementos(this.posicion, this.radio);
    }

    public int getRadio() {
        return radio;
    }

    @Override
    public String destruir() {
        return "Bomba destruida";
    }
}
