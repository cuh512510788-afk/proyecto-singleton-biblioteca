package mx.com.cuh.biblioteca.servicio;

import java.util.List;

/**
 * Interfaz de dominio que define las operaciones del servicio central
 * de circulación bibliográfica, permitiendo desacoplar a los módulos consumidores.
 */
public interface ServicioCirculacion {
    String registrarPrestamo(String matriculaLector, String tituloLibro, String canalOrigen);

    void actualizarPoliticas(int nuevoMaximoLibrosPorLector, double nuevaMultaDiariaMxn);

    int obtenerMaximoLibrosPorLector();

    double obtenerMultaDiariaMxn();

    int obtenerTotalPrestamosRegistrados();

    List<String> obtenerHistorialPrestamos();
}
