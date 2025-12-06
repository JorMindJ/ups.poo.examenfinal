package poo.modelo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Clase encargada de la persistencia del tablero en un archivo de texto plano.
 * Implementa la lógica para guardar el estado completo del tablero, incluyendo
 * las dimensiones, minas, y el estado de cada casilla (revelada o no).
 */
public class BufferedWriterTableroFileManagerTexto implements IPersistencia {

    // CORRECCIÓN: Usar una ruta absoluta y fiable (directorio de inicio del usuario)
	private static final String NOMBRE_ARCHIVO_TEXTO = "buscaminas_guardado.txt";
       
    /**
     * Constructor por defecto del gestor de persistencia.
     */
    public BufferedWriterTableroFileManagerTexto() {
        // Inicialización, si la hay, o vacío si solo usa el constructor por defecto.
    }

    // -------------------------------------------------------------------------
    // --- Implementación de IPersistencia ---
    // -------------------------------------------------------------------------

    /**
     * Guarda el estado actual del tablero en un archivo de texto.
     * @param tablero El tablero a guardar.
     */
    @Override
    public void guardar(Tablero tablero) {
        int filas = tablero.getNumFilas();
        int columnas = tablero.getNumColumnas();
        Casilla[][] casillas = tablero.getCasillas();

        // Usamos try-with-resources
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(NOMBRE_ARCHIVO_TEXTO))) {

            // 1. Escribir dimensiones y minas totales
            writer.write(filas + " " + columnas);
            writer.newLine();
            writer.write(String.valueOf(tablero.getNumMinas()));
            writer.newLine();

            // 2. Escribir el estado de cada casilla
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    Casilla c = casillas[i][j];
                    
                    // Estado: 'R' (Revelada), 'X' (Marcada), 'O' (Oculta)
                    char esMina = c.isMina() ? 'M' : 'S'; 
                    char estado = 'O';
                    if (c.isRevelada()) {
                        estado = 'R';
                    } else if (c.isMarcada()) {
                        estado = 'X'; 
                    }

                    String linea = String.format("%d %d %c %d %c", 
                        i, 
                        j, 
                        esMina, 
                        c.getNumMinasAlrededor(), 
                        estado);
                    
                    writer.write(linea);
                    writer.newLine();
                }
            }

            System.out.println("Juego guardado exitosamente en " + NOMBRE_ARCHIVO_TEXTO);

        } catch (IOException e) {
            // Relanza la excepción para que sea manejada por el Controlador
            throw new RuntimeException("Error al guardar el tablero en " + NOMBRE_ARCHIVO_TEXTO, e);
        }
    }

    /**
     * Carga el estado del tablero desde el archivo de texto y lo reconstruye.
     * @return El tablero reconstruido, o null si el archivo no existe o hay un error.
     */
    @Override
    public Tablero cargar() throws IOException {
        Tablero tablero = null;

        // Usamos try-with-resources
        try (BufferedReader reader = new BufferedReader(new FileReader(NOMBRE_ARCHIVO_TEXTO))) {
            
            // 1. Leer dimensiones y crear el tablero
            String lineaDimensiones = reader.readLine();
            if (lineaDimensiones == null) return null; 
            
            String[] dim = lineaDimensiones.split(" ");
            int filas = Integer.parseInt(dim[0]);
            int columnas = Integer.parseInt(dim[1]);
            
            // 2. Leer número de minas
            String lineaMinas = reader.readLine();
            int numMinas = Integer.parseInt(lineaMinas);

            // Inicializamos el tablero
            tablero = new Tablero(filas, columnas, 0); 
            tablero.setNumMinas(numMinas); 

            // 3. Reconstruir el estado de cada casilla
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    String lineaCasilla = reader.readLine();
                    if (lineaCasilla == null) {
                        throw new IOException("Error de formato: faltan datos de casillas.");
                    }
                    
                    String[] datos = lineaCasilla.split(" ");
                    
                    if (datos.length != 5) {
                        throw new IOException("Error de formato: datos de casilla incompletos.");
                    }

                    char esMina = datos[2].charAt(0);
                    int numAlrededor = Integer.parseInt(datos[3]);
                    char estado = datos[4].charAt(0);

                    Casilla c = tablero.getCasillas()[i][j];

                    // Reconstruir estado de la casilla
                    c.setMina(esMina == 'M');
                    c.setNumMinasAlrededor(numAlrededor);
                    
                    // Reconstruir estado de revelación/marcado
                    if (estado == 'R') {
                        c.setRevelada(true);
                    } else if (estado == 'X') {
                        // Debemos alternar marcado dos veces si alternarMarcado() se usa en el constructor
                        // pero asumimos que setMina y setNumMinasAlrededor son suficientes
                        c.alternarMarcado(); 
                    }
                }
            }
            
            System.out.println("Juego cargado exitosamente.");
            return tablero;

        } catch (IOException | NumberFormatException e) {
            // Relanzamos la excepción como IOException para que el Controlador la atrape
            // y decida iniciar un nuevo juego.
            throw new IOException("Fallo al cargar o parsear el archivo: " + e.getMessage(), e);
        }
    }
}