# PLANIFICACION DEL BACKLOG KANBAN Y DISTRIBUCION DE ITERACIONES

## 1. EQUIPO DE TRABAJO Y ASIGNACION DE ROLES

Para garantizar la correcta ejecucion del proyecto bajo el marco de trabajo agile/Kanban, el equipo de desarrollo de cinco integrantes se organiza de la siguiente manera:

* Integrante 1: Product Owner y Analista de Negocio. Responsable de levantar requerimientos, definir las reglas del comercio minorista boliviano, priorizar el Backlog y validar los criterios de aceptacion.
* Integrante 2: Desarrollador Líder y Arquitecto de Base de Datos. Responsable de la arquitectura MVVM, la configuracion de Room SQLite, los objetos DAO, repositorios y la persistencia offline.
* Integrante 3: Desarrollador Frontend y UI/UX. Responsable de la maquetacion con Material 3, patrones de alto contraste, ViewBinding, adaptacion de pantallas y diseño de etiquetas e imagenes promocionales.
* Integrante 4: Ingeniero Movil y Hardware. Responsable de integrar CameraX, Google ML Kit para escaneo de codigos de barras, motores de compresion de imagenes y tareas en segundo plano mediante WorkManager.
* Integrante 5: Ingeniero de Calidad (QA) y Seguridad. Responsable de las pruebas de integracion, autenticacion biometrica, flujos de exportacion e importacion de bases de datos y documentacion tecnica.

---

## 2. CRITERIOS DE CLASIFICACION DE DIFICULTAD

Las tareas del proyecto se categorizan segun su complejidad tecnica en tres niveles:
* Baja: Tareas de maquetacion simple, textos, recursos graficos, estilos y configuraciones iniciales.
* Media: Conexión de vistas, logica de negocio estandar, adaptadores para listas, dialogos y consultas de bases de datos basicas.
* Alta: Integracion de hardware (camara, analisis de imagenes), compresion de mapas de bits, sincronizacion asincrona, seguridad biometrica y flujos relacionales avanzados.

---

## 3. DISTRIBUCION DEL TRABAJO EN 9 ITERACIONES

### Iteracion 1: Configuracion Inicial, Arquitectura MVVM y Base de Datos Room
* Objetivo: Establecer la estructura base de la aplicacion Android en Java, dependencias y esquema inicial de la base de datos local.
* Tareas programadas:
  1. Configuracion del entorno de desarrollo, SDK, Java 17 y activacion de ViewBinding. (Dificultad: Baja) | Responsable: Integrante 2
  2. Creacion de las entidades de Room para productos, categorias y proveedores. (Dificultad: Media) | Responsable: Integrante 2
  3. Definicion de la paleta de colores de alto contraste y estilos Material 3. (Dificultad: Baja) | Responsable: Integrante 3
  4. Diseño del logotipo vectorial y recursos graficos base. (Dificultad: Baja) | Responsable: Integrante 3
  5. Inicializacion del tablero Kanban con sus columnas operativas. (Dificultad: Baja) | Responsable: Integrante 1

### Iteracion 2: Modulo de Gestion de Inventario y Dashboard Principal
* Objetivo: Mostrar el inventario actual de la tienda con calculos financieros consolidados y opciones de busqueda.
* Tareas programadas:
  1. Implementacion del DAO de productos con consultas observables mediante LiveData. (Dificultad: Media) | Responsable: Integrante 2
  2. Creacion del adaptador de listas y diseño de tarjetas de inventario. (Dificultad: Media) | Responsable: Integrante 3
  3. Maquetacion del panel principal con resumen financiero y contadores de estado. (Dificultad: Media) | Responsable: Integrante 3
  4. Ajustes de diseño Edge-to-Edge para evitar solapamientos con las barras del sistema. (Dificultad: Baja) | Responsable: Integrante 3
  5. Insercion de un catalogo inicial de prueba con productos representativos del mercado local. (Dificultad: Baja) | Responsable: Integrante 1

### Iteracion 3: Formulario de Registro de Productos y Compresion de Imagenes
* Objetivo: Permitir al comerciante dar de alta nuevos articulos controlando costos, precios y reduciendo el peso de las fotografias.
* Tareas programadas:
  1. Diseño del formulario de registro estructurado por filas individuales. (Dificultad: Media) | Responsable: Integrante 3
  2. Implementacion del motor de optimizacion y compresion de imagenes (reduccion a 800px y calidad JPEG al 75%). (Dificultad: Alta) | Responsable: Integrante 4
  3. Desarrollo de la logica de calculo automatico de ganancia neta en moneda local. (Dificultad: Media) | Responsable: Integrante 2
  4. Incorporacion del selector de fecha de caducidad mediante dialogo de calendario. (Dificultad: Baja) | Responsable: Integrante 3
  5. Pruebas de validacion de campos obligatorios y almacenamiento local. (Dificultad: Baja) | Responsable: Integrante 5

### Iteracion 4: Integracion del Escaner de Codigos de Barras
* Objetivo: Habilitar la lectura rapida de codigos de barras utilizando la camara del dispositivo movil.
* Tareas programadas:
  1. Configuracion de las librerias CameraX y Google ML Kit Barcode Scanning. (Dificultad: Media) | Responsable: Integrante 4
  2. Desarrollo de la actividad de escaneo con analisis de fotogramas en tiempo real y gestion de permisos. (Dificultad: Alta) | Responsable: Integrante 4
  3. Conexion del escaner con el formulario de registro para el autorelleno de codigos. (Dificultad: Media) | Responsable: Integrante 4
  4. Validacion de lectura de codigos comerciales bajo distintas condiciones de luz. (Dificultad: Media) | Responsable: Integrante 5

### Iteracion 5: Modulo del Cuaderno de Fiados
* Objetivo: Digitalizar el registro de creditos otorgados a los clientes de confianza del vecindario.
* Tareas programadas:
  1. Creacion de la entidad de datos y el objeto de acceso para deudas de clientes. (Dificultad: Baja) | Responsable: Integrante 2
  2. Diseño de la interfaz para el listado de creditos pendientes y cobrados. (Dificultad: Media) | Responsable: Integrante 3
  3. Implementacion de la logica para registrar pagos totales o parciales y actualizar saldos. (Dificultad: Media) | Responsable: Integrante 2
  4. Desarrollo del dialogo flotante para la creacion rapida de un nuevo fiado. (Dificultad: Baja) | Responsable: Integrante 3
  5. Pruebas de consistencia aritmetica en los totales por cobrar. (Dificultad: Baja) | Responsable: Integrante 5

### Iteracion 6: Sistema de Alertas de Vencimiento y Proveedores
* Objetivo: Prevenir perdidas por productos caducados y mantener organizada la informacion de distribuidores.
* Tareas programadas:
  1. Creacion de esquemas de base de datos para proveedores, compras y faltantes. (Dificultad: Baja) | Responsable: Integrante 2
  2. Programacion del algoritmo de semaforo de riesgo segun la proximidad de la fecha de caducidad. (Dificultad: Media) | Responsable: Integrante 2
  3. Configuracion de la tarea periodica en segundo plano mediante WorkManager. (Dificultad: Alta) | Responsable: Integrante 4
  4. Desarrollo de las pantallas de gestion de proveedores y lista de compras pendientes. (Dificultad: Media) | Responsable: Integrante 3
  5. Simulacion de escenarios de vencimiento para comprobar las alertas automaticas. (Dificultad: Media) | Responsable: Integrante 5

### Iteracion 7: Modulo de Promociones y Marketing Digital
* Objetivo: Proveer herramientas agiles para la creacion de material publicitario orientado a mensajeria movil.
* Tareas programadas:
  1. Desarrollo del generador de afiches promocionales en formato cuadrado para estados de mensajeria. (Dificultad: Media) | Responsable: Integrante 3
  2. Creacion de la utilidad para maquetar e imprimir etiquetas de precios para estantes. (Dificultad: Media) | Responsable: Integrante 3
  3. Integracion de los componentes del sistema con los intents nativos para compartir contenido multimedia. (Dificultad: Baja) | Responsable: Integrante 4
  4. Pruebas de compatibilidad visual de los afiches generados en diferentes pantallas. (Dificultad: Baja) | Responsable: Integrante 5

### Iteracion 8: Seguridad, Trazabilidad de Precios y Respaldos
* Objetivo: Garantizar la integridad de la informacion comercial mediante copias de seguridad y metodos de autenticacion.
* Tareas programadas:
  1. Creacion del modulo de historial de precios para registrar la evolucion de costos de compra. (Dificultad: Media) | Responsable: Integrante 2
  2. Implementacion de los flujos de exportacion e importacion de la base de datos y reportes tabulares. (Dificultad: Alta) | Responsable: Integrante 5
  3. Integracion del sistema de bloqueo mediante autenticacion biometrica por huella dactilar. (Dificultad: Alta) | Responsable: Integrante 5
  4. Diseño de la pantalla de ajustes generales de la aplicacion. (Dificultad: Baja) | Responsable: Integrante 3
  5. Pruebas de recuperacion de informacion a partir de respaldos externos. (Dificultad: Media) | Responsable: Integrante 5

### Iteracion 9: Pruebas Globales, Ajustes y Entrega Final
* Objetivo: Consolidar la estabilidad operativa del sistema, generar el paquete instalable y preparar la documentacion de entrega.
* Tareas programadas:
  1. Ejecucion de pruebas de estres operativo y revision de flujos de usuario completos. (Dificultad: Media) | Responsable: Todo el equipo
  2. Ajustes tecnicos para asegurar compatibilidad con arquitecturas de memoria de 16 KB en Android. (Dificultad: Media) | Responsable: Integrante 2
  3. Compilación y empaquetado del archivo APK final para distribucion. (Dificultad: Baja) | Responsable: Integrante 2
  4. Integracion final del documento tecnico, planos y evidencias de desarrollo. (Dificultad: Baja) | Responsable: Integrante 1 y Integrante 5
  5. Preparacion de la presentacion y cierre del proyecto. (Dificultad: Baja) | Responsable: Todo el equipo
