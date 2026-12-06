package secuencial;

import comun.CSVParser;
import java.util.Arrays;

public class CSVParserTest {

    public static void main(String[] args) {

        probar("Registro ordinario",
                "1,2006,25",
                new String[]{"1", "2006", "25"});

        probar("Campo vacío intermedio",
                "1,,25",
                new String[]{"1", "", "25"});

        probar("Campo vacío final",
                "1,2006,",
                new String[]{"1", "2006", ""});

        probar("Campo vacío inicial",
                ",2006,25",
                new String[]{"", "2006", "25"});

        probar("Campos vacíos consecutivos",
                ",,",
                new String[]{"", "", ""});

        probar("Campo entrecomillado",
                "1,\"Mexico\",25",
                new String[]{"1", "Mexico", "25"});

        probar("Coma dentro de comillas",
                "1,\"Mexico, CDMX\",25",
                new String[]{"1", "Mexico, CDMX", "25"});

        probar("Comillas escapadas",
                "1,\"El dijo \"\"hola\"\"\",25",
                new String[]{"1", "El dijo \"hola\"", "25"});

        probar("Campo entrecomillado vacío",
                "1,\"\",25",
                new String[]{"1", "", "25"});

        probar("Registro vacío",
                "",
                new String[]{""});

        probarInvalido("Comillas sin cerrar",
                "1,\"Mexico,25");

        probarInvalido("Comilla inesperada",
                "1,Mex\"ico,25");

        probarInvalido("Caracteres después del cierre",
                "1,\"Mexico\"abc,25");

        probarInvalido("Registro nulo", null);
    }

    private static void probar(
            String nombre,
            String entrada,
            String[] esperado) {

        String[] obtenido = CSVParser.parsear(entrada);

        boolean correcto = Arrays.equals(
                esperado, obtenido);

        System.out.println(nombre + ": "
                + (correcto ? "OK" : "FALLO"));
    }

    private static void probarInvalido(
            String nombre,
            String entrada) {

        try {

            CSVParser.parsear(entrada);

            System.out.println(nombre + ": FALLO");

        } catch (IllegalArgumentException e) {

            System.out.println(nombre + ": OK");
        }
    }
}