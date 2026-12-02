# Precio Claro Web: especificacion visual y funcional para Android

Este documento describe las vistas que existen actualmente en `precioclaro-web` para orientar la paridad del modulo Android. Los esquemas son wireframes funcionales, no una copia pixel por pixel. Los nombres de acciones y sus limites reflejan el codigo web inspeccionado el 2 de diciembre de 2026.

## Leyenda y alcance

- `[accion]`: boton o accion.
- `{campo}`: entrada, selector o filtro.
- `[...]`: lista, tarjeta o bloque de contenido.
- `owner`: propietario; `manager`: supervisor; `staff`: personal.
- El rol mostrado en una pantalla describe la restriccion de interfaz; el servidor debe seguir validando cada permiso.
- El backend/PostgreSQL es autoritativo. Room/local debe funcionar como cache movil y no sustituir la confirmacion remota en compras o movimientos.

## Mapa de navegacion

```text
Login -> Productos
  Productos -> Detalle de producto
    Detalle -> Registrar compra -> Detalle
    Detalle -> Historial de precios -> Detalle
  Menu principal -> Proveedores | Categorias | Ofertas | Etiquetas
                  -> Reportes | Bitacora | Guia de uso
                  -> Respaldo (owner) | Usuarios (owner)
Login -> Recuperar contrasena -> email
Enlace por correo -> Restablecer contrasena -> Login
```

## Marco autenticado

```text
+---------------------------------------------------------------+
| [menu] Precio Claro / Gestion de tienda | estado API | usuario | salir |
+-------------------+-------------------------------------------+
| Menu lateral      | Aviso de conflicto (si aplica)            |
| Inicio            |                                           |
| Productos         |             Vista seleccionada            |
| Proveedores*      |                                           |
| Categorias*       |                                           |
| Ofertas*          |                                           |
| Etiquetas*        |                                           |
| Respaldo**        |                                           |
| Reportes*         |                                           |
| Usuarios**        |                                           |
| Bitacora*         |                                           |
| Guia de uso       |                                           |
+-------------------+-------------------------------------------+
* owner y manager    ** solo owner
```

La navegacion lateral se vuelve menu desplegable en pantallas pequenas. El encabezado muestra el estado de conexion y permite cerrar sesion. Si otra sesion cambio el snapshot, aparece un aviso con `Recargar datos`. Una sesion expirada devuelve al login. La ruta inicial y `/productos` abren la misma vista de Productos.

## Vistas publicas

### 1. Inicio de sesion

```text
+---------------------------+-----------------------------+
| Marca y mensaje           | Acceso a tu negocio         |
| Precio Claro              | {correo electronico}        |
| Gestion de tienda         | {contrasena} [mostrar]      |
|                           | [Iniciar sesion ->]         |
|                           | ¿Olvidaste tu contrasena?   |
|                           | Seguridad de sesion         |
+---------------------------+-----------------------------+
```

- Correo validado y contrasena minima de 12 caracteres.
- Mostrar/ocultar contrasena, enviar y mostrar espera/error.
- Error diferenciado para limite de intentos; tras autenticar, se verifica que la cookie de sesion se haya conservado.
- Exito: abre Productos dentro del marco autenticado.
- Fuente: `precioclaro-web/src/pages/InicioSesion.tsx`, `src/components/Layout.tsx`.

### 2. Recuperar contrasena

```text
+-----------------------------------+
| [Volver a inicio de sesion]       |
| Recuperar contrasena              |
| Instruccion y aviso de privacidad |
| {correo electronico}              |
| [Enviar enlace]                   |
| estado: enviando / enviado / error|
+-----------------------------------+
```

- Envia una solicitud por correo; el mensaje de exito es generico para no revelar si la cuenta existe.
- Correo requerido, formato email y maximo 254 caracteres.
- Fuente: `precioclaro-web/src/pages/RecuperarContrasena.tsx`.

### 3. Restablecer contrasena

```text
+-------------------------------------+
| Crear contrasena                    |
| Regla: minimo 12 caracteres         |
| {nueva contrasena} [mostrar]        |
| {confirmar contrasena}              |
| [Guardar contrasena]                |
| error: token / longitud / diferencia|
+-------------------------------------+
| Exito: contrasena guardada          |
| [Ir al inicio de sesion]            |
+-------------------------------------+
```

- Lee un token de un solo uso desde el enlace, valida longitud y coincidencia.
- Informa token ausente, invalido o usado; al terminar invalida sesiones previas y enlaza al login.
- Fuente: `precioclaro-web/src/pages/RestablecerContrasena.tsx`.

## Vistas de trabajo

### 4. Productos e inventario

```text
+------------------------------------------------------------+
| Productos e inventario                    [ticket] [+]     |
| {buscar nombre o codigo} [escanear]                        |
| [Todos] [Stock suficiente] [Stock bajo] [Activos/Archivados]|
| Aviso: productos para reponer                              |
| [foto] Nombre | categoria | precio | stock | [editar] [archivar]|
| [foto] Nombre | categoria | precio | stock | [editar] [archivar]|
| Seleccion para ticket: cantidad +/-             [Imprimir PDF]|
+------------------------------------------------------------+
```

- Busca productos por nombre; filtra todos, stock suficiente o bajo. Cambia entre activos y archivados.
- Puede escanear con camara, capturar lector USB o introducir el codigo; codigo existente abre detalle, desconocido ofrece crear.
- Las fichas abren el detalle. El ticket permite escoger productos/cantidades y descargar PDF.
- Owner/manager tienen archivados, editar, archivar/restaurar. El formulario visible de alta ofrece nombre, costo, precio normal, promocional y fechas; valida precio normal >= costo y promocion > 0. El rol staff tambien ve el boton de alta actualmente.
- No asumir que todos los datos manejados internamente aparecen en el formulario: categoria, proveedor, codigo, imagen, stock y minimo no se muestran en el formulario web actual.
- Fuente: `precioclaro-web/src/pages/Productos.tsx`, `src/components/ProductoCard.tsx`.

### 5. Detalle de producto

```text
+-------------------------------------------------------------+
| [< Productos]                       [Registrar compra]      |
| [imagen] Nombre / categoria / alerta de stock                |
| Codigo de barras                  Precio de venta            |
| Costo promedio | margen | proveedor                          |
| Evaluacion: ganancia | margen real | costo | precios          |
| Stock disponible [barra] minimo                               |
| {tipo: entrada/salida/ajuste/perdida} {cantidad} {motivo}     |
| [Registrar movimiento]                                        |
| Historial de precio | compras recientes | movimientos         |
+-------------------------------------------------------------+
```

- Resume identificacion, precio, costo, margen, proveedor y estado/cantidad de stock.
- Acceso a registro de compra e historial de precio.
- Movimiento requiere cantidad entera positiva y motivo; entrada suma, salida/perdida restan y ajuste fija stock. No permite resultado negativo.
- Hay secciones para historial, compras y movimientos, con opcion de ampliar listas.
- La web actual actualiza la vista local antes de que el endpoint confirme el movimiento; Android debe preferir confirmar la respuesta de API antes de presentar exito definitivo.
- Fuente: `precioclaro-web/src/pages/ProductoDetalle.tsx`.

### 6. Registrar compra

```text
+------------------------------------------+
| [< Volver] Registrar compra              |
| Producto: nombre                         |
| {fecha}                                   |
| {costo unitario Bs.}                      |
| {cantidad}                                |
| {numero de factura}                       |
| {proveedor}                               |
| [ ] Actualizar precio normal              |
| {nuevo precio} (si esta activado)         |
| Costo total | Nuevo stock | Precio final   |
| [Cancelar]                 [Guardar compra]|
+------------------------------------------+
```

- Fecha, costo unitario, cantidad, factura, proveedor y opcion de cambiar precio normal.
- Calcula costo total, stock resultante y precio que conservara.
- Costo debe ser mayor que cero y cantidad entero positiva. Guarda por `/api/inventory/purchases`; si falla, informa error y no da por guardada la compra.
- Regresa al detalle al completar. La vista web no impone permiso visual por rol; el servidor determina el permiso real.
- Fuente: `precioclaro-web/src/pages/RegistroCompra.tsx`.

### 7. Historial de precios

```text
+------------------------------------------+
| [< Detalle] Historial de {producto}      |
| Evolucion de precios                     |
| [grafico de barras / estado vacio]       |
| Detalle                                  |
| fecha | proveedor | precio | margen      |
| ...                                      |
| [Exportar CSV]                           |
+------------------------------------------+
```

- Grafico de evolucion y lista de fecha, proveedor, precio y margen.
- Estado vacio hasta que exista un registro. Navegacion de vuelta al detalle.
- `Exportar CSV` se ve en web, pero no tiene accion conectada; no presentarlo como funcion disponible sin implementarlo.
- Fuente: `precioclaro-web/src/pages/HistorialPrecios.tsx`.

### 8. Proveedores

```text
+------------------------------------------------------------+
| Proveedores                              [Nuevo proveedor] |
| {buscar nombre, telefono, direccion o correo}               |
| Nombre | telefono | direccion | correo | [editar] [eliminar]|
| ...                                                        |
| Modal: nombre, telefono, direccion, correo                  |
| [Cancelar] [Guardar]                                        |
+------------------------------------------------------------+
```

- Owner y manager acceden. Busca en todos los campos de contacto; telefono/email son enlaces directos.
- Alta/edicion con nombre, telefono, direccion y email requeridos; valida email.
- Elimina con confirmacion, pero bloquea proveedor referenciado por productos/compras. Errores y confirmaciones se muestran en pantalla.
- Aunque el frontend muestra acciones a ambos roles, el permiso de eliminacion debe verificarse en backend (la matriz del proyecto reserva borrado de catalogo a owner).
- Fuente: `precioclaro-web/src/pages/Proveedores.tsx`.

### 9. Categorias

```text
+-----------------------------------------------------+
| Categorias                         [Nueva categoria]|
| Categoria | descripcion | cantidad productos | acciones|
| ...                                                 |
| Modal: {nombre} {descripcion} [Cancelar] [Guardar]  |
+-----------------------------------------------------+
```

- Owner y manager acceden. Muestra nombre, descripcion y cuenta de productos asociados.
- Alta/edicion; exige nombre unico sin distinguir mayusculas/minusculas.
- Elimina con confirmacion y bloquea categorias usadas. Al renombrar, los productos actualizan su referencia en la misma accion.
- La UI muestra eliminar a ambos roles; el servidor debe imponer que solo owner elimine catalogo.
- Fuente: `precioclaro-web/src/pages/Categorias.tsx`.

### 10. Ofertas

```text
+-------------------------------------------------------+
| Ofertas                                               |
| {buscar producto} {categoria} {producto}               |
| Precio normal | {precio oferta} | ahorro | margen      |
| {desde} {hasta}                                        |
| [Aplicar promocion] [Retirar]                          |
| Vista previa del arte con producto y precio            |
| [Descargar PNG] [Compartir]                            |
+-------------------------------------------------------+
```

- Owner/manager: filtra productos activos por nombre/categoria y elige producto.
- Calcula ahorro y margen; promocion valida precio > 0 y menor al normal. Permite fechas, aplicar/retirar por API.
- Genera arte de vista previa descargable PNG y compartir; errores de imagen/compartir y estado de generacion deben mostrarse.
- Fuente: `precioclaro-web/src/pages/Ofertas.tsx`.

### 11. Etiquetas

```text
+-------------------------------------------------------+
| Generar etiquetas       Etiqueta pequena: 16 x 22 mm  |
| {buscar nombre/codigo/lote} {categoria}                |
| [seleccionar visibles] [ ] producto ...                |
| {cantidad 1..50} {tamano: pequena/mediana/grande}      |
| Vista previa de etiquetas y codigos de barras          |
| [Imprimir] [Descargar PDF A4]                           |
+-------------------------------------------------------+
```

- Owner/manager. Busca por producto, codigo o lote; filtra categoria y selecciona/deselecciona visibles.
- Cantidad de copias 1-50 y tamano pequeno/mediano/grande.
- Muestra etiquetas con nombre, precio, lote/codigo segun tamano; puede imprimir o generar PDF auxiliar A4. La etiqueta pequena mide 16 x 22 mm.
- Sin seleccion se informa que no hay etiquetas; mostrar estado de generacion/error.
- Fuente: `precioclaro-web/src/pages/Etiquetas.tsx`.

### 12. Respaldo de datos

```text
+-----------------------------------------------+
| Respaldo de datos                             |
| Productos | compras | proveedores | categorias |
| historial | archivados                        |
| [Exportar JSON]                               |
| [Importar JSON]                               |
| [Restablecer datos de demostracion]            |
| resultado o error                              |
+-----------------------------------------------+
```

- Solo owner en la interfaz. Presenta conteos y permite exportar/importar JSON o restablecer datos demo con confirmacion.
- Importacion comprueba que el objeto incluya arreglos de productos, proveedores, categorias, compras, historial y archivados.
- Importar/restablecer sustituye datos; en Android debe requerir confirmacion clara y no confundirse con sincronizacion normal. API remota puede rechazar por revision/conflicto; conservar estado local hasta resolverlo.
- La copia web se describe como local/demo aunque el provider puede propagar cambios al snapshot remoto cuando esta conectado. No afirmar que es respaldo remoto transaccional.
- Fuente: `precioclaro-web/src/pages/Respaldo.tsx`, `src/data/BaseDatosContext.tsx`.

### 13. Reportes

```text
+-----------------------------------------------------------+
| Reportes             {tipo de reporte}                    |
| {buscar} {categoria} {proveedor} {estado} {desde/hasta}   |
| [Limpiar filtros]                                         |
| Indicadores / metricas                                    |
| [grafico]                                                 |
| Tabla de resultados                                       |
| [Descargar CSV] [Descargar PDF]                           |
+-----------------------------------------------------------+
```

- Owner/manager ven cinco tipos: inventario/margenes, stock bajo/reposicion, compras, historial de precios y resumen de proveedores. Los filtros varian por informe: busqueda, categoria, proveedor, estado y periodo.
- Muestra metricas, grafico y tabla; exporta resultados filtrados a CSV o PDF. Estado vacio y generacion/error.
- Los datos se calculan desde el snapshot local de web. En compras, hay metricas que suman costos unitarios, no el costo total de cantidad; no presentar esa metrica como gasto total.
- Componente contiene limitacion para `staff`, aunque la ruta App actual solo permite owner/manager.
- Fuente: `precioclaro-web/src/pages/Reportes.tsx`.

### 14. Usuarios

```text
+-------------------------------------------------------------+
| Administrar usuarios                                        |
| Invitar: {correo} {rol: personal/supervisor/propietario} [Invitar]|
| Usuarios registrados                                        |
| correo | rol | estado | acciones                            |
| pendiente: [Reenviar] [Cancelar invitacion]                  |
| activo: [Restablecer contrasena] [Activar/Desactivar]         |
+-------------------------------------------------------------+
```

- Solo owner. Invita por email y rol; muestra cuenta activa/inactiva o invitacion pendiente.
- Pendientes: reenviar o cancelar invitacion (con confirmacion). Cuentas existentes: solicitar restablecimiento de contrasena y activar/desactivar.
- Muestra carga, error, exito y accion en progreso. Debe impedir desactivar al propietario actual o dejar al sistema sin propietario activo; la API es autoridad.
- Fuente: `precioclaro-web/src/pages/Usuarios.tsx`.

### 15. Bitacora

```text
+-----------------------------------------------------------+
| Bitacora                                                  |
| {cuenta} {accion} {buscar detalle/entidad/id/usuario}     |
| Usuario | accion | entidad | fecha/hora | detalle         |
| ...                                                       |
| cargando / aun no hay eventos                             |
+-----------------------------------------------------------+
```

- Owner/manager. Carga eventos persistidos por API y filtra por cuenta, accion y texto de detalle/entidad/ID/usuario.
- Muestra usuario, accion, entidad e identificador, fecha/hora y detalle; no tiene mutaciones.
- La web actual convierte error de carga en lista vacia y muestra el estado vacio; Android deberia distinguir error de cero eventos para diagnostico.
- Fuente: `precioclaro-web/src/pages/Bitacora.tsx`.

### 16. Guia de uso

```text
+---------------------------------------+
| Guia de uso                           |
| [icono] Registro: agregar productos   |
| [icono] Costos: registrar compras     |
| [icono] Consulta: escanear codigo     |
| [icono] Respaldo: exportar datos      |
| [ENTENDIDO]                           |
+---------------------------------------+
```

- Visible a todos. Cuatro bloques informativos: registro, costos, consulta y respaldo.
- `ENTENDIDO` no tiene handler en la web actual: es visual y no guarda estado ni navega.
- Fuente: `precioclaro-web/src/pages/GuiaUso.tsx`.

## Vistas antiguas no enrutadas

- `src/pages/Dashboard.tsx` no esta importada ni tiene ruta. La pantalla inicial actual es Productos.
- `src/pages/RegistroProducto.tsx` no esta enrutada y es una forma legacy; algunos controles como foto/guardar no tienen flujo funcional completo.
- `/productos/nuevo` redirige a `/productos?nuevo=1` y abre el formulario/modal actual de Productos; no abre `RegistroProducto`.
- No crear accesos principales en Android a estas vistas antiguas sin una decision de producto.

## Correspondencia con Android actual

| Vista web | Implementacion movil identificada | Trabajo para lograr paridad |
| --- | --- | --- |
| Inicio de sesion | `LoginActivity` | Contrastar validaciones, errores y acceso a recuperar contrasena. |
| Marco/menu | `MainActivity` | Revisar navegacion, sesion, rol y estados de sincronizacion. |
| Productos | `ProductsActivity` | Completar filtros, busqueda/escaneo, archivados, ticket y acciones funcionales. |
| Detalle | No se identifico una Activity dedicada | Crear detalle con stock, movimientos, compras e historial, confirmando operaciones remotas. |
| Registrar compra | `PurchasesActivity`, `PurchaseFormActivity` | Comparar campos/calculos y verificar la respuesta transaccional de API. |
| Historial de precios | No se identifico una Activity dedicada | Crear vista desde el detalle y definir exportacion solo si se implementa. |
| Proveedores y categorias | `CatalogActivity` | La Activity actual presenta listados sincronizados; falta CRUD/busqueda y permisos segun web. |
| Ofertas | `OffersActivity` | Comparar aplicacion/retiro de promo, fechas, margen y salida/compartir. |
| Etiquetas | `LabelsActivity` | Comparar seleccion, cantidades, formatos, codigo de barras e impresion/compartir. |
| Respaldo | `BackupActivity` | Confirmar import/export, formato, confirmacion, revision remota y rol owner. |
| Reportes | `ReportsActivity` | Completar cinco tipos, filtros, metricas y exportacion segun corresponda. |
| Usuarios | `UsersActivity` | Contrastar acciones de invitacion, estado, permisos y feedback de carga/error. |
| Bitacora | `AuditActivity` | Contrastar filtros y mostrar claramente error distinto de lista vacia. |
| Guia | No se identifico una Activity dedicada | Opcional: ayuda compacta con enlaces a flujos reales, sin boton inerte. |
| Recuperar/restablecer contrasena | No se identifico Activity dedicada | Implementar flujo publico movil con enlaces/deep links si forma parte del alcance. |

Esta tabla es un punto de partida tomado de los nombres de Activities del proyecto Android, no una certificacion de que cada pantalla ya tenga paridad funcional. Validar el codigo de cada Activity antes de cerrar una tarea de implementacion.

## Criterios para implementar paridad

1. Reutilizar la jerarquia: titulo y accion principal, filtros, contenido/lista, estados y acciones secundarias.
2. En telefono, priorizar una columna, formularios por secciones y acciones en menus accesibles; no comprimir tablas web literalmente.
3. Mantener etiquetas claras para loading, vacio, offline, error, conflicto y guardado. Un fallo HTTP no debe parecer lista vacia ni sincronizacion exitosa.
4. No asumir permisos por visibilidad. Validar role en UI para UX y dejar autorizacion final a API.
5. Leer snapshots con `GET /api/data`; usar endpoints de dominio para compras, movimientos, productos, catalogos y usuarios. No usar reemplazo de snapshot para mutaciones normales.
6. No declarar disponible un control web que no tiene accion implementada (por ejemplo CSV en historial o el boton de guia).
7. Registrar en esta tabla cada vista nueva o cambio de campos para que web y Android no diverjan silenciosamente.

## Referencias de origen

- Rutas/roles: `precioclaro-web/src/App.tsx`, `src/components/RoleAccess.tsx`, `src/components/Sidebar.tsx`.
- Marco y sesion: `precioclaro-web/src/components/Layout.tsx`, `src/components/Navbar.tsx`.
- Paginas: `precioclaro-web/src/pages/`.
- Contratos y reglas del proyecto: `.github/copilot-instructions.md`.