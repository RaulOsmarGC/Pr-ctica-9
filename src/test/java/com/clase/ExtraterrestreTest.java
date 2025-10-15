package com.clase;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExtraterrestreTest {

    @Test
    void testDestruir() {
        // --- Setup ---
        Escenario escenario = new Escenario("Prueba Alien");
        Extraterrestre et = new Extraterrestre("Pepe", escenario, new Posicion(1, 1));
        String esperado = "Alien destruido.";

        // --- Ejecución ---
        String resultado = et.destruir();

        // --- Verificación ---
        assertEquals(esperado, resultado, "El mensaje de destrucción del Extraterrestre no es el esperado.");
    }
}