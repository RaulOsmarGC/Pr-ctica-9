package com.clase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir; // Importación para directorio temporal

import java.io.IOException; // Importación para manejo de archivos
import java.nio.file.Files; // Importación para manejo de archivos
import java.nio.file.Path; // Importación para manejo de archivos
import java.util.List; // Importación para manejar listas

import static org.junit.jupiter.api.Assertions.*;

class EscenarioTest {

    private Escenario escenario;

    @BeforeEach
    void setUp() {
        escenario = new Escenario("Mundo de Prueba");
    }

    // --- Tests Originales (Sin cambios) ---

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

    // --- NUEVOS TESTS PARA LAS MODIFICACIONES ---

    /**
     * Prueba el nuevo método getElementoEn para posiciones válidas,
     * vacías y fuera de límites.
     */
    @Test
    void testGetElementoEn() {
        // --- Setup ---
        Posicion pConElemento = new Posicion(2, 2);
        Roca roca = new Roca(pConElemento, escenario);
        escenario.addElemento(roca);

        Posicion pVacia = new Posicion(1, 1);
        Posicion pFueraLimites = new Posicion(10, 10); // Límite es 9, 9

        // --- Ejecución y Verificación ---
        assertSame(roca, escenario.getElementoEn(pConElemento), "Debe devolver la roca en (2,2)");
        assertNull(escenario.getElementoEn(pVacia), "Debe devolver null para una posición vacía");
        assertNull(escenario.getElementoEn(pFueraLimites), "Debe devolver null para una posición fuera de límites");
    }

    /**
     * Prueba el método cargarConfiguracion.
     * 1. Crea un archivo de configuración temporal.
     * 2. Llama a cargarConfiguracion.
     * 3. Verifica que los elementos se hayan creado correctamente en el escenario.
     */
    @Test
    void testCargarConfiguracion(@TempDir Path tempDir) throws IOException {
        // --- Setup ---
        // 1. Crear un archivo de configuración de prueba en el directorio temporal
        Path configFile = tempDir.resolve("config_test_carga.txt");
        List<String> lineas = List.of(
                "Roca 3 3",
                "Terricola 1 1 Saul",
                "Bomba 5 5 2"
        );
        Files.write(configFile, lineas);

        // --- Ejecución ---
        // 2. Llamar al método a probar
        escenario.cargarConfiguracion(configFile.toString());

        // --- Verificación ---
        // 3. Revisar el estado del escenario
        Elemento[][] campo = escenario.getCampoDeBatalla();

        assertTrue(campo[3][3] instanceof Roca, "Debe haber una Roca en (3,3)");

        assertTrue(campo[1][1] instanceof Terricola, "Debe haber un Terricola en (1,1)");
        assertEquals("Saul", ((Terricola) campo[1][1]).getNombre(), "El nombre del Terricola debe ser Saul");

        assertTrue(campo[5][5] instanceof Bomba, "Debe haber una Bomba en (5,5)");
        assertEquals(2, ((Bomba) campo[5][5]).getRadio(), "El radio de la Bomba debe ser 2");
    }

    /**
     * Prueba el método guardarConfiguracion.
     * 1. Añade elementos al escenario.
     * 2. Llama a guardarConfiguracion en un archivo temporal.
     * 3. Lee el archivo guardado y verifica que su contenido sea el esperado.
     */
    @Test
    void testGuardarConfiguracion(@TempDir Path tempDir) throws IOException {
        // --- Setup ---
        // 1. Añadir elementos al escenario
        escenario.addElemento(new Extraterrestre("Pepe", escenario, new Posicion(4, 4)));
        escenario.addElemento(new Roca(new Posicion(0, 1), escenario));
        escenario.addElemento(new Bomba(escenario, new Posicion(7, 7), 3));

        // 2. Definir la ruta del archivo de salida
        Path outputFile = tempDir.resolve("output_config.txt");

        // --- Ejecución ---
        // 3. Llamar al método a probar
        escenario.guardarConfiguracion(outputFile.toString());

        // --- Verificación ---
        // 4. Leer el archivo guardado y verificar su contenido
        List<String> lineasGuardadas = Files.readAllLines(outputFile);

        assertEquals(3, lineasGuardadas.size(), "Debe haber 3 líneas en el archivo, una por cada elemento.");

        // Usamos 'contains' porque el orden de guardado depende del ArrayList 'elementosActivos'
        assertTrue(lineasGuardadas.contains("Extraterrestre 4 4 Pepe"), "El archivo debe contener al Extraterrestre");
        assertTrue(lineasGuardadas.contains("Roca 0 1"), "El archivo debe contener la Roca");
        assertTrue(lineasGuardadas.contains("Bomba 7 7 3"), "El archivo debe contener la Bomba con su radio");
    }

    /**
     * Prueba el ciclo completo de guardar y luego cargar.
     * 1. Configura un escenario1 y lo guarda.
     * 2. Crea un escenario2 y carga la configuración guardada.
     * 3. Compara el estado (usando toString()) de ambos escenarios.
     */
    @Test
    void testGuardarYCargarCicloCompleto(@TempDir Path tempDir) throws IOException {
        // --- Setup: Escenario 1 (Original) ---
        escenario.addElemento(new Terricola("Raul", escenario, new Posicion(3, 2)));
        escenario.addElemento(new Extraterrestre("Pepe", escenario, new Posicion(3, 5)));
        escenario.addElemento(new Roca(new Posicion(4, 3), escenario));
        escenario.addElemento(new Bomba(escenario, new Posicion(4, 4), 1));

        String estadoOriginal = escenario.toString();
        Path configFile = tempDir.resolve("ciclo_completo.txt");

        // --- Ejecución 1: Guardar ---
        escenario.guardarConfiguracion(configFile.toString());

        // --- Setup: Escenario 2 (Nuevo) ---
        Escenario escenarioNuevo = new Escenario("Mundo Cargado");

        // --- Ejecución 2: Cargar ---
        escenarioNuevo.cargarConfiguracion(configFile.toString());
        String estadoCargado = escenarioNuevo.toString();

        // --- Verificación ---
        assertNotNull(estadoOriginal);
        assertEquals(estadoOriginal, estadoCargado, "El estado del escenario cargado debe ser idéntico al estado del escenario guardado.");
    }
}