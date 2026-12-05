package mx.com.cuh.biblioteca;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import mx.com.cuh.biblioteca.modulos.ModuloAuditoriaBiblioteca;
import mx.com.cuh.biblioteca.modulos.ModuloMostradorPrestamos;
import mx.com.cuh.biblioteca.modulos.ModuloPortalDigital;
import mx.com.cuh.biblioteca.servicio.CoordinadorCentralCirculacion;

/**
 * Demostración ejecutiva del patrón Singleton:
 * 1. Verifica identidad única entre distintas referencias y módulos.
 * 2. Verifica estado compartido (folios consecutivos, cuota por lector y políticas).
 * 3. Verifica seguridad ante concurrencia con múltiples hilos simultáneos.
 */
public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("=========================================================================");
        System.out.println(" DEMOSTRACIÓN DE SINGLETON: COORDINADOR CENTRAL DE CIRCULACIÓN BIBLIOTECA");
        System.out.println("=========================================================================\n");

        // 1. VERIFICACIÓN DE IDENTIDAD ENTRE MÓDULOS INDEPENDIENTES
        System.out.println("[Fase 1] Verificando identidad única entre módulos del sistema...");
        ModuloMostradorPrestamos moduloMostrador = new ModuloMostradorPrestamos();
        ModuloPortalDigital moduloDigital = new ModuloPortalDigital();
        ModuloAuditoriaBiblioteca moduloAuditoria = new ModuloAuditoriaBiblioteca();

        CoordinadorCentralCirculacion refA = CoordinadorCentralCirculacion.obtenerInstancia();
        CoordinadorCentralCirculacion refB = CoordinadorCentralCirculacion.obtenerInstancia();

        System.out.println("   * ¿refA == refB?                     " + (refA == refB));
        System.out.println("   * IdentityHashCode Mostrador:        " + moduloMostrador.obtenerIdHashInstancia());
        System.out.println("   * IdentityHashCode Portal Digital:   " + moduloDigital.obtenerIdHashInstancia());
        System.out.println("   * IdentityHashCode Auditoría:        " + moduloAuditoria.obtenerIdHashInstancia());
        System.out.println();

        // 2. VERIFICACIÓN DE ESTADO COMPARTIDO ENTRE MÓDULOS
        System.out.println("[Fase 2] Ejecutando operaciones en distintos módulos sobre el estado compartido...");
        moduloMostrador.prestarEnMostrador("MAT-2026-01", "Cien años de soledad");
        moduloMostrador.ajustarTarifaAdministrativa(2, 18.50);
        moduloDigital.prestarEnLinea("MAT-2026-01", "Arquitectura Limpia");

        // Comprobación de regla compartida: el lector MAT-2026-01 ya alcanzó el límite de 2 libros (1 físico + 1 digital)
        try {
            System.out.println("   [Portal Digital]   Intentando tercer préstamo para MAT-2026-01 (límite compartido = 2)...");
            moduloDigital.prestarEnLinea("MAT-2026-01", "Código Limpio");
        } catch (IllegalStateException ex) {
            System.out.println("   -> Regla compartida aplicada correctamente: " + ex.getMessage());
        }
        System.out.println();

        // 3. VERIFICACIÓN DE CONCURRENCIA CON MÚLTIPLES HILOS SIMULTÁNEOS
        System.out.println("[Fase 3] Probando acceso concurrente con 6 hilos simultáneos...");
        int numeroHilos = 6;
        ExecutorService ejecutor = Executors.newFixedThreadPool(numeroHilos);
        List<Callable<Integer>> tareas = new ArrayList<>();

        for (int i = 1; i <= numeroHilos; i++) {
            final int indiceHilo = i;
            tareas.add(() -> {
                CoordinadorCentralCirculacion instanciaHilo = CoordinadorCentralCirculacion.obtenerInstancia();
                instanciaHilo.registrarPrestamo(
                        "MAT-CONC-" + indiceHilo,
                        "Libro Concurrente #" + indiceHilo,
                        "HILO-" + indiceHilo);
                return System.identityHashCode(instanciaHilo);
            });
        }

        List<Future<Integer>> resultados = ejecutor.invokeAll(tareas);
        ejecutor.shutdown();

        Set<Integer> hashesObservados = Collections.synchronizedSet(new HashSet<>());
        for (Future<Integer> futuro : resultados) {
            hashesObservados.add(futuro.get());
        }

        System.out.println("   * Hilos ejecutados simultáneamente:  " + numeroHilos);
        System.out.println("   * Instancias distintas creadas:      " + hashesObservados.size()
                + " (Hash único: " + hashesObservados.iterator().next() + ")");
        System.out.println();

        // 4. REPORTE FINAL CONSOLIDADO EN AUDITORÍA
        System.out.println("[Fase 4] Reporte consolidado del estado compartido en Auditoría:");
        moduloAuditoria.imprimirReporteConsolidado();
    }
}
