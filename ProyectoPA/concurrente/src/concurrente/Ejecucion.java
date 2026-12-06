package concurrente;

import comun.ResultadoParcial;

/**
 * Resultado de una ejecución del Manager: los conteos y estadísticas
 * combinados, más los tiempos medidos.
 *
 * @version 1.0
 */
public class Ejecucion {

    private final ResultadoParcial resultado;
    private final int subarchivos;
    private final int hilos;
    private final double segundosDivision;
    private final double segundosTotales;
    private final int fragmentosFallidos;

    public Ejecucion(ResultadoParcial resultado, int subarchivos, int hilos,
                     double segundosDivision, double segundosTotales, int fragmentosFallidos) {
        this.resultado = resultado;
        this.subarchivos = subarchivos;
        this.hilos = hilos;
        this.segundosDivision = segundosDivision;
        this.segundosTotales = segundosTotales;
        this.fragmentosFallidos = fragmentosFallidos;
    }

    public ResultadoParcial getResultado() { return resultado; }
    public int getSubarchivos()                 { return subarchivos; }
    /** Hilos de plataforma del pool; 0 si se usaron hilos virtuales. */
    public int getHilos()                       { return hilos; }
    public double getSegundosDivision()         { return segundosDivision; }
    public double getSegundosTotales()          { return segundosTotales; }
    public int getFragmentosFallidos()          { return fragmentosFallidos; }
}
