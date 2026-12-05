package mx.com.cuh.biblioteca.modulos;

import mx.com.cuh.biblioteca.servicio.CoordinadorCentralCirculacion;
import mx.com.cuh.biblioteca.servicio.ServicioCirculacion;

/**
 * Módulo consumidor 2: opera desde el portal web digital
 * compartiendo exactamente la misma instancia y estado del coordinador.
 */
public class ModuloPortalDigital {
    private final ServicioCirculacion coordinador;

    public ModuloPortalDigital() {
        this.coordinador = CoordinadorCentralCirculacion.obtenerInstancia();
    }

    public int obtenerIdHashInstancia() {
        return System.identityHashCode(coordinador);
    }

    public String prestarEnLinea(String matriculaLector, String tituloLibro) {
        String folio = coordinador.registrarPrestamo(matriculaLector, tituloLibro, "PORTAL_DIGITAL");
        System.out.println("   [Portal Digital]   Préstamo registrado -> " + folio
                + " (ID Instancia: " + obtenerIdHashInstancia()
                + " | Multa vigente vista: $" + String.format("%.2f", coordinador.obtenerMultaDiariaMxn()) + " MXN)");
        return folio;
    }
}
