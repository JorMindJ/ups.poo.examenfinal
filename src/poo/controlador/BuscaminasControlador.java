package poo.controlador;

import poo.modelo.Tablero;
import poo.modelo.IPersistencia;
import poo.modelo.BufferedWriterTableroFileManagerTexto;
import buscaminas.modelo.excepciones.CasillaYaUsadaException;
import poo.vista.BuscaminasVistaConsola;
import java.io.IOException;
import java.util.InputMismatchException; 

/**
 * Clase principal que actúa como Controlador en el patrón MVC.
 * Gestiona el flujo del juego, inicializa componentes y traduce la entrada del usuario.
 */

/** * Punto de entrada de la aplicación. * @param args Argumentos de la línea de comandos (no utilizados). */
public class BuscaminasControlador {

    private Tablero modeloTablero;
    private final BuscaminasVistaConsola vista;
    private final IPersistencia gestorPersistencia;
    private boolean juegoTerminado;

    /**
     * Constructor del Controlador. Inicializa la Vista, el Gestor de Persistencia,
     * y el Modelo Tablero, cargando una partida o iniciando una nueva.
     */
    public BuscaminasControlador() {
        this.vista = new BuscaminasVistaConsola();
        // Polimorfismo: La interfaz es implementada por la clase de texto
        this.gestorPersistencia = new BufferedWriterTableroFileManagerTexto();

        // Inicialización y Carga de Partida
        try {
            this.modeloTablero = gestorPersistencia.cargar();
            if (this.modeloTablero == null) {
                // Tablero 10x10 con 10 minas
                this.modeloTablero = new Tablero(10, 10, 10); 
                vista.mostrarMensaje("Iniciando nuevo juego (10x10 con 10 minas).");
            } else {
                vista.mostrarMensaje("Juego cargado desde archivo.");
            }
        } catch (IOException e) {
            vista.mostrarMensaje("Error al intentar cargar la partida: " + e.getMessage());
            this.modeloTablero = new Tablero(10, 10, 10);
        }
        this.juegoTerminado = false;
    }

    /** Inicia el bucle principal del juego hasta que el jugador gane o pierda. */
    public void iniciarJuego() {
        vista.mostrarMensaje("💣 ¡Buscaminas en Consola! 🚩");
        
        while (!juegoTerminado) {
            vista.imprimirTablero(modeloTablero, false); 
            procesarMovimiento(vista.solicitarEntrada()); 
            verificarEstadoJuego();
        }
        
        vista.mostrarMensaje("\n--- FIN DEL JUEGO ---");
        vista.imprimirTablero(modeloTablero, true); // Muestra la solución
    }

    /**
     * Procesa la entrada de texto del usuario (Ej: "R A5") y ejecuta la acción
     * correspondiente en el Modelo.
     * @param input El comando de acción y coordenada introducido por el usuario.
     */
    private void procesarMovimiento(String input) {
        
        if (input.equals("G 00")) {
            guardarJuego();
            return;
        }

        if (input.length() < 3 || (!input.startsWith("R ") && !input.startsWith("F "))) {
            vista.mostrarMensaje("Formato inválido. Use R/F seguido de espacio y coordenada (A1-H10).");
            return;
        }
        
        String accion = input.substring(0, 1);
        String coordenada = input.substring(2);
        
        // Manejo de Excepciones Estándar (InputMismatchException, IndexOutOfBoundsException)
        try {
            char letraFila = coordenada.charAt(0);
            int fila = letraFila - 'A';
            int columna = Integer.parseInt(coordenada.substring(1)) - 1;
            
            if (fila < 0 || fila >= modeloTablero.getNumFilas() || columna < 0 || columna >= modeloTablero.getNumColumnas()) {
                throw new IndexOutOfBoundsException();
            }

            // Llamada al Modelo
            if (accion.equals("R")) {
                boolean minaEncontrada = modeloTablero.revelarCasilla(fila, columna);
                if (minaEncontrada) juegoTerminado = true;
            } else if (accion.equals("F")) {
                modeloTablero.marcarCasilla(fila, columna);
            }
            
        } catch (InputMismatchException | IndexOutOfBoundsException | NumberFormatException e) {
            vista.mostrarMensaje("Error: Coordenada fuera de los límites del tablero o formato inválido.");
        } catch (CasillaYaUsadaException e) {
            // Manejo de Excepción Personalizada
            vista.mostrarMensaje(e.getMessage());
        }
    }
    
    private void verificarEstadoJuego() {
        if (juegoTerminado) {
            vista.mostrarMensaje("\n*** ¡DERROTA! Descubriste una mina. ¡Fin del juego! ***");
        } else if (modeloTablero.verificarVictoria()) {
            juegoTerminado = true;
            vista.mostrarMensaje("\n*** ¡VICTORIA! Has descubierto todas las casillas seguras. ***");
        }
    }
    
    private void guardarJuego() {
        try {
            gestorPersistencia.guardar(modeloTablero);
            vista.mostrarMensaje("Juego guardado exitosamente.");
        } catch (IOException e) {
            vista.mostrarMensaje("Error al guardar: " + e.getMessage());
        }
    }
    /** * Punto de entrada de la aplicación. * @param args Argumentos de la línea de comandos (no utilizados). */
    public static void main(String[] args) {
        // Punto de entrada de la aplicación
        BuscaminasControlador juego = new BuscaminasControlador();
        juego.iniciarJuego();
    }
}