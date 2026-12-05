package mx.com.cuh.biblioteca.modulos;

import mx.com.cuh.biblioteca.servicio.CoordinadorCentralCirculacion;
import mx.com.cuh.biblioteca.servicio.ServicioCirculacion;

/**
 * Módulo consumidor 1: opera en el mostrador físico de la biblioteca
 * y obtiene la instancia única de CoordinadorCentralCirculacion.
 */
public class ModuloMostradorPrestamos {
    private final ServicioCirculacion coordinador;

    public ModuloMostradorPrestamos() {
        this.coordinador = CoordinadorCentralCirculacion.obtenerInstancia();
    }

    public int obtenerIdHashInstancia() {
        return System.identityHashCode(coordinador);
    }

    public String prestarEnMostrador(String matriculaLector, String tituloLibro) {
        String folio = coordinador.registrarPrestamo(matriculaLector, tituloLibro, "MOSTRADOR_FISICO");
        System.out.println("   [Mostrador Físico] Préstamo registrado -> " + folio
                + " (ID Instancia: " + obtenerIdHashInstancia() + ")");
        return folio;
    }

    public void ajustarTarifaAdministrativa(int maxLibros, double nuevaMulta) {
        coordinador.actualizarPoliticas(maxLibros, nuevaMulta);
        System.out.println("   [Mostrador Físico] Políticas globales actualizadas -> Máx. libros: "
                + maxLibros + ", Multa diaria: $" + String.format("%.2f", nuevaMulta) + " MXN");
    }
}
