package com.clase;


import java.util.Scanner;


public class MisionPosibleMain {

    private static final String CONFIG_FILE = "configuracion.txt";
    public static void main(String[] args) {
        Escenario e = new Escenario("Compu");

        e.cargarConfiguracion(CONFIG_FILE);

        System.out.println("EIEscenario");
        System.out.println(e);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduce el Renglón de la bomba a detonar: ");
        int r = scanner.nextInt();
        System.out.print("Introduce la Columna de la bomba a detonar: ");
        int c = scanner.nextInt();
        scanner.close();


        Posicion bombaPos = new Posicion(r, c);
        Elemento elem = e.getElementoEn(bombaPos);


        if (elem != null && elem instanceof Bomba) {
            ((Bomba) elem).explotar();
        } else {
            System.out.println("Error: No se encontró una bomba en la posición (" + r + "," + c + ")");
        }

        System.out.println("\nEFEscenario");
        System.out.println(e);


        e.guardarConfiguracion(CONFIG_FILE);
        System.out.println("Configuración final guardada en " + CONFIG_FILE);
    }
}


