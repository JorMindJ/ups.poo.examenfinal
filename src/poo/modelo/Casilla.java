package poo.modelo;

/**
 * Representa una única casilla del tablero.
 * Gestiona su estado (mina, revelada, marcada) y el número de minas adyacentes.
 */
public class Casilla {

    private final int fila;
    private final int columna;
    private boolean mina;
    private int numMinasAlrededor;
    
    private boolean revelada;
    private boolean marcada; 

    /**
     * Constructor de Casilla.
     * @param fila Fila de la casilla.
     * @param columna Columna de la casilla.
     */
    public Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.mina = false;
        this.numMinasAlrededor = 0;
        this.revelada = false;
        this.marcada = false;
    }
    
    /** * Intenta revelar la casilla. 
     * @return true si era una mina (derrota), false en caso contrario. 
     */
    public boolean revelar() {
        this.revelada = true;
        return this.mina;
    }
    
    /** * Alterna el estado de marcado (bandera), solo si la casilla no ha sido revelada.
     */
    public void alternarMarcado() {
        if (!revelada) {
            marcada = !marcada;
        }
    }
    
    /** * Incrementa el contador de minas adyacentes.
     */
    public void incrementarNumeroMinasAlrededor() {
        if (!this.mina) {
            this.numMinasAlrededor++;
        }
    }

    // --- Getters y Setters para lógica y persistencia ---

    /**
     * Establece el estado de revelación de la casilla directamente.
     * Utilizado primariamente durante la carga del juego (Persistencia).
     * @param revelada El nuevo estado de revelación.
     */
    public void setRevelada(boolean revelada) {
        this.revelada = revelada;
    }
    
    /**
     * Verifica si la casilla contiene una mina.
     * @return true si la casilla contiene una mina.
     */
    public boolean isMina() { return mina; }
    
    /**
     * Establece si la casilla tiene una mina.
     * @param mina true si es una mina.
     */
    public void setMina(boolean mina) { this.mina = mina; }

    /**
     * Obtiene el número de minas adyacentes.
     * @return El número de minas adyacentes.
     */
    public int getNumMinasAlrededor() { return numMinasAlrededor; }

    /**
     * Establece el contador de minas adyacentes.
     * @param numMinasAlrededor El número a asignar.
     */
    public void setNumMinasAlrededor(int numMinasAlrededor) { this.numMinasAlrededor = numMinasAlrededor; }

    /**
     * Verifica si la casilla ya ha sido descubierta.
     * @return true si la casilla ya ha sido descubierta.
     */
    public boolean isRevelada() { return revelada; }
    
    /**
     * Verifica si la casilla tiene bandera.
     * @return true si la casilla tiene bandera.
     */
    public boolean isMarcada() { return marcada; }

    /** * Obtiene la fila de la casilla. * @return La fila de la casilla. */
    public int getFila() { return fila; }

    /** * Obtiene la columna de la casilla. * @return La columna de la casilla. */
    public int getColumna() { return columna; }
}