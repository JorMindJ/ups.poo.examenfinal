package poo.modelo;

import java.io.IOException;

/**
 * Define el contrato para la persistencia del objeto Tablero, permitiendo
 * el uso de polimorfismo para guardar el estado del juego.
 */
public interface IPersistencia {
    
    /** * Guarda el estado del tablero en un medio persistente.
     * @param tablero El objeto Tablero cuyo estado se desea guardar. 
     * @throws java.io.IOException si ocurre un error de entrada/salida durante el guardado. 
     */
    void guardar(Tablero tablero) throws IOException;
    
    /** * Carga y retorna un Tablero guardado desde un medio persistente.
     * @return El objeto Tablero cargado o null si el archivo no existe.
     * @throws java.io.IOException si ocurre un error de entrada/salida durante la carga. 
     */
    Tablero cargar() throws IOException;
}