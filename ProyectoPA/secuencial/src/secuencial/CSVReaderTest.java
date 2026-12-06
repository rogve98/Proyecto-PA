package secuencial;

import comun.CSVReader;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.util.Arrays;

/**
 * Clase de pruebas funcionales de CSVReader.
 *
 * Verifica el comportamiento del lector de archivos CSV
 * mediante casos de prueba controlados, sin utilizar
 * bibliotecas externas.
 *
 * Evalúa la lectura de registros, el encapsulamiento,
 * la conservación de espacios vacíos, la propagación
 * de excepeciones y cierre de recursos.
 *
 * Permite realizar pruebas de regresión ante modificaciones
 * en la implementación de CSVReader.
 *
 * @version 1.0
 */

public class CSVReaderTest {

    public static void main(String[] args){

        System.out.println("\n--- PRUEBA 1: ENCABEZADO ---");
        pruebaEncabezado();

        System.out.println("\n--- PRUEBA 2: ENCAPSULAMIENTO ---");
        pruebaEncapsulamiento();

        System.out.println("\n--- PRUEBA 3: LECTURA ---");
        pruebaLectura();

        System.out.println("\n--- PRUEBA 4: CAMPOS VACÍOS ---");
        pruebaCamposVacios();

        System.out.println("\n--- PRUEBA 5: SOLO ENCABEZADO ---");
        pruebaSoloEncabezado();

        System.out.println("\n--- PRUEBA 6: ARCHIVO VACÍO ---");
        pruebaArchivoVacio();

        System.out.println("\n--- PRUEBA 7: ARCHIVO INEXISTENTE ---");
        pruebaArchivoInexistente();

        System.out.println("\n--- PRUEBA 8: CIERRE ---");
        pruebaCierre();

        System.out.println("\n--- PRUEBA 9: NUMERO LINEA ---");
        pruebaNumeroLinea();
    }

    /**
     * Verifica la obtención del encabezado y el número de columnas.
     */
    public static void pruebaEncabezado(){

        Path ruta = Path.of("../data/test_valido.csv");

        try (CSVReader lector = new CSVReader(ruta)) {

            String[] esperado = {"ID", "ANIO", "SUSTANCIA"};
            String[] obtenido = lector.getEncabezado();

            boolean encabezadoCorrecto =
                    Arrays.equals(esperado, obtenido);

            boolean columnasCorrectas =
                    lector.getNumeroColumnas() == 3;

            System.out.println("Encabezado: " + Arrays.toString(obtenido));
            System.out.println("Encabezado correcto: " + encabezadoCorrecto);
            System.out.println("Columnas correctas: " + columnasCorrectas);
        } catch (IOException e) {
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    public static void pruebaEncapsulamiento() {

        Path ruta = Path.of("../data/test_valido.csv");

        try (CSVReader lector = new CSVReader(ruta)) {

            String[] copia = lector.getEncabezado();
            copia[0] = "MODIFICADO";

            System.out.println("Copia modificada: " + Arrays.toString(copia));
            System.out.println("Encabezado interno: " + Arrays.toString(lector.getEncabezado()));

            boolean correcto = lector.getEncabezado()[0].equals("ID");

            System.out.println("Encapsulamiento correcto: " + correcto);
        } catch (IOException e) {
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    public static void pruebaLectura() {

        Path ruta = Path.of("../data/test_valido.csv");

        try (CSVReader lector = new CSVReader(ruta)){

            String[][] esperados = {
                    {"1", "2006", "2"},
                    {"2", "2007", "4"},
                    {"3", "2008", "2"}
            };

            for (int i = 0; i < esperados.length; i++){

                String[] obtenido = lector.leerRegistro();

                boolean correcto = Arrays.equals(esperados[i], obtenido);

                System.out.println("Registro " + (i + 1)
                        + ": " + Arrays.toString(obtenido)
                        + " | Correcto: " + correcto);
            }

            boolean finArchivo = lector.leerRegistro() == null;

            System.out.println("Fin del archivo: " + finArchivo);
        } catch (IOException e){
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    public static void pruebaCamposVacios() {

        Path ruta = Path.of("../data/test_campos_vacios.csv");

        try (CSVReader lector = new CSVReader(ruta)){

            String[][] esperados = {
                    {"1", "", "2"},
                    {"2", "2007", ""},
                    {"3", "", ""}
            };

            for (int i = 0; i < esperados.length; i++){

                String[] registro = lector.leerRegistro();

                System.out.println("Registro " + (i + 1)
                        + ": " + Arrays.toString(registro));
                System.out.println("Correcto: " +
                        Arrays.equals(esperados[i], registro));
            }
        } catch (IOException e){
            System.err.println("Prueba fallida: " + e.getMessage());
        }
    }

    public static void pruebaSoloEncabezado(){

        Path ruta = Path.of("../data/test_encabezado.csv");

        try (CSVReader lector = new CSVReader(ruta)){

            System.out.println("Columnas: " + lector.getNumeroColumnas());
            System.out.println("Sin registros: " + (lector.leerRegistro() == null));
        } catch (IOException e){
            System.err.println("Prueba fallida:" + e.getMessage());
        }
    }

    public static void pruebaArchivoVacio(){
        Path ruta = Path.of("../data/test_vacio.csv");

        try (CSVReader lector = new CSVReader(ruta)){

            System.out.println("Prueba fallida: Se esperaba una IOException");
        } catch (IOException e){

            boolean correcto = "El archivo esta vacío.".equals(e.getMessage());

            System.out.println("Excepcion: " + e.getMessage());
            System.out.println("Prueba correcta: " + correcto);
        }
    }

    public static void pruebaArchivoInexistente() {

        Path ruta = Path.of("../data/inexistente.csv");

        try (CSVReader lector = new CSVReader(ruta)){

            System.out.println("Prueba fallida.");
        } catch (NoSuchFileException e){

            System.out.println("Prueba correcta: " +
                    "NoSuchFileException capturada.");
        } catch (IOException e){

            System.out.println("Prueba fallida: " +
                    "tipo de excepción inesperada.");
        }
    }

    public static void pruebaCierre(){

        Path ruta = Path.of("../data/test_valido.csv");

        CSVReader lector;

        try {
            lector = new CSVReader(ruta);

            try (lector) {
                System.out.println("Lector abierto correctamente.");
            }
        } catch (IOException e){
            System.err.println("Prueba fallida durante apertura o cierre.");
            return;
        }

        try {
            lector.leerRegistro();

            System.out.println("Prueba fallida: " +
                    "el lector sigue abierto.");
        } catch (IOException e) {

            System.out.println("Prueba correcta: " +
                    "no se puede leer después del cierre.");
            System.out.println("Excepción: " + e.getMessage());
        }
    }

    private static void pruebaNumeroLinea() {

        Path ruta = Path.of("../data/test_valido.csv");

        try (CSVReader lector = new CSVReader(ruta)) {

            boolean encabezado =
                    lector.getNumeroLinea() == 1;

            lector.leerRegistro();

            boolean primerRegistro =
                    lector.getNumeroLinea() == 2;

            boolean contenidoOriginal =
                    "1,2006,2".equals(lector.getUltimaLinea());

            lector.leerRegistro();

            boolean segundoRegistro =
                    lector.getNumeroLinea() == 3;

            boolean resultado = encabezado
                    && primerRegistro
                    && contenidoOriginal
                    && segundoRegistro;

            System.out.println(
                    "Numeración de líneas: "
                            + (resultado ? "OK" : "FALLO")
            );
        } catch (IOException e) {
            System.out.println("Numeración de líneas: FALLO");
            System.out.println(e.getMessage());
        }
    }


}
