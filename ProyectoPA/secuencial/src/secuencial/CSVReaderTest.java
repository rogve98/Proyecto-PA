package secuencial;

import comun.CSVReader;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.util.Arrays;

public class CSVReaderTest {

    public static void main(String[] args){
        pruebaEncabezado();
    }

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
}
