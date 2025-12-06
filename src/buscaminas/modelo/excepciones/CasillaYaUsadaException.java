package buscaminas.modelo.excepciones;

/**
 * Excepción personalizada para manejar el intento de revelar una casilla
 * que ya está revelada o marcada.
 */
public class CasillaYaUsadaException extends Exception {

    /**
     * Constructor con mensaje predeterminado.
     * @param fila Fila de la casilla que causó la excepción.
     * @param columna Columna de la casilla que causó la excepción.
     */
    public CasillaYaUsadaException(int fila, int columna) {
        super("Error: La casilla (" + (char)('A' + fila) + "," + (columna + 1) + ") ya ha sido revelada o está marcada con bandera.");
    }
}