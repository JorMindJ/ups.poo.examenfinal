package poo.modelo.test;

import poo.modelo.Tablero;
import poo.modelo.Casilla;
import buscaminas.modelo.excepciones.CasillaYaUsadaException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** * Constructor por defecto para las pruebas unitarias. */
public class TableroTest {

    private final int FILAS = 3;
    private final int COLUMNAS = 3;

    @Test
    void test01_InicializacionYColocacionMinas() {
        int minasEsperadas = 2;
        Tablero tablero = new Tablero(FILAS, COLUMNAS, minasEsperadas); 
        
        int minasContadas = 0;
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (tablero.getCasillas()[i][j].isMina()) {
                    minasContadas++;
                }
                assertFalse(tablero.getCasillas()[i][j].isRevelada(), "Todas las casillas deben estar ocultas al inicio.");
            }
        }
        assertEquals(minasEsperadas, minasContadas, "El número de minas generadas debe coincidir con el solicitado.");
    }

    @Test
    void test02_CalculoMinasAlrededor() {
        // Tablero 3x3 sin minas iniciales (Minas=0) para control manual
        Tablero tablero = new Tablero(FILAS, COLUMNAS, 0);
        Casilla[][] casillas = tablero.getCasillas();
        
        // Colocar una mina en el centro (1, 1) manualmente
        casillas[1][1].setMina(true); 
        
        // Recalcular los números adyacentes después de la colocación manual
        tablero.actualizarNumeroMinasAlrededor(); 
        
        // Verificar que las 8 casillas alrededor de (1, 1) tengan el número 1
        assertEquals(1, casillas[0][0].getNumMinasAlrededor(), "Esquina (0,0) debe tener 1.");
        assertEquals(1, casillas[1][0].getNumMinasAlrededor(), "Lado (1,0) debe tener 1.");
        assertEquals(1, casillas[2][2].getNumMinasAlrededor(), "Esquina (2,2) debe tener 1.");
        
        // Verificar que la casilla de la mina (1, 1) siga siendo 0
        assertEquals(0, casillas[1][1].getNumMinasAlrededor(), "La casilla con mina debe tener 0.");
    }

    @Test
    void test03_RevelacionCascadaCompleta() throws CasillaYaUsadaException {
        // Tablero 3x3 completamente vacío (Minas=0)
        Tablero tablero = new Tablero(FILAS, COLUMNAS, 0);
        
        // Revelar el centro (1, 1)
        tablero.revelarCasilla(1, 1);
        
        // Todas las 9 casillas deberían estar reveladas por la cascada
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                assertTrue(tablero.getCasillas()[i][j].isRevelada(), "Toda casilla en un tablero vacío debe ser revelada por la cascada.");
            }
        }
    }

    @Test
    void test04_RevelacionCascadaDetenidaPorNumero() throws CasillaYaUsadaException {
        // Tablero 3x3 sin minas iniciales (Minas=0)
        Tablero tablero = new Tablero(FILAS, COLUMNAS, 0);
        Casilla[][] casillas = tablero.getCasillas();
        
        // Colocar una mina en (2, 2)
        casillas[2][2].setMina(true);
        tablero.actualizarNumeroMinasAlrededor(); 
        
        // Revelar (0, 0), que está vacío.
        tablero.revelarCasilla(0, 0);
        
        // (1, 1) está adyacente al número 1, la cascada debe detenerse antes de llegar al número.
        assertTrue(casillas[1][1].isRevelada(), "La casilla adyacente (1,1) debe ser revelada.");
        
        // (2, 1) tiene el número 1, pero es más lejana, NO debe estar revelada por la cascada desde (0,0).
        assertFalse(casillas[2][1].isRevelada(), "La casilla lejana con número (2,1) NO debe ser revelada.");
    }
    
    @Test
    void test05_VerificarVictoria() throws CasillaYaUsadaException {
        // Tablero 2x2, 1 mina en (1, 1)
        Tablero tablero = new Tablero(2, 2, 0);
        Casilla[][] casillas = tablero.getCasillas();
        
        // Colocar la mina en (1, 1)
        casillas[1][1].setMina(true);
        tablero.actualizarNumeroMinasAlrededor();

        assertFalse(tablero.verificarVictoria(), "Inicialmente no hay victoria.");

        // Revelar las tres casillas seguras (0,0), (0,1), (1,0)
        tablero.revelarCasilla(0, 0);
        tablero.revelarCasilla(0, 1);
        tablero.revelarCasilla(1, 0);
        
        assertTrue(tablero.verificarVictoria(), "Debe haber victoria si todas las casillas no minadas están reveladas.");
    }
    
    @Test
    void test06_ExcepcionCasillaYaUsada() throws CasillaYaUsadaException {
        Tablero tablero = new Tablero(1, 1, 0);
        
        // 1. Revelar una vez (OK)
        tablero.revelarCasilla(0, 0);
        
        // 2. Intentar revelar de nuevo (Debe lanzar excepción)
        assertThrows(CasillaYaUsadaException.class, () -> {
            tablero.revelarCasilla(0, 0);
        }, "Debe lanzar CasillaYaUsadaException al revelar una casilla ya descubierta.");
        
        // 3. Marcar la casilla
        tablero.getCasillas()[0][0].setMina(false); // Resetear para probar marcado
        tablero.getCasillas()[0][0].revelar();
        tablero.getCasillas()[0][0].alternarMarcado(); // Marcar
        
        // 4. Intentar revelar una marcada (Debe lanzar excepción)
        assertThrows(CasillaYaUsadaException.class, () -> {
            tablero.revelarCasilla(0, 0);
        }, "Debe lanzar CasillaYaUsadaException al revelar una casilla marcada.");
    }
}