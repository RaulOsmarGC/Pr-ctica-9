package com.clase;

public class MisionPosibleMain {
    public static void main(String[] args) {
        Escenario e= new Escenario("Compu");
        e.addElemento(new Terricola("Saul", e, new Posicion(3,2)));
        e.addElemento(new Extraterrestre("Pepe", e, new Posicion(3,5)));

        e.addElemento(new Roca(new Posicion(4,3), e));

        Bomba b = new Bomba(e, new Posicion(4,4),1);
        e.addElemento(b);
        System.out.println(e);
        b.explotar();

    }
}