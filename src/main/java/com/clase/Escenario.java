package com.clase;

import java.io.*;
import java.util.ArrayList;
import java.util.*;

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

    public Elemento getElementoEn(Posicion p) {
        int r = p.getRenglon();
        int c = p.getColumna();
        if (r >= 0 && r<10 && c >= 0 && c<10){
            return campoDeBatalla[r][c];
        }
        return null;
    }

    public void cargarConfiguracion(String nombreArchivo){
        try(BufferedReader reader = new BufferedReader(new FileReader(nombreArchivo))){
            String linea;
            System.out.println("Cargando");

            while ((linea = reader.readLine()) != null){
                String[] partes = linea.split(" ");
                if (partes.length < 3) continue;
                String tipo = partes[0];
                int r = Integer.parseInt(partes[1]);
                int c = Integer.parseInt(partes[2]);
                Posicion p = new Posicion(r,c);
                Elemento nuevoElemento = null;

                switch (tipo) {
                    case "Roca":
                        nuevoElemento = new Roca(p, this);
                        break;
                    case "Terricola":
                        String nombreT = partes[3];
                        nuevoElemento = new Terricola(nombreT, this, p);
                        break;
                    case "Extraterrestre":
                        String nombreE = partes[3];
                        nuevoElemento = new Extraterrestre(nombreE, this, p);
                        break;
                    case "Bomba":
                        int radio = Integer.parseInt(partes[3]);
                        nuevoElemento = new Bomba(this, p, radio);
                        break;
                    default:
                        System.err.println("Elemento desconocido en archivo: " + tipo);

                }
                if (nuevoElemento != null){
                    this.addElemento(nuevoElemento);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void guardarConfiguracion(String nombreArchivo){
        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {
            for (Elemento e : elementosActivos) {
                Posicion p = e.getPosicion();
                String linea = "";
                if (e instanceof Roca) {
                    linea = "Roca " + p.getRenglon() + " " + p.getColumna();
                } else if (e instanceof Terricola) {
                    linea = "Terricola " + p.getRenglon() + " " + p.getColumna() + " " + ((Terricola) e).getNombre();
                } else if (e instanceof Extraterrestre) {
                    linea = "Extraterrestre " + p.getRenglon() + " " + p.getColumna() + " " + ((Extraterrestre) e).getNombre();
                } else if (e instanceof Bomba) {
                    linea = "Bomba " + p.getRenglon() + " " + p.getColumna() + " " + ((Bomba) e).getRadio();
                }

                if (!linea.isEmpty()) {
                    writer.println(linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error" + e.getMessage());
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



