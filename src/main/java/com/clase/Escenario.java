package com.clase;

import java.util.ArrayList;
public class Escenario {
    private String nombre;
    private Elemento[][] campoDeBatalla;
    private ArrayList<Elemento> elementosActivos;


    public Escenario(String nombre) {
        this.nombre = nombre;
        this.campoDeBatalla = new Elemento[10][10];
        this.elementosActivos = new ArrayList<>();
    }

    public Elemento[][] getCampoDeBatalla() {
        return campoDeBatalla;
    }

    public void addElemento(Elemento e) {
        campoDeBatalla[e.getPosicion().getRenglon()][e.getPosicion().getColumna()] = e;
        elementosActivos.add(e);
    }


    public void destruirElementos(Posicion p, int radio) {
        ArrayList<Elemento> elementosEnRadio = new ArrayList<>();

        for (Elemento elemento : new ArrayList<>(elementosActivos)) {
            Posicion posElem = elemento.getPosicion();

            if (Math.abs(posElem.getRenglon() - p.getRenglon()) <= radio &&
                    Math.abs(posElem.getColumna() - p.getColumna()) <= radio) {
                elementosEnRadio.add(elemento);
            }
        }

        for (Elemento elementoADestruir : elementosEnRadio) {
            if (elementoADestruir instanceof Destruible) {
                System.out.println(((Destruible) elementoADestruir).destruir());
                campoDeBatalla[elementoADestruir.getPosicion().getRenglon()][elementoADestruir.getPosicion().getColumna()] = null;
                elementosActivos.remove(elementoADestruir);
            }
        }
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                Elemento e = campoDeBatalla[i][j];
                if (e == null) {
                    sb.append('0');
                } else if (e instanceof Terricola) {
                    sb.append('T');
                } else if (e instanceof Extraterrestre) {
                    sb.append('E');
                } else if (e instanceof Roca) {
                    sb.append('R');
                } else if (e instanceof Bomba) {
                    sb.append('B');
                }
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }
}



