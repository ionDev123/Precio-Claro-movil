# AGENTS.md — Precio Claro Android

## Objetivo del proyecto

Este repositorio es la app móvil nativa Android de Precio Claro para una tienda pequeña o mediana de barrio. Debe ser rápida, usable con conectividad intermitente y coherente con la app web y la API NestJS existentes.

## Stack real del clon

- Android nativo en **Java**, no Kotlin, Flutter ni React Native.
- Vistas XML con View Binding.
- `AppCompatActivity`, AndroidX Lifecycle/ViewModel y Material Components.
- Room/SQLite como almacenamiento local.
- CameraX + ML Kit Barcode Scanning para cámara.
- WorkManager para tareas de fondo.
- minSdk 24, targetSdk 37, namespace `com.movil.precioclaro`.
- Archivos principales bajo `app/src/main/java/com/movil/precioclaro/`.
- Recursos XML bajo `app/src/main/res/`.

Respeta Java/XML y las dependencias ya configuradas en `gradle/libs.versions.toml`. No migres de framework ni cambies a Kotlin por preferencia personal.

## Arquitectura actual

- `MainActivity.java`: pantalla principal, observación de Room, búsqueda, navegación y resumen.
- `data/AppDatabase.java`: base Room versión 5 y creación de datos demo.
- `data/dao/ProductoDao.java`: consultas y escrituras locales.
- `data/entity/*.java`: entidades Room (`Producto`, `Compra`, `HistorialPrecio`, `Proveedor`, `Categoria`, `Fiado`, `Faltante`).
- `data/repository/ProductoRepository.java`: delega directamente a DAO en `databaseWriteExecutor`; actualmente **no implementa HTTP ni sincronización**.
- `viewmodel/ProductoViewModel.java`: expone LiveData y acciones del repositorio.
- `ui/*Activity.java`: login, productos, detalle, compras, escáner, catálogo, ofertas y otras pantallas.
- `workers/ExpiryWorker.java`: trabajo de vencimientos.

Al agregar acceso remoto, mantén la dirección `Activity -> ViewModel -> Repository`. Las Activities no deben realizar HTTP, consultas SQL directas ni reglas de sincronización.

## Estado de integración actual: local solamente

La app clonada todavía no está conectada a la API. Hechos verificados en el código:

- No hay dependencia de Retrofit, OkHttp ni cliente REST.
- El manifiesto actual no declara permiso `android.permission.INTERNET`.
- `ProductoRepository` escribe sólo en Room.
- `LoginActivity` sólo muestra `BiometricPrompt`; no llama a `/api/auth/login`.
- El callback `onAuthenticationError` actualmente continúa a `MainActivity` con un mensaje de modo desarrollo. Esto **no es autenticación real** y debe eliminarse antes de una salida segura.
- `AppDatabase` utiliza `fallbackToDestructiveMigration()`, lo que puede borrar datos locales al cambiar el esquema. No usarlo para futuras migraciones de una app distribuida.
- El producto Room usa ID autogenerado local, nombre, categoría, código, margen deseado, precio, costo, vencimiento, alerta, foto y retornable. No tiene aún stock, ID remoto, precio promocional ni fechas de promoción.
- `RegistroCompraActivity` crea la compra con `productoId=1`, sin recibir/validar el ID del producto seleccionado, no cambia stock y no genera transacción de compra en servidor.
- `RegistroProductoActivity` guarda en Room y crea historial usando `productoId=1` en vez del ID retornado por la inserción.
- Hay módulos móviles propios (`Fiado`, `Faltante`, voz, expiración) que no tienen endpoints equivalentes actuales en la API web. No asumir que pueden sincronizarse tal cual.
- La app tiene datos demo iniciales. Nunca subirlos automáticamente como datos comerciales reales.

Antes de anunciar sincronización con PostgreSQL, implementar autenticación móvil, modelos/DTO, repositorios remotos, reconciliación y pruebas de integración.

## Backend real disponible

API NestJS 11 + Prisma + PostgreSQL. Prefijo global `/api`. Producción conocida: `https://precioclaro-api-tl1g.onrender.com`; frontend de producción usa Vercel como proxy `/api`. No hardcodear hosts; usar configuración por `BuildConfig`/product flavors o un `ApiConfig` no secreto. Siempre HTTPS en producción.

### Autenticación actual

- `POST /api/auth/login`: JSON `{ "email": "...", "password": "..." }`; responde `{ user: { id, email, role }, expiresAt }` y establece cookie `precio_claro_session` HTTP-only.
- `GET /api/auth/session`: responde `{ authenticated: boolean, user? }`.
- `POST /api/auth/logout`: invalida sesión y limpia cookie.
- `POST /api/auth/password/request-reset`: JSON `{ "email": "..." }`.
- `POST /api/auth/password/complete`: JSON `{ "token": "...", "password": "..." }`.

### Bloqueo actual para clientes Android nativos

Las mutaciones pasan por `OriginGuard`, que exige un header `Origin` igual a `APP_ORIGIN` (el origen del frontend web). Un cliente Android nativo no tiene origen web confiable ni un browser cookie jar garantizado. No asumir que `CookieManager` de Android gestionará automáticamente una cookie SameSite Strict para solicitudes nativas.

**No suplirlo enviando un Origin web falso ni desactivar el guard global.** Antes de conectar Android a mutaciones, acordar e implementar en el backend un mecanismo explícito para cliente móvil, preferiblemente:

1. endpoint móvil de autenticación con credenciales, que entregue token de acceso de vida corta y refresh token rotatorio;
2. guard móvil que valide bearer token y usuario activo;
3. autorización por rol en cada operación;
4. protección contra replay, revocación y almacenamiento seguro del refresh token en Android Keystore/EncryptedSharedPreferences;
5. mantener `OriginGuard` estricto para el navegador web.

Alternativamente, se puede diseñar una sesión nativa basada en cookies, pero debe probarse con OkHttp/CookieJar, expiración, logout y reinstalación. Documentar la decisión antes de implementar.

### Rutas de API actuales y payloads

#### Productos
- `GET /api/data`: snapshot autenticado agregado; productos vienen dentro de `data.productos`.
- `POST /api/inventory/products`: crear producto. Requiere `owner` o `manager`, sesión y origen web aceptado.
- `POST /api/inventory/products/:id`: actualizar producto (el servidor actual usa POST, no PATCH). Requiere `owner` o `manager`.
- `POST /api/inventory/products/:id/archive`: archivar.
- `POST /api/inventory/products/:id/restore`: restaurar.
- `PATCH /api/inventory/products/:id/promotion`: JSON con `precioPromocional` y fechas opcionales; enviar `null` para retirar promoción.

El DTO específico de producto incluye `nombre`, `categoria`, `precio`, `costoPromedio`, `margen` calculado, `stock`, `stockMinimo`, `lote`, `proveedor`, `codigoBarras` y campos opcionales de imagen/vencimiento/promoción. En creación el ID se genera en backend; no usar IDs Room como IDs remotos.

#### Inventario y compras
- `GET /api/inventory/movements?productoId=ID`: devuelve hasta 500 movimientos.
- `POST /api/inventory/movements`: `{ productoId, tipo, cantidad, motivo }`, con tipo `entrada|salida|ajuste|perdida`. Stock anterior/nuevo y usuario los calcula el servidor.
- `POST /api/inventory/purchases`: requiere `productoId`, `numeroLote`, `fechaCompra`, `cantidad`, `costoUnitario`, `proveedor`; opcionales `fechaVencimiento`, `numeroFactura`, `nuevoPrecioVenta`.
- La compra aumenta stock y actualiza costo; sin `nuevoPrecioVenta`, debe conservar el precio normal fijo.
- Compra, movimiento, historial y auditoría se crean como una operación transaccional.
- Agregar una clave de idempotencia para reintentos móviles antes de permitir reenvíos automáticos.

#### Catálogo, usuarios y auditoría
- Proveedores: `/api/suppliers`, GET/POST/PATCH/DELETE; lectura/escritura owner-manager; DELETE sólo owner.
- Categorías: `/api/categories`, GET/POST/PATCH/DELETE; lectura/escritura owner-manager; DELETE sólo owner.
- Usuarios: `/api/users`; sólo owner; revisar métodos concretos en `precioclaro-api/src/users/users.controller.ts`.
- Auditoría: `GET /api/audit/events`; owner/manager.
- `PUT /api/data`: reemplaza el snapshot completo, exige owner y `If-Match`. Es respaldo/restauración, **no es sincronización móvil normal**.

### Contratos y diferencias con Room

- IDs de API son enteros persistentes de PostgreSQL. Room tiene IDs autogenerados independientes. Añadir `remoteId` nullable y usar el ID local como clave Room; no confundirlos.
- Guardar un estado de sync por entidad/operación: `PENDING`, `SYNCED`, `FAILED`, `CONFLICT`.
- Room es caché/outbox offline; PostgreSQL es fuente de verdad al sincronizar.
- No ejecutar `PUT /api/data` después de cada operación móvil.
- Producto móvil actual usa `precioActual`, `margenDeseado` y `rutaImagen`; mapearlos explícitamente a DTO backend (`precio`, `margen`, imagen URL/data) y migrar a precio normal fijo como valor autoritativo.
- Añadir a Room campos necesarios sin destruir bases instaladas: `remoteId`, `stock`, `stockMinimo`, `precioPromocional`, `fechaInicioPromocion`, `fechaFinPromocion`, `syncState`, `updatedAt` según necesidad.
- Reemplazar `fallbackToDestructiveMigration()` con migraciones Room versionadas/exportando esquemas.
- La tabla `Compra` debe guardar su `remoteId`, `cantidad`, `costoTotal`, `numeroFactura`, proveedor y lote; asociarla al producto real.
- `HistorialPrecio` debe insertar usando el ID real de Room retornado al insertar o vincular por remoteId; nunca asumir `1`.
- Confirmar qué hacer con Fiados/Faltantes: permanecen locales hasta que el dueño del producto decida crear contratos/API; no inventar endpoints.

## Política de precios para tienda de barrio

- `precio normal` es un valor monetario fijo introducido/confirmado por el usuario.
- `precio promocional` es otro valor monetario fijo, opcional y menor que el precio normal.
- Porcentaje de descuento, ahorro y margen se calculan y muestran como información; no son la fuente del precio.
- Al registrar compra, conservar el precio normal por defecto. Sólo cambiarlo cuando la persona seleccione explícitamente `nuevoPrecioVenta`.
- Sugerencias de precio son recomendaciones redondeadas, nunca auto-aplicadas.
- Validar `precioPromocional < precio`, fecha final posterior/incluida a fecha inicial y margen/ganancia negativa con advertencia según políticas de negocio.
- No recalcular precio normal por porcentaje tras cada compra.

## Diseño de sincronización offline-first requerido

1. UI escribe una operación de dominio en Room dentro de transacción local y crea un evento outbox con UUID idempotente.
2. WorkManager procesa operaciones cuando hay red; no debe hacer llamadas repetidas sin idempotencia.
3. Enviar por repositorio remoto con token móvil; nunca enviar stock final como autoridad.
4. Servidor confirma y devuelve entidad/IDs/movimiento/auditoría; aplicar respuesta en Room mediante transacción.
5. En conflicto 409 o error de negocio, marcar operación para resolución y mostrarla; no borrar ni sobrescribir silenciosamente.
6. Reconciliar catálogo por `remoteId`, código de barras cuando no esté duplicado y versión/fecha, no por nombre.
7. Solo operaciones seguras pueden reintentarse automáticamente. Compras y movimientos requieren idempotency key.
8. La app debe mostrar conectividad y estado por operación; “guardado localmente” no significa “sincronizado”.

## Seguridad y configuración

- Añadir `android.permission.INTERNET` sólo junto con HTTPS y el cliente de red.
- No incluir URL con credenciales, claves de Neon, contraseñas de propietario ni claves privadas en el APK.
- No hardcodear datos del usuario ni accesos de demostración.
- Usar Android Keystore/EncryptedSharedPreferences para refresh tokens.
- Biometría desbloquea credenciales almacenadas localmente; no sustituye la verificación del servidor.
- En error/cancelación biométrica permanecer en login; nunca continuar como autenticado.
- Aplicar controles de rol también en backend; ocultar botones sólo es UX.
- Respetar certificado HTTPS; no permitir cleartext en producción.
- Pedir permisos de cámara/notificaciones en contexto y manejar denegación sin bloquear escritura manual.

## Flujo recomendado de desarrollo

### Fase 0: Auditoría y seguridad
- Eliminar bypass biométrico y asegurar sesión local.
- Corregir asignación de ID de producto en historial y compra.
- Retirar migración destructiva Room.
- Añadir cobertura de tests local y construir APK de debug.

### Fase 1: Contrato de cliente móvil
- Diseñar con backend bearer access/refresh token o sesión móvil formal.
- Añadir autenticación, permisos y pruebas unitarias/e2e en API.
- Definir DTOs Android iguales al contrato HTTP; usar serialización explícita.

### Fase 2: Lecturas
- Agregar INTERNET, cliente de red (Retrofit + OkHttp recomendado), interceptores seguros y repositorios remotos.
- Login/session/logout y descarga de productos/catálogos.
- Cache Room por remoteId, estados loading/error/offline.

### Fase 3: Escrituras
- Producto y promoción fija.
- Compras y movimientos con transacciones/idempotencia.
- Proveedores/categorías según rol.
- Devolver cambios del backend y reconciliar Room.

### Fase 4: Offline y expansión
- Outbox y WorkManager con reintentos acotados/backoff.
- Conflictos visibles.
- Fiados/Faltantes como módulos locales hasta tener API.
- Tests con pérdida de red, sesión expirada, roles y escaneos reales.

## Pruebas obligatorias

- Unitarias: mapper DTO, validación de precio fijo/promoción, Room DAO, outbox/retry, estado de sesión.
- Instrumentadas: flujo login con cancelación biométrica, escaneo, alta por código, compra del producto seleccionado.
- API: 401/403/409/429; roles; idempotencia; promoción mayor/igual al precio normal; fechas incorrectas; stock insuficiente.
- Offline: escribir local, cerrar/reabrir, reintentar sin duplicar compra/movimiento y resolver conflicto.
- Cámara: permiso aceptado/denegado, cámara ausente, cámara ocupada, linterna si se implementa, EAN-13/EAN-8/UPC-A/Code 128/QR si esos formatos se soportan.
- Ejecutar `./gradlew test` y `./gradlew assembleDebug` desde `Precio-Claro-movil`; API `pnpm build`, `pnpm test`, `pnpm test:e2e` cuando existan tests.

## Reglas para cualquier IA que implemente

- No modificar ni desplegar automáticamente la API web o producción.
- No cambiar migraciones ya aplicadas; crear una migración nueva.
- No borrar Room de usuarios con `fallbackToDestructiveMigration`.
- No usar `GET/PUT /api/data` como sync operacional móvil.
- No fingir login con biometría, Origin header o datos locales.
- No hardcodear secretos ni datos reales.
- No hacer compra/movimiento optimista como si estuviese confirmado.
- Antes de editar: revisar estado Git y respetar los cambios locales.
- Hacer commits separados por repo y pedir aprobación antes de `git push`/deploy.
