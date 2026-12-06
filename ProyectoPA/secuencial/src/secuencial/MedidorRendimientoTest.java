package secuencial;

import comun.MedidorRendimiento;

public class MedidorRendimientoTest {

    public static void main(String[] args)
            throws InterruptedException {

        double tiempoSecuencial = 120;
        double tiempoConcurrente = 60;

        int hilos = 4;
        long registros = 12000;

        double rendimientoSecuencial =
                MedidorRendimiento.lineasPorSegundo(
                        registros, tiempoSecuencial);

        double rendimientoConcurrente =
                MedidorRendimiento.lineasPorSegundo(
                        registros, tiempoConcurrente);

        double speedup = MedidorRendimiento.aceleracion(
                tiempoSecuencial, tiempoConcurrente);

        double eficiencia = MedidorRendimiento.eficiencia(
                tiempoSecuencial, tiempoConcurrente, hilos);

        System.out.println("Rendimiento secuencial: "
                + rendimientoSecuencial);

        System.out.println("Rendimiento concurrente: "
                + rendimientoConcurrente);

        System.out.println("Aceleracion: " + speedup);

        System.out.println("Eficiencia: " + eficiencia + "%");

        System.out.println("Rendimiento secuencial correcto: "
                + (rendimientoSecuencial == 100));

        System.out.println("Rendimiento concurrente correcto: "
                + (rendimientoConcurrente == 200));

        System.out.println("Aceleracion correcta: "
                + (speedup == 2));

        System.out.println("Eficiencia correcta: "
                + (eficiencia == 50));

        long inicio = MedidorRendimiento.iniciar();

        Thread.sleep(100);

        double segundos =
                MedidorRendimiento.segundosTranscurridos(inicio);

        System.out.println("Tiempo medido: " + segundos);

        System.out.println("Medicion correcta: "
                + (segundos > 0));

	// Prueba de registros negativos

        try {
            MedidorRendimiento.lineasPorSegundo(-100, 10);
            System.out.println("Registros negativos: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Registros negativos: true");
        }

        // Prueba de tiempo igual a cero

        try {
            MedidorRendimiento.lineasPorSegundo(100, 0);
            System.out.println("Tiempo cero: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Tiempo cero: true");
        }

        // Prueba de tiempo negativo

        try {
            MedidorRendimiento.aceleracion(120, -60);
            System.out.println("Tiempo negativo: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Tiempo negativo: true");
        }

        // Prueba de cantidad incorrecta de hilos

        try {
            MedidorRendimiento.eficiencia(120, 60, 0);
            System.out.println("Hilos invalidos: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Hilos invalidos: true");
        }

        // Prueba de tiempo infinito

        try {
            MedidorRendimiento.lineasPorSegundo(
                    100, Double.POSITIVE_INFINITY);
            System.out.println("Tiempo infinito: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Tiempo infinito: true");
        }

        // Prueba de NaN

        try {
            MedidorRendimiento.lineasPorSegundo(
                    100, Double.NaN);
            System.out.println("Tiempo NaN: false");
        } catch (IllegalArgumentException e) {
            System.out.println("Tiempo NaN: true");
        }

        // Pruebas de casos especiales validos

        System.out.println("Cero registros: "
                + (MedidorRendimiento.lineasPorSegundo(0, 10) == 0));

        System.out.println("Concurrente mas lento: "
                + (MedidorRendimiento.aceleracion(60, 120) == 0.5));	
    }
}