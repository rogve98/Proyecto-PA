package concurrente;

import comun.CSVProcessor;
import comun.ResultadoProcesamiento;
import comun.estadistica.Estadigrafo;
import java.io.IOException;

public class Worker implements Runnable {

	private final FragmentoCSV fragmento;
	private final CSVProcessor procesador;
	private final Estadigrafo estadigrafo;

	private ResultadoProcesamiento resultado;
	private Exception error;

	public Worker(FragmentoCSV fragmento, CSVProcessor procesador, Estadigrafo estadigrafo) {

		this.fragmento = fragmento;
		this.procesador = procesador;
		this.estadigrafo = estadigrafo;

	}

	@Override
	public synchronized void run() {

		try {

			resultado = procesador.procesar(fragmento.getRuta(), fragmento.getPrimeraLinea(), estadigrafo);
		}
		catch (Exception e) {

			this.error = e; 
		}
	}

	public synchronized ResultadoProcesamiento getResultado() throws IOException {

		if (error != null) {

			throw new IOException("Error durante el procesamiento", error);
		} 
		if(resultado == null) {

			throw new IOException("El resultado es nulo", error);
		} 
		return resultado;			
		
	}

	public synchronized Estadigrafo getEstadigrafo () {

		return estadigrafo;
	}
	

}
