package com.clase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BombaTest {

    private Escenario escenario;
    private Posicion posicionBomba;

    @BeforeEach
    void setUp() {
        escenario = new Escenario("Escenario de Prueba");
        posicionBomba = new Posicion(4, 4);
    }

    @Test
    void testExplotarDestruyeElementosEnRadio() {
        // --- Setup ---
        // Elementos que deben ser destruidos (implementan Destruible y están en el radio)
        Bomba bomba = new Bomba(escenario, posicionBomba, 2);
        escenario.addElemento(bomba);
        Extraterrestre alienCercano = new Extraterrestre("AlienCercano", escenario, new Posicion(5, 5));
        escenario.addElemento(alienCercano);

        // Elementos que NO deben ser destruidos
        // No es destruible, aunque está en el radio
        Terricola terricolaEnRadio = new Terricola("Civil", escenario, new Posicion(3, 3));
        escenario.addElemento(terricolaEnRadio);
        // No es destruible, aunque está en el radio
        Roca rocaEnRadio = new Roca(new Posicion(4, 5), escenario);
        escenario.addElemento(rocaEnRadio);
        // Es destruible, pero está fuera del radio
        Extraterrestre alienLejano = new Extraterrestre("AlienLejano", escenario, new Posicion(9, 9));
        escenario.addElemento(alienLejano);


        // --- Ejecución ---
        bomba.explotar();


        // --- Verificación (Assertions) ---
        Elemento[][] campo = escenario.getCampoDeBatalla(); // Necesitamos un getter para esto en Escenario

        // Verificamos que los elementos destruibles en el radio son ahora null
        assertNull(campo[posicionBomba.getRenglon()][posicionBomba.getColumna()], "La bomba debería haber sido destruida.");
        assertNull(campo[5][5], "El Extraterrestre cercano debería haber sido destruido.");

        // Verificamos que los otros elementos siguen en su sitio
        assertNotNull(campo[3][3], "El Terrícola en el radio no debería haber sido destruido.");
        assertSame(terricolaEnRadio, campo[3][3], "El elemento en (3,3) debe ser el Terrícola.");

        assertNotNull(campo[4][5], "La Roca en el radio no debería haber sido destruida.");
        assertSame(rocaEnRadio, campo[4][5], "El elemento en (4,5) debe ser la Roca.");

        assertNotNull(campo[9][9], "El Extraterrestre lejano no debería haber sido destruido.");
        assertSame(alienLejano, campo[9][9], "El elemento en (9,9) debe ser el Extraterrestre lejano.");
    }

    @Test
    void testDestruirRetornaMensajeCorrecto() {
        // --- Setup ---
        Bomba bomba = new Bomba(escenario, new Posicion(1, 1), 1);
        String esperado = "Bomba destruida";

        // --- Ejecución ---
        String resultado = bomba.destruir();

        // --- Verificación ---
        assertEquals(esperado, resultado, "El mensaje de destrucción de la bomba no es el esperado.");
    }
}