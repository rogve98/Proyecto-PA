package secuencial;

import comun.CSVWriter;
import java.io.IOException;
import java.nio.file.Path;
import comun.CSVReader;
import java.util.Arrays;

public class CSVWriterTest {

    public static void main(String[] args) {

        Path ruta = Path.of("../data/test_escritura.csv");

        String[] encabezado = {"ID", "ANIO", "SUSTANCIA"};

        String[] registro1 = {"1", "", "2"};

        String[] registro2 = {"2", "2007", ""};

	try (CSVWriter salida = new CSVWriter(ruta)) {
	
	salida.escribirEncabezado(encabezado);

	salida.escribirRegistro(registro1);

	salida.escribirRegistro(registro2);

	} catch (IOException e) {

	System.out.println(e.getMessage());

	return;

	}

	System.out.println("Archivo escrito correctamente.");
	
	try (CSVReader lector = new CSVReader (ruta)) {
	
		boolean encabezadoCorrecto = 
			Arrays.equals(encabezado, lector.getEncabezado());

		boolean registro1Correcto =
			Arrays.equals(registro1, lector.leerRegistro());

		boolean registro2Correcto =
			Arrays.equals(registro2, lector.leerRegistro());

		boolean finArchivo =
			lector.leerRegistro() == null;

		System.out.println("Encabezado correcto: " + encabezadoCorrecto);
		System.out.println("Registro 1 correcto: " + registro1Correcto);
		System.out.println("Registro 2 correcto: " + registro2Correcto);
		System.out.println("Fin de archivo correcto: " + finArchivo);


	} catch (IOException e) {

		System.out.println(e.getMessage());

	}
    }
}