package secuencial;

import comun.CSVFilter;

public class CSVFilterTest {

    public static void main(String[] args){

        String[] registro = {"1", "mexicano", "25"};

        CSVFilter filtro1 = new CSVFilter(2, ">=", "18", true);
        CSVFilter filtro2 = new CSVFilter(2, "<", "18", true);
        CSVFilter filtro3 = new CSVFilter(1, "=", "mexicano", false);
        CSVFilter filtro4 = new CSVFilter(1, "!=", "mexicano", false);
        CSVFilter filtro5 = new CSVFilter(2, "=", "25.0", true);

        System.out.println(filtro1.cumple(registro));
        System.out.println(filtro2.cumple(registro));
        System.out.println(filtro3.cumple(registro));
        System.out.println(filtro4.cumple(registro));
        System.out.println(filtro5.cumple(registro));
    }

}
