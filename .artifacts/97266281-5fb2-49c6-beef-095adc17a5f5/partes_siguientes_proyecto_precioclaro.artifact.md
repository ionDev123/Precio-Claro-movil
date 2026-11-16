# SECCIONES POSTERIORES - PROYECTO "PRECIO CLARO"

---

## 2. DEFINICIÓN DEL PROBLEMA

### 2.1. El problema que pretende resolver
Las tiendas de barrio, pulperías y micromercados familiares en Bolivia operan tradicionalmente de manera empírica. Los tenderos enfrentan dificultades críticas en la administración diaria de sus negocios: pérdida de control en el margen real de ganancia frente a la inflación y fluctuación de precios de proveedores, caducidad de productos perecederos (lácteos, embutidos) por falta de alertas oportunas, desorganización en el cuaderno físico de fiados (créditos a vecinos), y ausencia de herramientas digitales para generar ofertas o catálogos rápidos hacia WhatsApp.

### 2.2. La necesidad existente
Existe una necesidad imperiosa de proveer una herramienta tecnológica móvil, nativa, offline-first (que funcione sin internet en zonas con conectividad intermitente), intuitiva y de alto contraste, diseñada específicamente para tenderos que no disponen de tiempo para sistemas empresariales complejos o costosos.

### 2.3. Usuarios afectados
* **Tenderos y Propietarios de Tiendas de Barrio:** Propietarios de negocios familiares que requieren agilidad operativa, evitar mermas por productos vencidos y asegurar que sus precios cubran los costos de reposición.
* **Consumidores Locales (Vecinos):** Clientes que solicitan compras al fiado y que se benefician de una contabilidad transparente y sin errores humanos.

### 2.4. Consecuencias del problema
* Pérdida económica silenciosa por venta de productos por debajo del costo de reposición.
* Acumulación de mermas y productos vencidos en estanterías.
* Morosidad y conflictos vecinales debido a errores o pérdida de notas en el cuaderno físico de deudas ("Cuaderno de Fiados").
* Desventaja competitiva frente a micromercados modernos o cadenas de supermercados.

### 2.5. Importancia de desarrollar la aplicación móvil
Desarrollar "Precio Claro" permite digitalizar el corazón del comercio minorista boliviano con una app nativa en Android (Java, Room SQLite, Material 3), garantizando velocidad, funcionamiento sin internet, escaneo de códigos de barras mediante cámara (ML Kit), alertas de vencimiento en tiempo real y generación instantánea de ofertas para WhatsApp.

---

## 3. OBJETIVOS DEL PROYECTO

### 3.1. Objetivo General
Desarrollar una aplicación móvil nativa en Android bajo arquitectura MVVM y base de datos local Room, orientada a optimizar la gestión de inventario, control de márgenes de ganancia en Bolivianos (Bs.), control de vencimientos, gestión del "Cuaderno de Fiados" y marketing digital por WhatsApp para tiendas de barrio en Bolivia.

### 3.2. Objetivos Específicos
1. Implementar un módulo de inventario con persistencia local en Room SQLite capaz de operar 100% offline.
2. Integrar un escáner de códigos de barras mediante la API de Google ML Kit para agilizar la búsqueda y registro de productos.
3. Diseñar un sistema de alertas visuales de caducidad (semáforo Verde, Amarillo, Rojo) mediante un Worker en segundo plano.
4. Desarrollar el módulo "Cuaderno de Fiados" para la gestión transparente de créditos a clientes vecinos.
5. Proveer herramientas de marketing automatizado para generar afiches de ofertas listos para compartir por WhatsApp y etiquetas de estante en PDF.
6. Aplicar la metodología **Kanban** para estructurar, priorizar y monitorear el flujo continuo de desarrollo de las iteraciones.

---

## 4. ALCANCE DEL PROYECTO

### 4.1. Funcionalidades Desarrolladas (Dentro del Alcance)
* **Gestión de Inventario:** Registro, edición, actualización de precios de compra/venta e historial de costos.
* **Escáner de Código de Barras:** Lectura rápida con cámara.
* **Control de Vencimientos:** Alertas automáticas para productos próximos a vencer.
* **Cuaderno de Fiados:** Registro de deudas de clientes con estado de pago.
* **Asistente de Voz y Ofertas WhatsApp:** Generador de banners promocionales y comandos de voz.
* **Respaldo y Seguridad:** Exportación/Importación de base de datos (`.db`) y CSV, con soporte de bloqueo biométrico opcional.

### 4.2. Funcionalidades Fuera del Alcance
* Sincronización en la nube en tiempo real con servidores remotos centralizados (la app está enfocada en arquitectura local offline-first).
* Pasarelas de pago electrónico integradas con pasarelas bancarias internacionales (se limita al uso de QR Simple mostrado en pantalla).
* Facturación electrónica fiscal ante impuestos nacionales (SIN Bolivia), ya que la app es de gestión interna de inventario y precios.

### 4.3. Limitaciones Técnicas, Restricciones y Recursos
* **Limitaciones Técnicas:** Compatibilidad con Android 8.0 (API 26) en adelante; optimización de imágenes para bajo consumo de almacenamiento (compresión JPEG al 75% a 800px).
* **Restricciones de Tiempo:** Ejecución ágil en iteraciones continuas bajo Kanban.
* **Recursos Disponibles:** Dispositivos Android de prueba, SDK de Android, librerías Jetpack (Room, CameraX, WorkManager) y herramientas de desarrollo en Android Studio.

---

## 5. REQUERIMIENTOS DEL SISTEMA

### 5.1. Requerimientos Funcionales
1. **RF-01: Registro y Autenticación Local:** La aplicación permite configurar un bloqueo biométrico opcional para proteger el acceso a los datos del negocio.
2. **RF-02: Gestión de Productos:** Permite registrar productos indicando nombre, código de barras (opcional), precio de compra, precio de venta, fecha de caducidad (opcional), fotografía comprimida y envase retornable.
3. **RF-03: Escaneo de Códigos:** Permite buscar o registrar productos usando la cámara del dispositivo.
4. **RF-04: Control de Fiados:** Permite registrar deudas de clientes ("Cuaderno de Fiados"), marcar deudas como pagadas y consultar saldos pendientes.
5. **RF-05: Reportes y Exportación:** Permite exportar el inventario a formato CSV y realizar respaldos completos de la base de datos SQLite.
6. **RF-06: Generación de Ofertas y Etiquetas:** Permite generar afiches promocionales para compartir por WhatsApp y etiquetas de precio para estantes.

---

## 6. PLANIFICACIÓN DEL TRABAJO Y ORGANIZACIÓN DEL EQUIPO

### 6.1. Cronograma, Actividades e Hitos
* **Fase 1 (Semanas 1-2):** Levantamiento de requerimientos, análisis del problema en tiendas bolivianas y diseño de la base de datos Room.
* **Fase 2 (Semanas 3-4):** Desarrollo de la interfaz de usuario con Material 3 (alto contraste) y pantallas principales (Inventario, Detalle, Registro).
* **Fase 3 (Semanas 5-6):** Integración de escáner de códigos de barras (CameraX + ML Kit), módulo de fiados y alertas de caducidad.
* **Fase 4 (Semanas 7-8):** Pruebas de integración, optimización de imágenes, exportación de respaldos y compilación final optimizada.

### 6.2. Organización del Equipo y Roles
* **Product Owner:** Define historias de usuario, priorización en el Backlog Kanban y validación con la realidad de las tiendas bolivianas.
* **Lead Developer (Arquitecto de Software):** Implementa la arquitectura MVVM, repositorios Room, DAOs y optimización de rendimiento.
* **QA / Tester:** Ejecuta pruebas unitarias y de interfaz, validando el flujo del escáner y la correcta persistencia offline.

---

## 7. APLICACIÓN DE LA METODOLOGÍA KANBAN

### 7.1. Estructura del Tablero Kanban
El proyecto se gestiona mediante un tablero Kanban físico/digital estructurado en las siguientes columnas:
1. **Backlog:** Lista priorizada de requerimientos del sistema (Inventario, Escáner, Fiados, Alertas, Respaldo).
2. **To Do:** Tareas seleccionadas para la iteración actual.
3. **Análisis:** Definición de reglas de negocio (cálculo de ganancia neta en Bs., productos sin fecha de vencimiento).
4. **Desarrollo:** Codificación en Java, ViewBinding y Room.
5. **Testing:** Verificación de compilación limpia y pruebas en emulador/dispositivo físico.
6. **Despliegue:** Generación de APK de depuración y producción.
7. **Done:** Tareas validadas y finalizadas con éxito (`Build finished successfully.`).

---

## 8. RIESGOS DEL PROYECTO Y MITIGACIÓN

1. **Riesgos Técnicos:** Incompatibilidad de librerías nativas con arquitecturas modernas.
   * *Mitigación:* Configuración de alineación de librerías JNI en `build.gradle.kts` y uso de APIs oficiales de CameraX y ML Kit.
2. **Riesgos de Tiempo:** Retrasos en la integración de componentes complejos de cámara.
   * *Mitigación:* Enfoque iterativo bajo Kanban, resolviendo módulos críticos primero (inventario y base de datos local).
3. **Riesgos Tecnológicos:** Falta de conectividad a internet en tiendas de zonas periurbanas.
   * *Mitigación:* Arquitectura *offline-first* con Room SQLite local, garantizando que el 100% de las funciones operen sin red.
