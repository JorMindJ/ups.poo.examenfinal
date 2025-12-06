package poo.modelo;


import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import buscaminas.modelo.excepciones.CasillaYaUsadaException;

/**
 * Representa la matriz del juego. Maneja la inicialización, la colocación de minas,
 * el cálculo de números adyacentes y la recursividad de revelación.
 */
public class Tablero {

    private final Casilla[][] casillas;
    private final int numFilas;
    private final int numColumnas;
    private int numMinas;

    /**
     * Constructor para inicializar el tablero.
     * @param numFilas Número de filas del tablero.
     * @param numColumnas Número de columnas del tablero.
     * @param numMinas Número total de minas a colocar.
     */
    public Tablero(int numFilas, int numColumnas, int numMinas) {
        this.numFilas = numFilas;
        this.numColumnas = numColumnas;
        this.numMinas = numMinas;
        this.casillas = new Casilla[numFilas][numColumnas];
        
        inicializarCasillas();
        
        // Solo generar minas si el número es positivo (ej. no estamos cargando un juego)
        if (numMinas > 0) {
            generarMinas();
            actualizarNumeroMinasAlrededor();
        }
    }
    
    private void inicializarCasillas(){
        for (int i = 0; i < numFilas; i++) {
            for (int j = 0; j < numColumnas; j++) {
                casillas[i][j] = new Casilla(i, j);
            }
        }
    }
    
    private void generarMinas() {
        Random random = new Random();
        int minasGeneradas = 0;
        
        while (minasGeneradas < numMinas) {
            int tempFila = random.nextInt(numFilas);
            int tempColumna = random.nextInt(numColumnas);
            
            if (!casillas[tempFila][tempColumna].isMina()) {
                casillas[tempFila][tempColumna].setMina(true);
                minasGeneradas++;
            }
        }
    }
    
    /** Recalcula el número de minas alrededor de cada casilla no minada. */
    public void actualizarNumeroMinasAlrededor() {
        // Resetear contadores antes de calcular (necesario si se carga un juego)
        for (int i = 0; i < numFilas; i++) {
            for (int j = 0; j < numColumnas; j++) {
                if (!casillas[i][j].isMina()) {
                    casillas[i][j].setNumMinasAlrededor(0);
                }
            }
        }
        
        for (int i = 0; i < numFilas; i++) {
            for (int j = 0; j < numColumnas; j++) {
                if (casillas[i][j].isMina()) {
                    List<Casilla> casillasAlrededor = obtenerCasillasAlrededor(i, j);
                    casillasAlrededor.forEach(Casilla::incrementarNumeroMinasAlrededor);
                }
            }
        }
    }

    private List<Casilla> obtenerCasillasAlrededor(int fila, int columna) {
        List<Casilla> listaCasillas = new LinkedList<>();
        
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                
                int tempFila = fila + i;
                int tempColumna = columna + j;
                
                // Verificar límites del tablero
                if (tempFila >= 0 && tempFila < numFilas &&
                    tempColumna >= 0 && tempColumna < numColumnas) {
                    
                    listaCasillas.add(this.casillas[tempFila][tempColumna]);
                }
            }
        }
        return listaCasillas;
    }
    
    /** * Revela una casilla. Si es vacía, revela recursivamente las adyacentes (cascada).
     * @param fila Fila de la casilla a revelar.
     * @param columna Columna de la casilla a revelar.
     * @return true si se descubre una mina (derrota), false en caso contrario.
     * @throws CasillaYaUsadaException si la casilla ya ha sido revelada o marcada.
     */
    public boolean revelarCasilla(int fila, int columna) throws CasillaYaUsadaException {
        Casilla casillaActual = casillas[fila][columna];
        
        // 1. Reglas de Negocio / Lanzamiento de Excepción Personalizada
        if (casillaActual.isRevelada() || casillaActual.isMarcada()) {
            throw new CasillaYaUsadaException(fila, columna);
        }

        boolean esMina = casillaActual.revelar(); 
        
        // 2. Lógica de cascada (se detiene en números)
        if (!esMina && casillaActual.getNumMinasAlrededor() == 0) {
            List<Casilla> vecinos = obtenerCasillasAlrededor(fila, columna);
            for (Casilla c : vecinos) {
                // Manejo de la excepción dentro de la recursión para evitar errores innecesarios
                try {
                    revelarCasilla(c.getFila(), c.getColumna()); 
                } catch (CasillaYaUsadaException e) {
                    // Se ignora, ya que es esperado que la recursión toque casillas ya reveladas/marcadas
                }
            }
        }
        
        return esMina;
    }
    
    /** * Marca o desmarca una casilla con bandera. * @param fila Fila de la casilla. * @param columna Columna de la casilla. */
    public void marcarCasilla(int fila, int columna) {
        casillas[fila][columna].alternarMarcado();
    }

    /** * Verifica si todas las casillas no minadas han sido reveladas. * @return true si el jugador ha ganado. */
    public boolean verificarVictoria() {
        int casillasNoMinadasOcultas = 0;
        
        for (int i = 0; i < numFilas; i++) {
            for (int j = 0; j < numColumnas; j++) {
                if (!casillas[i][j].isMina() && !casillas[i][j].isRevelada()) {
                    casillasNoMinadasOcultas++;
                }
            }
        }
        return casillasNoMinadasOcultas == 0;
    }
    
    // GETTERS Y SETTERS
    /** * Obtiene la matriz de casillas del tablero. * @return La matriz de casillas del tablero. */
    public Casilla[][] getCasillas() { return casillas; }
    /** * Obtiene el número de minas actual. * @return El número de minas actual. */
    public int getNumMinas() { return numMinas; }
    /** * Obtiene el número de columnas del tablero. * @return El número de columnas del tablero. */
    public int getNumFilas() { return numFilas; }
    /** * Obtiene el número de filas del tablero. * @return El número de filas del tablero. */
    public int getNumColumnas() { return numColumnas; }
    /** * Establece el número total de minas. * @param numMinas El total de minas. */
    public void setNumMinas(int numMinas) { this.numMinas = numMinas; }
}