# Documentación del Flujo de Trabajo Asistido (Agéntico)

## 1. Objetivo
Diseñar, implementar, documentar y validar el caso de uso **Coordinar Circulación y Políticas Compartidas de Biblioteca** aplicando el patrón creacional **Singleton** en Java con soporte seguro para concurrencia (*Initialization-on-Demand Holder*), demostrando identidad única y estado compartido entre múltiples módulos y entregando código en español, diagramas UML en SVG e infografía.

## 2. Entradas
* **Especificación funcional:** Servicio central (`CoordinadorCentralCirculacion`) que por regla explícita del dominio bibliotecario debe mantener una única instancia compartida para asignar folios consecutivos sin colisiones, aplicar límites de préstamo por lector y sincronizar tarifas administrativas.
* **Criterios de aceptación:**
  * Control de creación mediante constructor privado y método estático `obtenerInstancia()` devolviendo siempre la misma referencia.
  * Garantía de instancia única y consistencia de estado durante ejecución concurrente (`ContenedorInstancia` holder + estructuras concurrentes).
  * Demostración ejecutable de identidad (`==` e `identityHashCode`), estado compartido entre módulos y concurrencia en `Main.java`.
  * Documentación del ciclo de vida de la instancia y sus implicaciones para el acoplamiento y mantenimiento en `README.md`.
* **Entregables obligatorios:** Código Java organizado en carpetas en español, `README.md`, `docs/flujo_agentico.md`, diagramas UML en `.svg` dentro de `docs/uml/` y `docs/infografia_patron.pdf`.

## 3. Pasos del Flujo de Trabajo
1. **Análisis del dominio y concurrencia:** Selección del patrón *Initialization-on-Demand Holder* para inicialización perezosa segura frente a hilos y uso de `AtomicInteger` / `ConcurrentHashMap` para el estado compartido.
2. **Implementación de servicio y módulos consumidores:** Codificación de `ServicioCirculacion`, `CoordinadorCentralCirculacion` y los módulos `ModuloMostradorPrestamos`, `ModuloPortalDigital` y `ModuloAuditoriaBiblioteca`.
3. **Elaboración de pruebas de demostración en `Main.java`:** Implementación de 4 fases de prueba: verificación de identidad entre módulos, estado compartido con validación de cuota cruzada, concurrencia con `ExecutorService` (6 hilos) y reporte consolidado.
4. **Generación de diagramas UML en SVG:** Creación de `diagrama_clases.svg` y `diagrama_secuencia.svg` con los roles del patrón Singleton y la secuencia de acceso compartido y concurrente.
5. **Redacción de documentación e infografía:** Documentación detallada del ciclo de vida, acoplamiento y mantenimiento en `README.md`, registro del flujo en `docs/flujo_agentico.md` y diseño de `docs/infografia_patron.pdf`.

## 4. Agentes y Herramientas Utilizadas
* **Asistente de IA / Agente de Codificación (LLM):** Utilizado para diseñar el Singleton *thread-safe*, estructurar los módulos consumidores, generar los diagramas UML en SVG y redactar la documentación técnica.
* **Compilador y Entorno Java (JDK):** `javac` y `java` para compilar los paquetes y ejecutar las pruebas secuenciales y concurrentes.
* **Generador de Documentos PDF (ReportLab / Python):** Creación de la infografía `docs/infografia_patron.pdf`.
* **Control de Versiones (Git) y Navegador Web:** Gestión del repositorio e inspección visual de los archivos `.svg`.

## 5. Archivos Generados
* `src/mx/com/cuh/biblioteca/servicio/ServicioCirculacion.java`
* `src/mx/com/cuh/biblioteca/servicio/CoordinadorCentralCirculacion.java`
* `src/mx/com/cuh/biblioteca/modulos/ModuloMostradorPrestamos.java`
* `src/mx/com/cuh/biblioteca/modulos/ModuloPortalDigital.java`
* `src/mx/com/cuh/biblioteca/modulos/ModuloAuditoriaBiblioteca.java`
* `src/mx/com/cuh/biblioteca/Main.java`
* `README.md`
* `docs/flujo_agentico.md`
* `docs/uml/diagrama_clases.svg`
* `docs/uml/diagrama_secuencia.svg`
* `docs/infografia_patron.pdf`

## 6. Validación Humana del Flujo Asistido
* **Verificación de encapsulamiento del constructor:** Se revisó `CoordinadorCentralCirculacion.java` confirmando que el constructor es `private` y la clase es `final` para evitar subclases que rompan la unicidad.
* **Validación de seguridad en concurrencia:** Se comprobó que el acceso simultáneo desde múltiples hilos produce un único `identityHashCode` y folios consecutivos sin pérdida de actualizaciones.
* **Revisión de análisis de ciclo de vida y acoplamiento:** Se verificó que `README.md` explique explícitamente las fases de vida de la instancia y cómo la interfaz `ServicioCirculacion` mitiga el acoplamiento global.
* **Inspección visual de UML e Infografía:** Se revisó la claridad y estructura de `diagrama_clases.svg`, `diagrama_secuencia.svg` y `docs/infografia_patron.pdf`.
