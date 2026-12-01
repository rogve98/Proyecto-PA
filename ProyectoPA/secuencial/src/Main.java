package secuencial;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;

public class Main {

  public static void main(String[] args){

    Path ruta = Path.of("../data/teds_test.csv");

    long contador = 0;

    try (BufferedReader lector =
            Files.newBufferedReader(
                    ruta, StandardCharsets.UTF_8)){

      String encabezado = lector.readLine();

      System.out.println("Encabezado:");
      System.out.println(encabezado);

      String linea;

      while ((linea = lector.readLine()) != null) {
        contador++;
      }

      System.out.println("Registros: " + contador);
    }
    catch (NoSuchFileException e) {
      System.err.println("El archivo no existe: " + e.getFile());
    } catch (AccessDeniedException e) {
      System.err.println("Acceso denegado: " + e.getMessage());
    } catch (FileSystemException e) {
      System.err.println("Error del sistema de archivos: " + e.getMessage());
    } catch (IOException e){
      System.err.println("Error de entrada/salida: " + e.getMessage());
    } catch (SecurityException e){
      System.err.println("Error de seguridad: " + e.getMessage());
    }
  }
}