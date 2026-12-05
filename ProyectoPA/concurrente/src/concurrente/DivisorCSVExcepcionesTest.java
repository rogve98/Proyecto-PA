package concurrente;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;

public class DivisorCSVExcepcionesTest {

    public static void main(String[] args) {

        DivisorCSV divisor = new DivisorCSV();

        Path ruta = Path.of("../data/teds_test.csv");

        try {

            Path carpeta = divisor.crearCarpetaTemporal();
            try {

                // Prueba 1: cero fragmentos

                try {

                    divisor.dividir(ruta, 0, carpeta);

                    System.out.println("Prueba 1: false");

                } catch (IllegalArgumentException e) {

                    System.out.println("Prueba 1: true");
                }

                // Prueba 2: cantidad negativa

                try {

                    divisor.dividir(ruta, -4, carpeta);

                    System.out.println("Prueba 2: false");

                } catch (IllegalArgumentException e) {

                    System.out.println("Prueba 2: true");
                }

                // Prueba 3: archivo inexistente

                Path inexistente =
                        carpeta.resolve("inexistente.csv");

                try {

                    divisor.dividir(inexistente, 4, carpeta);

                    System.out.println("Prueba 3: false");

                } catch (IOException e) {

                    System.out.println("Prueba 3: true");
                }

                // Prueba 4: archivo vacio

                Path vacio = carpeta.resolve("vacio.csv");

                Files.createFile(vacio);

                try {

                    divisor.dividir(vacio, 4, carpeta);

                    System.out.println("Prueba 4: false");

                } catch (IOException e) {

                    System.out.println("Prueba 4: true");
                }

		// Prueba 5: archivo con solo encabezado

		Path soloEncabezado = carpeta.resolve("encabezado.csv");

		Files.writeString(soloEncabezado, "ID,ANIO\n");

		System.out.println("Prueba 5: " + divisor.dividir(soloEncabezado, 4, carpeta).isEmpty());

		// Prueba 6: más fragmentos que registros

		Path pequeno = carpeta.resolve("pequeno.csv");

		Files.writeString(pequeno, "ID,ANIO\n1,2006\n2,2007\n");

		System.out.println("Prueba 6: " + (divisor.dividir(pequeno, 4, carpeta).size() == 2));

		// Prueba 7 proteger carpetas ajenass

		Path carpetaAjena = Files.createTempDirectory("prueba-ajena-");

		try {

			divisor.eliminarTemporales(carpetaAjena);

			System.out.println("Prueba 7: false");
		} catch (IllegalArgumentException e) {

			System.out.println("Prueba 7: " + Files.exists(carpetaAjena));
		} finally {
	
			Files.deleteIfExists(carpetaAjena);
		}
            } finally {

                divisor.eliminarTemporales(carpeta);
            }

            System.out.println("Carpeta eliminada: "
                    + !Files.exists(carpeta));

        } catch (IOException e) {

            System.out.println(e.getMessage());
        }
    }
}