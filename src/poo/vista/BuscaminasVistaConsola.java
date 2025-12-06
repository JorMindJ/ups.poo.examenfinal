package poo.vista;

import poo.modelo.Tablero;
import poo.modelo.Casilla;
import java.util.Scanner;

/**
 * Clase que maneja la presentación del juego en la consola (salida) y la lectura
 * de la entrada del usuario (input), separando la vista del modelo (MVC).
 */

/** * Constructor por defecto para la Vista en Consola. */
public class BuscaminasVistaConsola {
    
    private final Scanner scanner = new Scanner(System.in);

    /** * Muestra el tablero al jugador con encabezados de columna y fila. 
     * @param tablero El objeto Tablero con el estado actual del juego.
     * @param mostrarTodo Si es true, revela las minas y espacios vacíos para el fin del juego.
     */
    public void imprimirTablero(Tablero tablero, boolean mostrarTodo) {
        int numFilas = tablero.getNumFilas();
        int numColumnas = tablero.getNumColumnas();
        Casilla[][] casillas = tablero.getCasillas();
        
        // 1. Imprimir encabezados de columna (1, 2, 3...)
        System.out.print("   ");
        for (int j = 0; j < numColumnas; j++) {
            System.out.printf("%2d ", j + 1); 
        }
        System.out.println();
        
        // 2. Imprimir contenido de filas (A, B, C...)
        for (int i = 0; i < numFilas; i++) {
            char letraFila = (char) ('A' + i);
            System.out.printf("%2c ", letraFila); 
            
            for (int j = 0; j < numColumnas; j++) {
                Casilla casilla = casillas[i][j];
                String simbolo = obtenerSimbolo(casilla, mostrarTodo);
                System.out.printf("%2s ", simbolo);
            }
            System.out.println();
        }
    }

    private String obtenerSimbolo(Casilla casilla, boolean mostrarTodo) {
        //
        if (mostrarTodo) { 
            if (casilla.isMina()) return "X"; 
            if (casilla.getNumMinasAlrededor() > 0) return String.valueOf(casilla.getNumMinasAlrededor());
            return "V"; // Espacio vacío seleccionado
        }
        if (casilla.isMarcada()) return "F"; // Bandera
        if (casilla.isRevelada()) {
            if (casilla.isMina()) return "X";
            if (casilla.getNumMinasAlrededor() > 0) return String.valueOf(casilla.getNumMinasAlrededor());
            return "V";
        }
        return "#"; // Cubierta
    }
    
    /** * Muestra un mensaje simple al usuario. * @param mensaje El texto a mostrar. */
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }
    
    /** * Solicita y retorna la línea de entrada del usuario. * @return La entrada de texto del usuario. */
    public String solicitarEntrada() {
        System.out.print("Introduce acción (R:Revelar, F:Bandera, G:Guardar) y coordenada (Ej: R A1, F C5, G 00): ");
        return scanner.nextLine().toUpperCase().trim();
    }
}