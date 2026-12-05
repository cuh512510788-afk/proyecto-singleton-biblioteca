package mx.com.cuh.biblioteca.servicio;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patrón Singleton (Initialization-on-Demand Holder + Concurrencia Segura):
 * Garantiza una única instancia compartida durante todo el ciclo de vida de la JVM,
 * tanto en ejecución secuencial como bajo acceso concurrente de múltiples hilos.
 */
public final class CoordinadorCentralCirculacion implements ServicioCirculacion {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Estado compartido controlado de forma segura ante concurrencia
    private final AtomicInteger consecutivoFolio;
    private final ConcurrentHashMap<String, List<String>> prestamosPorLector;
    private final List<String> bitacoraGlobalPrestamos;

    private volatile int maximoLibrosPorLector;
    private volatile double multaDiariaMxn;

    /**
     * Constructor privado: bloquea cualquier intento de instanciación externa con 'new'.
     */
    private CoordinadorCentralCirculacion() {
        this.consecutivoFolio = new AtomicInteger(0);
        this.prestamosPorLector = new ConcurrentHashMap<>();
        this.bitacoraGlobalPrestamos = Collections.synchronizedList(new ArrayList<>());
        this.maximoLibrosPorLector = 3;
        this.multaDiariaMxn = 10.00;
    }

    /**
     * Holder estático cargado perezosamente por la JVM en el primer acceso.
     * Garantiza seguridad de hilos sin sobrecarga de sincronización en lecturas posteriores.
     */
    private static class ContenedorInstancia {
        private static final CoordinadorCentralCirculacion INSTANCIA = new CoordinadorCentralCirculacion();
    }

    /**
     * Punto de acceso global único al Singleton.
     */
    public static CoordinadorCentralCirculacion obtenerInstancia() {
        return ContenedorInstancia.INSTANCIA;
    }

    @Override
    public synchronized String registrarPrestamo(String matriculaLector, String tituloLibro, String canalOrigen) {
        if (matriculaLector == null || matriculaLector.isBlank() || tituloLibro == null || tituloLibro.isBlank()) {
            throw new IllegalArgumentException("La matrícula del lector y el título del libro son obligatorios.");
        }

        List<String> prestamosActuales = prestamosPorLector.computeIfAbsent(
                matriculaLector.trim(), k -> new ArrayList<>());

        if (prestamosActuales.size() >= maximoLibrosPorLector) {
            throw new IllegalStateException("Límite global alcanzado para el lector [" + matriculaLector
                    + "]: ya tiene " + prestamosActuales.size() + " de " + maximoLibrosPorLector + " libros permitidos.");
        }

        int numero = consecutivoFolio.incrementAndGet();
        String folio = String.format("PREST-2026-%04d", numero);
        String registro = String.format("%s | Lector: %s | Libro: \"%s\" | Canal: %s | Hora: %s",
                folio,
                matriculaLector.trim(),
                tituloLibro.trim(),
                canalOrigen,
                LocalDateTime.now().format(FORMATO_HORA));

        prestamosActuales.add(folio);
        bitacoraGlobalPrestamos.add(registro);
        return folio;
    }

    @Override
    public synchronized void actualizarPoliticas(int nuevoMaximoLibrosPorLector, double nuevaMultaDiariaMxn) {
        if (nuevoMaximoLibrosPorLector <= 0 || nuevaMultaDiariaMxn < 0) {
            throw new IllegalArgumentException("Los parámetros de política deben ser positivos.");
        }
        this.maximoLibrosPorLector = nuevoMaximoLibrosPorLector;
        this.multaDiariaMxn = nuevaMultaDiariaMxn;
    }

    @Override
    public int obtenerMaximoLibrosPorLector() {
        return maximoLibrosPorLector;
    }

    @Override
    public double obtenerMultaDiariaMxn() {
        return multaDiariaMxn;
    }

    @Override
    public int obtenerTotalPrestamosRegistrados() {
        return consecutivoFolio.get();
    }

    @Override
    public List<String> obtenerHistorialPrestamos() {
        synchronized (bitacoraGlobalPrestamos) {
            return List.copyOf(bitacoraGlobalPrestamos);
        }
    }
}
