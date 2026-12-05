package comun;

/**
 * Proporciona metodos para medir tiempos de ejecucion
 * y comparar el rendimiento de las estrategias
 * secuencial y concurrente.
 */
public class MedidorRendimiento {

	/**
     	* Obtiene la referencia inicial de tiempo.
     	*
     	* @return Tiempo de referencia en nanosegundos.
     	*/
	public static long iniciar() {

		return System.nanoTime();
	}


	/**
     	* Calcula el tiempo transcurrido desde el inicio.
     	*
     	* @param inicio Referencia obtenida mediante iniciar().
     	* @return Tiempo transcurrido en segundos.
     	*/
	public static double segundosTranscurridos(long inicio) {

		long fin = System.nanoTime();

		return (fin - inicio) / 1_000_000_000.0;
	}


	/**
     	* Calcula la cantidad de registros procesados por segundo.
     	*
     	* @param registros Cantidad de registros procesados.
     	* @param segundos Tiempo de procesamiento.
     	* @return Rendimiento en registros por segundo.
     	* @throws IllegalArgumentException Si los valores
     	*         proporcionados no son validos.
     	*/	

	public static double lineasPorSegundo(long registros, double segundos) {


		if (registros < 0) {

			throw new IllegalArgumentException("La cantidad de registros no puede ser negativa.");	
		}

		validarTiempo(segundos);

		return registros / segundos;
	}


	/**
     	* Calcula la aceleracion de la estrategia concurrente
     	* respecto a la estrategia secuencial.
     	*
     	* @param tiempoSecuencial Tiempo secuencial en segundos.
     	* @param tiempoConcurrente Tiempo concurrente en segundos.
     	* @return Factor de aceleracion.
     	* @throws IllegalArgumentException Si los tiempos
     	*         no son positivos y finitos.
     	*/

	public static double aceleracion(double tiempoSecuencial, double tiempoConcurrente) {

		validarTiempo(tiempoSecuencial);
		validarTiempo(tiempoConcurrente);

		return tiempoSecuencial / tiempoConcurrente;
	}

	/**
     	* Calcula la eficiencia respecto al numero de hilos.
     	*
     	* @param tiempoSecuencial Tiempo secuencial en segundos.
     	* @param tiempoConcurrente Tiempo concurrente en segundos.
     	* @param numeroHilos Cantidad de hilos utilizados.
     	* @return Porcentaje de eficiencia.
     	* @throws IllegalArgumentException Si los valores
     	*         proporcionados no son validos.
     	*/


	public static double eficiencia(double tiempoSecuencial, double tiempoConcurrente, int numeroHilos) {

		if (numeroHilos <= 0) {
			throw new IllegalArgumentException("El numero de hilos debe ser positivo.");
		} 

		double speedup = aceleracion(tiempoSecuencial, tiempoConcurrente);

		return (speedup / numeroHilos) * 100;
	}

	/**
     	* Comprueba que un tiempo sea positivo y finito.
     	*
     	* @param segundos Tiempo que se desea validar.
     	* @throws IllegalArgumentException Si el tiempo es invalido.
     	*/

	private static void validarTiempo(double segundos) {

		if (segundos <= 0 || !Double.isFinite(segundos)) {
			throw new IllegalArgumentException("El tiempo debe ser positivo y finito.");
		}
	}
 		


}