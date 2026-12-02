# Comparativa funcional Web y Android

## Objetivo y alcance

Este documento registra las diferencias funcionales observadas entre `precioclaro-web`, `precioclaro-api` y `Precio-Claro-movil`. El foco principal es identificar funciones disponibles, parciales, simuladas o ausentes, en particular las opciones de imprimir, generar PDF, exportar y compartir.

El inventario se basa en el codigo inspeccionado el 2 de diciembre de 2026. Es una guia de trabajo, no una certificacion de produccion. Las diferencias pueden cambiar cuando evolucione cualquiera de los proyectos.

## Resumen ejecutivo

- Android ya ofrece acceso, sincronizacion, listado/busqueda/escaneo de productos, detalle, registro de compras, movimientos, catalogos, ofertas, etiquetas, reportes, usuarios, bitacora, respaldo y recuperacion de contrasena.
- Varias pantallas Android son parciales: no igualan todos los campos, filtros, acciones y estados disponibles en web.
- **Android no tiene una implementacion real de impresion/exportacion de documentos.** No se encontraron llamadas a `PrintManager`, `PdfDocument`, selector de guardado de documentos ni APIs equivalentes dentro del codigo Java de la app.
- El boton de imprimir etiquetas Android solo muestra un mensaje. El respaldo tambien usa botones cuyo nombre no corresponde a la accion que ejecutan.
- La web tiene generacion de PDF y CSV funcional en varias vistas, pero no todas sus acciones visuales estan conectadas: el boton CSV del historial no exporta.
- Antes de ampliar paridad visual conviene cerrar errores de credenciales, recuperacion de contrasena y reconciliacion de datos; pueden afectar seguridad o resultados de operaciones.

## Significado de estados

| Estado | Significado |
| --- | --- |
| Funcional | La accion ejecuta la operacion esperada y da feedback coherente. |
| Parcial | Hay pantalla o parte del flujo, pero faltan campos, salidas, filtros o acciones. |
| Simulada | El control informa que hizo algo, pero no crea el archivo ni completa la operacion anunciada. |
| Ausente | No se encontro control o flujo equivalente en ese cliente. |
| Inerte | El control esta visible, pero no tiene handler/accion conectada. |
| Riesgo | Existe un comportamiento que puede exponer credenciales o dejar datos incorrectos. |

## Comparativa de funciones

| Funcion | Web | Android | Estado movil y observacion |
| --- | --- | --- | --- |
| Inicio de sesion | Login por correo y contrasena; usa sesion de servidor. | Login con token Bearer. | Parcial. Verificar expiracion, logout remoto y mensajes HTTP. |
| Recuperar contrasena | Solicitud por correo en `/api/auth/password/request-reset`. | Actividad y llamada declaradas, pero la ruta configurada no coincide con API. | Defectuosa. El cliente puede mostrar exito aunque la llamada falle o la ruta responda error. |
| Restablecer contrasena | Completa con token de un solo uso mediante `/api/auth/password/complete`. | Existe actividad y formulario. | Defectuosa hasta alinear la ruta de `ApiService` y validar los codigos HTTP. |
| Sesion / logout | Cierra sesion del servidor. | La pantalla principal borra el token local. | Parcial. Existe `POST /api/auth/mobile/logout` en API; falta invocarlo desde Android antes de borrar el token. |
| Sincronizacion snapshot | La web carga y actualiza datos usando `GET/PUT /api/data`. | `GET /api/data` reconcilia datos con Room. | Parcial/riesgo. Se silencian fallos de parseo y no se limpian entidades remotas eliminadas. |
| Productos | Busca, filtra stock, muestra activos/archivados, escanea, crea/edita/archiva y prepara ticket PDF. | Busca, filtra por stock y archivados, escanea y abre detalle. Tiene editor. | Parcial. Falta preparar/seleccionar items para ticket e imprimir el listado como en web. |
| Detalle / stock | Muestra precio, costos, margen, compras, movimientos e historial; permite registrar movimientos. | Muestra detalle y movimientos; valida cantidad/motivo y envia al endpoint. | Parcial. Falta comprobar y aplicar exactamente el stock devuelto por servidor; web optimista tambien deberia corregirse. |
| Compras | Registra fecha, costo, cantidad, factura, proveedor y actualizacion opcional de precio. | Tiene formulario y llama al endpoint de compra. | Parcial. La actualizacion local suma cantidad sobre stock cacheado y no aplica todos los campos derivados de la respuesta remota. |
| Historial de precios | Grafico y lista; boton CSV visible sin funcion. | Lista fecha, precio, margen y proveedor. | Parcial. Falta grafico/exportacion si se acuerda que CSV debe ser una funcion real; actualmente la web tampoco exporta. |
| Proveedores | CRUD, busqueda y validacion; owner/manager pueden crear y editar; solo owner debe borrar. | Listado, busqueda y editores. | Parcial. Revisar sincronizacion de eliminacion en Room y feedback de errores. |
| Categorias | CRUD, contador asociado y proteccion de categorias en uso. | Listado, editores, busqueda y contador. | Parcial. Revisar que solo owner vea borrar; API limita DELETE a owner. |
| Ofertas | Aplica/retira promocion, calcula ahorro/margen y permite PNG/compartir. | Aplica/retira promocion y actualiza Room. | Parcial. Falta exportar la pieza promocional como imagen y compartirla. Revisar fechas y valores vacios. |
| Etiquetas | Seleccion multiple, filtro, cantidades, tamano, codigos de barra, PDF A4 e impresion del navegador. | Seleccion de producto, cantidad y tamano; vista previa basica. | Simulada. El boton solo muestra `Toast`; no genera PDF ni inicia dialogo de impresion. |
| Reportes | Cinco tipos, filtros, metricas, tablas y descarga CSV/PDF. | Tres metricas y lista de productos con stock bajo. | Parcial. Faltan tipos de reporte, filtros, desglose e impresion/exportacion. |
| Usuarios | Invitar, listar, reenviar/cancelar invitacion, solicitar reset y activar/desactivar. | Contiene controles para esas acciones. | Parcial. Algunos handlers muestran exito sin comprobar `response.isSuccessful()`, por lo que un 403/500 puede parecer exito. |
| Bitacora | Carga eventos y filtra por usuario, accion y texto. | Carga y filtra por texto; muestra eventos recientes. | Parcial. Faltan filtros separados y validacion visual completa de fecha/identificador. |
| Respaldo | Exporta/importa JSON local y puede restablecer demo. | Botones de exportar/restablecer hacen sincronizacion GET del snapshot. | Simulada/incorrecta. No hay archivo JSON ni restauracion; los textos de los botones prometen otra cosa. |
| Guia | Cuatro bloques informativos; boton final sin handler. | Existe actividad de guia. | Parcial. No es critica; evitar agregar controles que no navegan o cambian estado. |

## Impresion, PDF y exportacion: detalle

### A. Etiquetas

**Web**

- Vista: `precioclaro-web/src/pages/Etiquetas.tsx`.
- Selecciona productos y cantidad de etiquetas por producto.
- Permite buscar por nombre, codigo o lote y filtrar por categoria.
- Configura tamanos pequeno (16 x 22 mm), mediano (40 x 25 mm) y grande (60 x 40 mm).
- Renderiza codigo CODE128 cuando el producto tiene codigo.
- `PDF auxiliar A4` genera un PDF multipagina.
- `Imprimir termicamente` llama a `window.print()`. La salida final depende del navegador, sistema operativo, controlador y tamano de papel configurado.

**Android**

- Vista: `app/src/main/java/com/movil/precioclaro/ui/LabelsActivity.java`.
- Elige un producto, cantidad de 1 a 50 y tamano.
- Actualiza una vista previa de texto, precio y codigo.
- El boton `Generar / Imprimir Etiquetas (PDF)` solo presenta un `Toast`; no crea PDF, archivo o trabajo de impresion.
- No se encontro codigo de impresion Android en el paquete `ui`.

**Trabajo necesario**

1. Definir si se admitira primero impresion generica Android (dialogo del sistema) o impresora termica Bluetooth/USB de un fabricante/protocolo concreto.
2. Separar `Generar PDF` de `Imprimir`; permitir que PDF se guarde/comparta aunque no haya impresora.
3. Implementar plantillas con dimensiones reales en milimetros, margenes y ajuste de escala para 16 x 22, 40 x 25 y 60 x 40 mm.
4. Generar barcode CODE128 escaneable con zona de silencio y contraste, no solo texto del codigo.
5. Incluir nombre, precio, codigo/lote segun formato; definir como se maneja nombre largo y producto sin codigo.
6. Usar selector/URI de archivo o compartir archivo, sin escribir rutas publicas arbitrarias.
7. Probar vista previa, PDF y salida fisica en impresora termica real. Revisar dimensiones con regla; una pagina A4 no demuestra que la etiqueta termica quedo a escala.

**Criterios de aceptacion propuestos**

- Elegir varios productos y copias genera exactamente `productos seleccionados x cantidad` etiquetas.
- Cada formato mantiene su proporcion y dimensiones; no se corta contenido ni barcode.
- El PDF se puede abrir y compartir. Cancelar el dialogo no informa que se imprimio.
- El dialogo de impresion aparece solo cuando la salida elegida es `Imprimir`.
- Valores invalidos, lista vacia, codigo incompatible y error al generar muestran feedback visible sin bloquear la pantalla.

### B. Ticket/listado de productos

**Web**

- `precioclaro-web/src/pages/Productos.tsx` crea un PDF angosto de 80 mm con nombre, cantidad, precio por unidad y total.
- El flujo permite seleccionar lineas/cantidades para preparar el documento.

**Android**

- La vista actual de productos no ofrece seleccion de lineas, cantidades para ticket ni PDF equivalente.
- El listado es de consulta/gestion de inventario, no un modulo de punto de venta.

**Trabajo necesario**

- Acordar si este ticket representa una lista de consulta/precios o una venta. El PDF web actual parece un listado con total, pero no registra una venta ni descuenta stock.
- Si es solo lista: crear seleccion de productos, cantidad por linea, total informativo y exportacion/impresion.
- Si es venta: no reutilizar ese PDF como transaccion. Crear un flujo de venta/API con validacion de stock, idempotencia, pago y auditoria antes de imprimir comprobante.

### C. Reportes

**Web**

- `precioclaro-web/src/pages/Reportes.tsx` implementa CSV y PDF con filtros y metricas.
- Tipos web: inventario/margenes, stock bajo/reposicion, compras, historial de precios y resumen de proveedores.
- La descarga PDF incluye encabezado, filtros, metricas, resumen grafico y tabla paginada.

**Android**

- `app/src/main/java/com/movil/precioclaro/ui/ReportsActivity.java` presenta valor estimado del inventario, conteo de stock bajo, productos activos y lista de productos por reponer.
- No hay filtros por categoria/proveedor/periodo, selector de tipos ni exportacion CSV/PDF.

**Trabajo necesario**

- Definir alcance Android minimo: stock bajo e inventario primero; compras/precios/proveedores despues.
- Calcular reportes desde datos sincronizados y marcar fecha/hora de corte.
- Exportar el mismo resultado filtrado que ve la pantalla, no una consulta distinta.
- En CSV, escapar separadores/comillas y usar codificacion compatible con hojas de calculo.
- En PDF, incluir titulo, fecha, filtros, totales, numeracion de paginas y aviso si hay cero resultados.
- Revisar metricas de compras: costo unitario acumulado no equivale al gasto total por cantidad.

### D. Ofertas

**Web**

- `precioclaro-web/src/pages/Ofertas.tsx` calcula arte PNG y permite descargarlo o compartirlo; la promocion se persiste por API.

**Android**

- `app/src/main/java/com/movil/precioclaro/ui/OffersActivity.java` permite aplicar y retirar promocion remota.
- No se encontro composicion de imagen, guardado PNG o compartir oferta desde Android.

**Trabajo necesario**

- Crear una plantilla movil que incluya nombre del producto, precio normal, promocional, ahorro y fechas cuando existan.
- Exportar PNG y compartir usando el selector Android; no afirmar que se guardo si el usuario cancela.
- Confirmar que promocion/fechas locales se actualizan desde la respuesta del endpoint, no desde valores supuestos.

### E. Historial de precios

- Web: el boton `Exportar CSV` de `precioclaro-web/src/pages/HistorialPrecios.tsx` no tiene `onClick`; es inerte.
- Android: `PriceHistoryActivity` muestra registros, sin exportar.
- Decidir una sola especificacion de CSV antes de implementarlo: columnas, formato de fecha, moneda, delimitador y orden cronologico. Si no se implementa, retirar/inhabilitar el boton web.

### F. Respaldo

- Web: `precioclaro-web/src/pages/Respaldo.tsx` descarga y lee JSON local; no es equivalente automaticamente a un backup remoto de PostgreSQL.
- Android: `BackupActivity` invoca `repository.synchronize()` tanto al pulsar exportar como restablecer. Esa funcion descarga el snapshot y actualiza Room; no exporta ni importa un archivo, y no reemplaza los datos por semillas demo.
- No reutilizar el endpoint de reemplazo global para sincronizacion diaria ni hacer restauracion silenciosa.

**Criterios para un respaldo movil real**

- Exportar un snapshot consistente e incluir version/formato del archivo.
- Importar con validacion estructural y de referencias antes de modificar Room.
- Pedir confirmacion explicita antes de reemplazar datos locales/remotos.
- Diferenciar `Exportar archivo`, `Importar archivo`, `Sincronizar desde servidor` y `Restaurar demo` como acciones distintas.
- Manejar revision remota/conflictos y mostrar con claridad si la importacion cambia solo Room o tambien PostgreSQL.

## Brechas funcionales no relacionadas con impresion

### Seguridad y autenticacion

1. **Logging de cuerpos HTTP:** `app/src/main/java/com/movil/precioclaro/api/ApiClient.java` configura `HttpLoggingInterceptor.Level.BODY`. Los cuerpos pueden contener credenciales o el token de acceso. En builds de produccion se debe deshabilitar; en debug se debe redactar `Authorization` y evitar registrar password/token.
2. **Recuperacion/restablecimiento:** revisar `ApiService` frente a las rutas reales de `precioclaro-api/src/auth/auth.controller.ts`. La API usa `password/request-reset` y `password/complete`; tambien existe `mobile/logout`.
3. **Logout remoto:** invalidar la sesion Bearer en el servidor y luego limpiar el almacenamiento local, con limpieza local incluso si el dispositivo esta offline.
4. **Respuestas HTTP:** no mostrar exito solo porque Retrofit recibio una respuesta. Validar `isSuccessful()`, procesar errores y diferenciar 401, 403, 409, 429 y errores de red.

### Consistencia de sincronizacion y stock

1. `PriceClaroRepository.parseSnapshot()` captura excepciones sin reportarlas y devuelve un snapshot que puede parecer vacio valido.
2. `reconcile()` aplica upserts; confirmar manejo de registros remotos eliminados para no dejar productos/categorias/proveedores obsoletos. La limpieza debe ocurrir solo despues de validar que el snapshot completo es integro y dentro de una transaccion.
3. Tras operaciones exitosas, aplicar la respuesta de servidor o volver a sincronizar el producto. Evitar sumar/restar sobre stock local antiguo.
4. No borrar registros locales sin ID remoto junto con la reconciliacion; son potencialmente cambios pendientes. Definir una politica clara para pendientes antes de implementar borrados.
5. Una respuesta 200 con JSON incompleto o incompatible no debe mostrarse como `Sincronizado`.

### Permisos y catalogos

- La API limita la eliminacion de proveedores/categorias a owner; en Android revisar que el rol manager no vea acciones de borrar.
- Crear/editar catalogo puede estar permitido a owner y manager. La API sigue siendo autoridad; ocultar botones solo mejora UX.
- En usuarios, algunas acciones deben comprobar el codigo HTTP antes de mostrar confirmacion.

### Funciones de negocio a completar

- Movimientos: asegurar opcion visible para perdida, coincidencia de tipos entre UI y DTO, y confirmacion del stock final devuelto.
- Compras: actualizar Room con `stock`, `precio`, costo, margen y proveedor devueltos; no inferir que el costo promedio es siempre el costo de la ultima compra sin considerar la regla de dominio.
- Auditoria: Android tiene busqueda general; agregar filtros por cuenta y accion si se requiere paridad completa.
- Reportes: documentar el significado de `valor inventario` (precio de venta x stock no es costo contable ni utilidad).

## Prioridad de implementacion sugerida

### P0: corregir riesgos y acciones engañosas

1. Deshabilitar/redactar HTTP BODY logging con secretos.
2. Alinear rutas de recuperar/restablecer contrasena y comprobar status HTTP.
3. Implementar logout Bearer remoto.
4. Cambiar etiquetas y respaldo para que no declaren que imprimieron/exportaron/restauraron cuando no lo hicieron.
5. Tratar errores de parseo del snapshot como error y conservar Room sin anunciar exito.

### P1: consistencia transaccional

1. Diseñar reconciliacion segura de Room: snapshot valido, upserts/deletes controlados, preservar cambios locales pendientes.
2. Usar respuestas autoritativas de compras/movimientos para actualizar entidades.
3. Revisar conflictos concurrentes y evitar acciones duplicadas en reintentos.
4. Alinear permisos visibles con la matriz del API.

### P2: documentos e impresion

1. Implementar PDF de etiquetas con tamanos medidos y seleccion/cantidad por producto.
2. Agregar dialogo de impresion Android o integracion concreta con impresora termica, segun el hardware objetivo.
3. Implementar exportacion de reportes a CSV/PDF.
4. Decidir y construir el ticket/listado de productos, separandolo de una venta real.
5. Implementar exportar/compartir arte PNG de ofertas.
6. Resolver CSV de historial: implementarlo tanto donde se ofrezca como retirarlo de web.

### P3: completar paridad de pantallas

1. Completar filtros y cinco tipos de reportes en Android.
2. Completar busqueda/filtros de etiquetas y seleccion multiple.
3. Mejorar filtros de bitacora y estados vacio/error/cargando.
4. Revisar detalles del alta/edicion de producto y catalogo contra web y DTO.
5. Actualizar `GUIA_VISTAS_WEB_PARA_ANDROID.md` cuando se cierre cada funcionalidad.

## Pruebas y criterios de aceptacion por flujo

### Pruebas de archivos e impresion

- Generar PDF con cero, una y varias paginas/etiquetas.
- Nombres extensos, acentos, simbolos, precio promocional y falta de codigo.
- Cantidades limites 1 y 50; cantidades invalidas 0, negativas y texto.
- Verificar dimensiones fisicas en PDF y en la impresora real.
- Cancelar selector/dialogo: no mostrar exito falso.
- Probar imprimir/compartir sin impresora o app receptora instalada.
- Verificar que CSV abre correctamente en hoja de calculo y conserva acentos/decimales.

### Pruebas de sincronizacion

- Snapshot correcto con datos y snapshot legitimo vacio.
- JSON mal formado o campos obligatorios ausentes: no reemplazar Room y reportar error.
- Registro remoto eliminado: reconciliar sin perder entidad local pendiente.
- Operacion concurrente desde otro cliente: actualizar Room desde estado remoto autoritativo.
- 401, 403, 409, 429, 500 y timeout deben producir estados distintos y accionables.

### Pruebas de autenticacion

- Rutas de solicitud y finalizacion de reset coinciden con Nest.
- Respuesta generica al solicitar reset no revela si el correo existe.
- Token de restablecimiento invalido/usado informa error sin indicar exito.
- Logout invalida token en servidor; token anterior ya no permite acceder.
- Logs no contienen contrasena, token ni cabecera `Authorization`.

## Referencias de codigo

### Web

- Productos y PDF tipo ticket: `precioclaro-web/src/pages/Productos.tsx`.
- Etiquetas e impresion del navegador/PDF A4: `precioclaro-web/src/pages/Etiquetas.tsx`.
- Reportes CSV/PDF: `precioclaro-web/src/pages/Reportes.tsx`.
- Ofertas PNG/compartir: `precioclaro-web/src/pages/Ofertas.tsx`.
- Historial y boton CSV inerte: `precioclaro-web/src/pages/HistorialPrecios.tsx`.
- Respaldo JSON local: `precioclaro-web/src/pages/Respaldo.tsx`.
- Sincronizacion bulk/revisiones: `precioclaro-web/src/data/BaseDatosContext.tsx`.
- Movimiento optimista: `precioclaro-web/src/pages/ProductoDetalle.tsx`.

### Android

- Logging/API y rutas: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/api/ApiClient.java`, `ApiService.java`.
- Snapshot y actualizaciones Room: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/data/repository/PriceClaroRepository.java`.
- Etiquetas: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/LabelsActivity.java`.
- Respaldo: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/BackupActivity.java`.
- Reportes: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/ReportsActivity.java`.
- Ofertas: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/OffersActivity.java`.
- Compra: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/PurchaseFormActivity.java`.
- Movimiento/stock: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/ProductDetailActivity.java`.
- Recuperacion: `Precio-Claro-movil/app/src/main/java/com/movil/precioclaro/ui/ForgotPasswordActivity.java`, `ResetPasswordActivity.java`.

### API

- Rutas de autenticacion: `precioclaro-api/src/auth/auth.controller.ts`.
- Compras y movimientos: `precioclaro-api/src/inventory/inventory.controller.ts`, `inventory.service.ts`.
- Permisos de catalogo: `precioclaro-api/src/catalog/catalog.controller.ts`.

## Relacion con la guia de vistas

`GUIA_VISTAS_WEB_PARA_ANDROID.md` documenta jerarquia visual y funciones por pantalla. Este documento complementa esa guia con estado comparativo, limitaciones actuales, especialmente impresion/archivos, y criterios de aceptacion. Mantener ambos actualizados cuando cambie el flujo real.