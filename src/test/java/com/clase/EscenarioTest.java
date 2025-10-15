package com.clase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EscenarioTest {

    private Escenario escenario;

    @BeforeEach
    void setUp() {
        escenario = new Escenario("Mundo de Prueba");
    }

    @Test
    void testAddElemento() {
        // --- Setup ---
        Posicion posRoca = new Posicion(5, 5);
        Roca roca = new Roca(posRoca, escenario);

        // --- Ejecución ---
        escenario.addElemento(roca);
        Elemento elementoEnEscenario = escenario.getCampoDeBatalla()[5][5];

        // --- Verificación ---
        assertNotNull(elementoEnEscenario, "El elemento no debería ser nulo en su posición.");
        assertSame(roca, elementoEnEscenario, "El elemento añadido debe ser el mismo que se recupera del escenario.");
    }

    // NUEVO TEST: Verifica que el método destruya solo lo que debe
    @Test
    void testDestruirElementosEnRadioCorrecto() {
        // --- Setup ---
        Posicion centroExplosion = new Posicion(5, 5);
        int radio = 1;

        // Elementos dentro del radio y destruibles
        escenario.addElemento(new Extraterrestre("Alien1", escenario, new Posicion(5, 6)));
        escenario.addElemento(new Bomba(escenario, new Posicion(6, 6), 1));

        // Elementos dentro del radio pero NO destruibles
        escenario.addElemento(new Terricola("Civil1", escenario, new Posicion(4, 5)));
        escenario.addElemento(new Roca(new Posicion(5, 4), escenario));

        // Elemento fuera del radio
        escenario.addElemento(new Extraterrestre("AlienLejano", escenario, new Posicion(8, 8)));

        // --- Ejecución ---
        escenario.destruirElementos(centroExplosion, radio);

        // --- Verificación ---
        Elemento[][] campo = escenario.getCampoDeBatalla();
        assertNull(campo[5][6], "El Alien1 debería haber sido destruido.");
        assertNull(campo[6][6], "La Bomba debería haber sido destruida.");
        assertNotNull(campo[4][5], "El Terrícola no debería haber sido destruido.");
        assertNotNull(campo[5][4], "La Roca no debería haber sido destruida.");
        assertNotNull(campo[8][8], "El Alien lejano no debería haber sido destruido.");
    }

    // NUEVO TEST: Verifica un caso límite (radio 0)
    @Test
    void testDestruirElementosConRadioCero() {
        // --- Setup ---
        Posicion centroExplosion = new Posicion(3, 3);
        int radio = 0;

        // Elemento en el centro exacto (debería ser destruido si es Destruible)
        escenario.addElemento(new Extraterrestre("AlienCentro", escenario, new Posicion(3, 3)));
        // Elemento adyacente (NO debería ser destruido)
        escenario.addElemento(new Extraterrestre("AlienCerca", escenario, new Posicion(3, 4)));

        // --- Ejecución ---
        escenario.destruirElementos(centroExplosion, radio);

        // --- Verificación ---
        Elemento[][] campo = escenario.getCampoDeBatalla();
        assertNull(campo[3][3], "El Alien en el centro exacto debería ser destruido con radio 0.");
        assertNotNull(campo[3][4], "El Alien cercano no debería ser destruido con radio 0.");
    }


    @Test
    void testToStringConVariosElementos() {
        // --- Setup ---
        escenario.addElemento(new Terricola("Saul", escenario, new Posicion(0, 0)));
        escenario.addElemento(new Extraterrestre("Pepe", escenario, new Posicion(1, 1)));
        escenario.addElemento(new Roca(new Posicion(2, 2), escenario));
        escenario.addElemento(new Bomba(escenario, new Posicion(3, 3), 1));

        // --- Ejecución ---
        String resultado = escenario.toString();

        // --- Verificación ---
        String[] lineas = resultado.split(System.lineSeparator());
        assertEquals('T', lineas[0].charAt(0));
        assertEquals('E', lineas[1].charAt(1));
        assertEquals('R', lineas[2].charAt(2));
        assertEquals('B', lineas[3].charAt(3));
        assertEquals('0', lineas[0].charAt(1)); // Verificar que una celda vacía tiene '0'
    }
}