# Sistema de Gestión de Biblioteca — Caso de Uso con Patrón Singleton

## 1. Problema y Caso de Uso
En un sistema de gestión de biblioteca, distintos módulos operativos —como el **Módulo de Mostrador Presencial**, el **Módulo de Portal Digital** y el **Módulo de Auditoría y Consultas**— necesitan interactuar con un **Coordinador Central de Circulación y Políticas de Préstamo** (`CoordinadorCentralCirculacion`).

Por decisión explícita del dominio bibliotecario, debe existir **una única instancia compartida** de este coordinador durante todo el ciclo de vida de la aplicación debido a tres reglas críticas de negocio:
1. **Unicidad de folios consecutivos:** Todos los préstamos generados en cualquier punto de atención deben recibir un identificador único y secuencial (`PREST-2026-0001`, `PREST-2026-0002`, ...) sin colisiones.
2. **Consistencia de políticas globales:** Parámetros operativos como el límite máximo de préstamos simultáneos por lector y la tarifa de multa diaria deben mantenerse sincronizados en tiempo real para todos los módulos.
3. **Control centralizado de préstamos activos:** Si un lector solicita libros tanto en mostrador físico como en portal digital, ambos módulos deben consultar y actualizar el mismo registro compartido de préstamos activos para evitar exceder su cuota.

Si cada módulo instanciara su propio coordinador (`new CoordinadorCentralCirculacion()`), se producirían estados divididos, duplicación de folios e incumplimiento de las políticas de circulación.

El caso de uso **Coordinar Circulación y Políticas Compartidas de Biblioteca** aplica el patrón creacional **Singleton** con soporte seguro para **ejecución concurrente**.

---

## 2. Patrón Aplicado: Singleton (Instancia Única)
Se implementó el patrón creacional **Singleton** utilizando el enfoque **Initialization-on-Demand Holder (Bill Pugh Singleton)** combinado con estructuras concurrentes de Java (`AtomicInteger`, `ConcurrentHashMap` y atributos `volatile`):

* **Singleton (`CoordinadorCentralCirculacion`):**
  * **Constructor privado (`private CoordinadorCentralCirculacion()`):** Impide la instanciación directa con `new` desde cualquier clase externa.
  * **Clase interna estática contenedora (`private static class ContenedorInstancia`):** Mantiene `private static final CoordinadorCentralCirculacion INSTANCIA = new CoordinadorCentralCirculacion();`. La JVM garantiza que la inicialización de clases es atómica y segura frente a hilos (*thread-safe*) sin penalizar cada lectura con bloqueos `synchronized`.
  * **Punto de acceso global (`public static CoordinadorCentralCirculacion obtenerInstancia()`):** Devuelve siempre la misma referencia única en memoria.
  * **Estado compartido y seguro ante concurrencia:** Gestiona el consecutivo de folios (`AtomicInteger`), el mapa de préstamos activos (`ConcurrentHashMap`) y las políticas vigentes (`volatile`).
* **Interfaz de Servicio (`ServicioCirculacion`):** Contrato que desacopla a los módulos consumidores de los detalles internos del coordinador.
* **Módulos Consumidores / Clientes:**
  * `ModuloMostradorPrestamos`: Registra préstamos presenciales y actualiza políticas administrativas.
  * `ModuloPortalDigital`: Registra préstamos electrónicos sobre la misma instancia compartida.
  * `ModuloAuditoriaBiblioteca`: Consulta el estado consolidado y verifica la identidad única.
  * `Main`: Demuestra en ejecución la identidad única (`==` e `identityHashCode`), el estado compartido entre módulos y la seguridad bajo acceso concurrente con múltiples hilos (`ExecutorService`).

---

## 3. Ciclo de Vida e Implicaciones para el Acoplamiento y Mantenimiento

### Ciclo de Vida de la Instancia Singleton
1. **Creación Perezosa (*Lazy Initialization*):** La instancia `CoordinadorCentralCirculacion` **no** se crea al arrancar el programa ni al cargar la clase externa, sino exactamente en el primer instante en que algún hilo invoca `CoordinadorCentralCirculacion.obtenerInstancia()` y la JVM carga la clase interna `ContenedorInstancia`.
2. **Permanencia Compartida en Memoria:** Una vez creada, la única instancia reside en el *heap* referenciada por el `ClassLoader` de la aplicación durante toda la ejecución, conservando los cambios de configuración, el conteo de folios y los préstamos activos entre llamadas secuenciales y concurrentes.
3. **Finalización:** La instancia solo se libera cuando el `ClassLoader` es descargado o al finalizar el proceso de la Máquina Virtual de Java (JVM).

### Implicaciones para el Acoplamiento y Mantenimiento
* **Riesgo de acoplamiento global:** Si múltiples clases llaman directamente a `CoordinadorCentralCirculacion.obtenerInstancia()` dentro de sus métodos, se crean dependencias ocultas hacia un estado global, dificultando rastrear qué módulo modificó qué dato.
* **Impacto en pruebas unitarias:** Un estado persistente entre ejecuciones puede provocar que una prueba afecte a la siguiente si no se controla el ciclo de vida.
* **Estrategias de mitigación aplicadas en este diseño:**
  * Se definió la interfaz `ServicioCirculacion` para que los módulos (`ModuloMostradorPrestamos`, `ModuloPortalDigital`, `ModuloAuditoriaBiblioteca`) puedan recibir la referencia por inyección en su constructor o mediante el punto de acceso controlado, facilitando pruebas aisladas y bajo acoplamiento.
  * Se encapsularon las mutaciones de estado en métodos atómicos y sincronizados (`registrarPrestamo`, `actualizarPoliticas`) evitando exponer colecciones mutables directamente.

---

## 4. Estructura de Carpetas
```text
proyecto-singleton-biblioteca/
├── README.md
├── .gitignore
├── src/
│   └── mx/com/cuh/biblioteca/
│       ├── Main.java
│       ├── servicio/
│       │   ├── ServicioCirculacion.java
│       │   └── CoordinadorCentralCirculacion.java
│       └── modulos/
│           ├── ModuloMostradorPrestamos.java
│           ├── ModuloPortalDigital.java
│           └── ModuloAuditoriaBiblioteca.java
└── docs/
    ├── flujo_agentico.md
    ├── infografia_patron.pdf
    └── uml/
        ├── diagrama_clases.svg
        └── diagrama_secuencia.svg
```

## 5. Requisitos
* **Java Development Kit (JDK):** Versión 17 o superior.
* Terminal o consola de comandos (Windows PowerShell, CMD, Linux o macOS).

## 6. Instrucciones para Compilar y Ejecutar
Desde la carpeta raíz del repositorio (`proyecto-singleton-biblioteca/`):

1. **Compilar el proyecto:**
   ```bash
   javac -encoding UTF-8 -d out src/mx/com/cuh/biblioteca/servicio/*.java src/mx/com/cuh/biblioteca/modulos/*.java src/mx/com/cuh/biblioteca/Main.java
   ```

2. **Ejecutar el programa:**
   ```bash
   java -cp out mx.com.cuh.biblioteca.Main
   ```
