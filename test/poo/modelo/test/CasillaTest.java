package poo.modelo.test;

import poo.modelo.Casilla;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** * Constructor por defecto para las pruebas unitarias. */
public class CasillaTest {

    @Test
    void test01_RevelarCasillaVacia() {
        Casilla c = new Casilla(0, 0);
        assertFalse(c.isRevelada(), "Inicialmente no debe estar revelada.");
        
        boolean esMina = c.revelar();
        
        assertFalse(esMina, "Revelar una casilla vacía no debe retornar true.");
        assertTrue(c.isRevelada(), "Debe cambiar a estado revelado.");
    }
    
    @Test
    void test02_RevelarCasillaConMina() {
        Casilla c = new Casilla(0, 0);
        c.setMina(true);
        
        boolean esMina = c.revelar();
        
        assertTrue(esMina, "Debe retornar true si se descubre una mina.");
        assertTrue(c.isRevelada(), "Debe cambiar a estado revelado.");
    }
    
    @Test
    void test03_AlternarMarcado() {
        Casilla c = new Casilla(0, 0);
        
        // 1. Marcar (Bandera)
        c.alternarMarcado();
        assertTrue(c.isMarcada(), "Debe poder marcarse (Bandera).");
        
        // 2. Desmarcar
        c.alternarMarcado();
        assertFalse(c.isMarcada(), "Debe poder desmarcarse.");
    }

    @Test
    void test04_NoSePuedeMarcarSiEstaRevelada() {
        Casilla c = new Casilla(0, 0);
        c.revelar();
        
        // Intenta marcar después de revelar
        c.alternarMarcado(); 
        assertFalse(c.isMarcada(), "No debe poderse marcar si ya está revelada.");
    }

    @Test
    void test05_IncrementarNumMinasAlrededor() {
        Casilla c = new Casilla(0, 0);
        assertEquals(0, c.getNumMinasAlrededor(), "Inicialmente el contador debe ser 0.");
        
        c.incrementarNumeroMinasAlrededor();
        c.incrementarNumeroMinasAlrededor();
        
        assertEquals(2, c.getNumMinasAlrededor(), "El contador debe ser 2.");
    }
}