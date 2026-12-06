package comun;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interacción con el usuario por consola, común a las dos versiones.
 * Vuelve a preguntar cuando un dato es inválido, para que el usuario final
 * nunca tenga que modificar el código.
 *
 * @version 1.0
 */
public class Consola {

    private final Scanner entrada;

    public Consola(Scanner entrada) {
        this.entrada = entrada;
    }

    /**
     * Lee una línea. Si se terminó la entrada (por ejemplo, Ctrl+D o Ctrl+Z),
     * lanza IllegalStateException para que el programa termine ordenadamente.
     */
    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        try {
            return entrada.nextLine().strip();
        } catch (NoSuchElementException e) {
            throw new IllegalStateException("Se terminó la entrada del usuario.", e);
        }
    }

    /** Pide la ruta de un archivo CSV existente y legible. */
    public Path pedirArchivo() {
        while (true) {
            String texto = quitarComillas(leerLinea("Ruta del archivo CSV: "));
            try {
                Path ruta = Path.of(texto);
                if (Files.isRegularFile(ruta) && Files.isReadable(ruta)) {
                    return ruta;
                }
                System.out.println("  No existe o no se puede leer: " + ruta.toAbsolutePath());
            } catch (InvalidPathException e) {
                System.out.println("  Ruta inválida: " + e.getMessage());
            }
        }
    }

    /**
     * Muestra las columnas del archivo y pide las columnas de interés y el
     * criterio hasta que ambos sean válidos.
     */
    public Consulta pedirConsulta(Path archivo) throws IOException {
        String[] encabezado = Consulta.leerEncabezado(archivo);
        mostrarColumnas(encabezado);

        while (true) {
            String columnas = leerLinea("Columnas de interés (ej. 1, 3, 5  o  *): ");
            try {
                ColumnSelectorParser.parsear(columnas, encabezado.length);
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
                continue;
            }
            while (true) {
                String criterio = leerLinea(
                        "Criterio de búsqueda (ej. col1 <= 18; Enter = sin filtro): ");
                try {
                    return Consulta.crear(archivo, encabezado, columnas, criterio);
                } catch (IllegalArgumentException e) {
                    System.out.println("  " + e.getMessage());
                    System.out.println("  Formato: colN operador valor (operadores: = != > < >= <=);"
                            + " el texto va entre comillas, ej. col2 = \"mexicano\".");
                }
            }
        }
    }

    /**
     * Solicita y valida el directorio donde se almacenarán
     * los resultados del procesamiento.
     *
     * Si el usuario no proporciona una ruta, utiliza como
     * directorio predeterminado la carpeta del archivo
     * de entrada.
     *
     * Crea el directorio si no existe y comprueba que sea
     * un directorio válido con permisos de escritura.
     *
     * Si la ruta es inválida o no se puede utilizar,
     * vuelve a solicitarla al usuario.
     *
     * @param archivo ruta del archivo CSV de entrada.
     * @return ruta del directorio de salida validado.
     * @throws IllegalStateException si se interrumpe la
     *         entrada de datos del usuario.
     * @throws SecurityException si existen restricciones
     *         de seguridad sobre el sistema de archivos.
     */
    public Path pedirCarpetaSalida(Path archivo) {

        Path porOmision =
                archivo.toAbsolutePath().getParent();

        while (true) {

            String texto = quitarComillas(leerLinea(
                    "Carpeta para los resultados [Enter = "
                            + porOmision + "]: "));

            try {

                Path carpeta = texto.isEmpty()
                        ? porOmision
                        : Path.of(texto);

                Files.createDirectories(carpeta);

                if (Files.isDirectory(carpeta)
                        && Files.isWritable(carpeta)) {

                    return carpeta;
                }

                System.out.println(
                        "No se puede escribir en "
                                + carpeta.toAbsolutePath());

            } catch (InvalidPathException | IOException e) {

                System.out.println(
                        "Carpeta inválida: "
                                + e.getMessage());
            }
        }
    }

    /** Pide un entero en [min, max]; Enter devuelve el valor por omisión. */
    public int pedirEntero(String mensaje, int porOmision, int min, int max) {
        while (true) {
            String texto = leerLinea(mensaje + " [Enter = " + porOmision + "]: ");
            if (texto.isEmpty()) {
                return porOmision;
            }
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a preguntar
            }
            System.out.printf("  Escribe un entero entre %d y %d.%n", min, max);
        }
    }

    /** Pregunta sí o no; Enter devuelve el valor por omisión. */
    public boolean pedirSiNo(String mensaje, boolean porOmision) {
        while (true) {
            String texto = leerLinea(mensaje + (porOmision ? " (S/n): " : " (s/N): "))
                    .toLowerCase();
            if (texto.isEmpty()) {
                return porOmision;
            }
            if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("no")) {
                return false;
            }
            System.out.println("  Responde s o n.");
        }
    }

    /** Lista las columnas numeradas desde 1, en varias por renglón. */
    public static void mostrarColumnas(String[] encabezado) {
        System.out.println("\nColumnas del archivo (" + encabezado.length + "):");
        StringBuilder renglon = new StringBuilder();
        for (int i = 0; i < encabezado.length; i++) {
            String celda = String.format("%3d %-22s", i + 1, encabezado[i]);
            if (renglon.length() + celda.length() > 100) {
                System.out.println(renglon);
                renglon.setLength(0);
            }
            renglon.append(celda);
        }
        System.out.println(renglon);
        System.out.println();
    }

    /** Permite pegar rutas entre comillas, como las copia Windows. */
    private static String quitarComillas(String texto) {
        if (texto.length() >= 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
            return texto.substring(1, texto.length() - 1);
        }
        return texto;
    }
}
