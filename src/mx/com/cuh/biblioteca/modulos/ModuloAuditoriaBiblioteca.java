package mx.com.cuh.biblioteca.modulos;

import mx.com.cuh.biblioteca.servicio.CoordinadorCentralCirculacion;
import mx.com.cuh.biblioteca.servicio.ServicioCirculacion;

/**
 * Módulo consumidor 3: audita el estado consolidado del servicio único
 * y verifica que todos los registros provengan de la misma instancia compartida.
 */
public class ModuloAuditoriaBiblioteca {
    private final ServicioCirculacion coordinador;

    public ModuloAuditoriaBiblioteca() {
        this.coordinador = CoordinadorCentralCirculacion.obtenerInstancia();
    }

    public int obtenerIdHashInstancia() {
        return System.identityHashCode(coordinador);
    }

    public void imprimirReporteConsolidado() {
        System.out.println("   [Auditoría Central] ID Instancia: " + obtenerIdHashInstancia());
        System.out.println("   [Auditoría Central] Política vigente -> Máx. libros/lector: "
                + coordinador.obtenerMaximoLibrosPorLector()
                + " | Multa diaria: $" + String.format("%.2f", coordinador.obtenerMultaDiariaMxn()) + " MXN");
        System.out.println("   [Auditoría Central] Total de folios emitidos: "
                + coordinador.obtenerTotalPrestamosRegistrados());
        for (String linea : coordinador.obtenerHistorialPrestamos()) {
            System.out.println("      * " + linea);
        }
    }
}
