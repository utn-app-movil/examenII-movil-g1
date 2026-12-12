# Francisco-Biblioteca: Módulo LIB (Reserva de libros)

Examen II, Móviles. Implementación del módulo de reserva de libros (CRUD) para la app Android, consumiendo la API REST con Retrofit y guardando datos locales en Room.

## 1. Descripción de lo implementado

### Funcionalidad
- **Lista de reservas** (`LibListActivity`): muestra las reservas, con búsqueda por nombre, libro o sede y un botón para agregar. Al abrirla sincroniza con `GET /api/books` y muestra los datos desde Room.
- **CRUD de reservas** (`LibCrudActivity`): crear, editar y eliminar reservas directamente contra la API (`POST`, `PUT`, `DELETE /api/books`).
- **Datos del lector:** `id` (cédula), `name`, `firstName`, `lastName`, `phone`, `email`, `address`.
- **Datos de la reserva:** `reservedBooks` (checkboxes), `branch` (Spinner), `resDate`, `retDate` y `createdBy` (el `userId` de la sesión guardada en Room).
- **Sedes:** al abrir la pantalla se llama `GET /api/books/catalog`, se guardan con `@Upsert` en la tabla `tbl_sedes_biblioteca` de Room y el Spinner se llena desde Room.
- **Validaciones:** campos obligatorios, cédula de 9 a 12 dígitos, teléfono numérico, correo válido, al menos un libro, sede seleccionada, formato de fecha `yyyy-MM-dd HH:mm`, `retDate > resDate` y control de duplicados (mismo lector, misma sede y misma fecha de reserva).

### Arquitectura y estándares
- Prefijo `lib_` en layouts, IDs de vistas y strings. Nombres de código en inglés.
- Sin textos hardcodeados: los strings están en `lib_strings.xml` (con versión `values-en`) y se reutilizan los de `strings.xml` cuando existen.
- Herencia y POO: `LibModel` extiende `Person`; `LibViewModel` implementa `IBaseViewModel` y `LibRepository` implementa `IBaseRepository`.
- Token y `userId` se leen de `user_session` (Room). El token se restaura si Android recrea el proceso.
- `LibReservationDto` convierte entre el modelo local y el JSON del API (`resDate`, `retDate`, `reservedBooks` como lista, `phone` como texto).

## Reutilización de código existente
- **Interfaces e infraestructura:** `IBaseViewModel`, `IBaseRepository`, `RepositoryFactory`, `ApiClient`, `ApiResponse`, `UserSessionDao`.
- **Modelo:** `LibModel` hereda de `Person`; se reutilizan `LibEntity`, `LibDao`, `LibCatalogDto` y `BranchDto`.
- **UI:** `ListAdapter`, `OnItemClickListener`, `activity_item_list.xml`, `menu_crud.xml`.
- **`util`:** `openActivity`, `formatDateTime`, `parseStringToDateTimeModern`, `showDialogCondition`, `showProgressDialog` y `EXTRA_ID`.
- **`strings.xml`:** los mensajes genéricos de guardado, eliminación, duplicado y "no encontrado".
- **Código nuevo solo cuando no existía equivalente:** `lib_strings.xml` (textos propios del módulo, `strings.xml` no se podía modificar), `LibReservationDto` (el JSON del servidor no coincidía con `LibEntity`) y `LibBranchEntity`/`LibBranchDao` (la tabla `tbl_sedes_biblioteca` que pide el enunciado).

### Archivos
**Nuevos:** `lib_strings.xml` (values y values-en), `LibReservationDto.kt`, `LibBranchEntity.kt`, `LibBranchDao.kt`.

**Modificados:** `LibApiService.kt`, `LibRepository.kt`, `LibViewModel.kt`, `LibCrudActivity.kt`, `LibListActivity.kt`, `activity_lib_crud.xml`, `activity_lib_list.xml`, `RepositoryFactory.kt` (solo la función de Lib) y `AppDatabase.kt` (entidad de sedes, DAO y versión 3, autorizado por el profesor).

## 2. App corriendo (pruebas)

### 2.1 Abrir Library
Al entrar se cargan el catálogo (`GET /api/books/catalog`) y la lista (`GET /api/books`), ambos con respuesta 200.

![Lista de reservas](screenshots/prueba1.png)
![Logcat: GET catalog y books](screenshots/prueba2.png)

### 2.2 Spinner de sedes
Las sedes vienen del catálogo, se guardan en Room y se muestran en el Spinner.

![Spinner de sedes](screenshots/prueba3.png)
![Logcat: catálogo de sedes](screenshots/prueba4.png)

### 2.3 Período máximo por sede
El servidor rechaza un préstamo más largo que el máximo de la sede (por ejemplo, 7 días en Sede Atenas).

![Reserva de más de 7 días en Atenas](screenshots/prueba5.png)
![Logcat: respuesta del servidor](screenshots/prueba6.png)

### 2.4 Validaciones
| Caso | Pantallazo |
|---|---|
| Campos vacíos | ![Campos vacíos](screenshots/prueba7.png) |
| Teléfono y correo inválidos | ![Teléfono y correo](screenshots/prueba8.png) |
| Sin libro seleccionado | ![Sin libro](screenshots/09-validation-no-book.png) |
| Fecha mal escrita | ![Fecha mal escrita](screenshots/10-validation-date-format.png) |
| Devolución antes de la reserva | ![Orden de fechas](screenshots/11-validation-date-order.png) |

### 2.5 Crear (POST)
![Formulario de creación](screenshots/12-create-form.png)
![Reserva creada en la lista](screenshots/13-create-success.png)
![Logcat: POST /api/books (201)](screenshots/14-create-logcat.png)

### 2.6 Duplicado
No se permite otra reserva con la misma cédula, sede y fecha de reserva.

![Mensaje de duplicado](screenshots/15-duplicate.png)

### 2.7 Editar (PUT)
![Formulario de edición](screenshots/16-edit-form.png)
![Logcat: PUT /api/books/{recordId} (200)](screenshots/17-edit-logcat.png)

### 2.8 Eliminar (DELETE)
![Diálogo de eliminación](screenshots/18-delete-dialog.png)
![Logcat: DELETE /api/books/{recordId} (200)](screenshots/19-delete-logcat.png)

### 2.9 Búsqueda
![Búsqueda por texto](screenshots/20-search-1.png)
![Resultado filtrado](screenshots/21-search-2.png)

### 2.10 Persistencia en Room
Al cerrar y volver a abrir la app, la lista se muestra desde Room y luego se refresca con el servidor.

![Persistencia (1)](screenshots/22-room-1.png)
![Persistencia (2)](screenshots/23-room-2.png)

## 3. Evidencias de debugging

### 3.1 Crash al abrir Library
- **Error:** `UninitializedPropertyAccessException: lateinit property repository has not been initialized`.
- **Causa:** en `LibViewModel`, `repository` era un `lateinit var` y `itemsFlow` lo usaba en su inicializador, que se ejecuta al construir el ViewModel, antes de que `repository` tuviera valor.
- **Solución:** `repository` se inicializa con `RepositoryFactory.getLibRepository(application)` y se declara antes de `itemsFlow`.

![Logcat: excepción](screenshots/24-crash-logcat.png)
![Stack trace](screenshots/25-crash-trace.png)
![Library abierta tras la corrección](screenshots/26-crash-fixed.png)

### 3.2 Cédula rechazada por el servidor
- **Error:** `400 VALIDATION_ERROR: id: Debe tener de 9 a 12 dígitos, sin guiones.`
- **Causa:** el servidor valida el formato de `id`, pero esa regla no está en el enunciado. La app solo exigía que el campo no estuviera vacío.
- **Solución:** `LibCrudActivity.doSave()` valida `\d{9,12}` antes de enviar y muestra el error en el campo (`lib_error_id`).
- **Propuesta:** documentar las reglas de validación en el OpenAPI.

![Error en el campo de cédula](screenshots/27-id-error-app.png)
![Logcat: 400 del servidor](screenshots/28-id-error-logcat.png)

### 3.3 Libro inexistente
- **Error:** `400 BOOK_NOT_FOUND: El libro 'El Principito' no existe.`
- **Causa:** la lista de libros de la app (del código original) tenía un título que el servidor no tiene. `GET /api/books/catalog` solo devuelve `branches`, no libros.
- **Solución:** `lib_books` solo contiene los títulos que el servidor acepta.
- **Propuesta:** que el catálogo devuelva también la lista de libros, para no duplicarla en la app.

![App con el libro rechazado](screenshots/29-book-error-app.png)
![Logcat: BOOK_NOT_FOUND](screenshots/30-book-error-logcat.png)

### 3.4 Errores detectados al revisar el código (corregidos)
| Problema | Causa | Solución |
|---|---|---|
| El `PUT` usaba la cédula en vez del `recordId` (`LIB-0001`) | `toEntity()` asignaba `recordId = id` cuando venía vacío | La Activity conserva el `recordId` cargado y se usa en `PUT` y `DELETE` |
| La app decía "guardado" aunque la API fallara | El repositorio capturaba la excepción, guardaba solo en Room y devolvía `true` | Se evalúa `response.isSuccessful`, se devuelve `false` si falla y Room solo se actualiza tras una respuesta correcta |
| El JSON no coincidía con el API | Se enviaba `reservationDateTime`/`returnDateTime`, `phone` como número y `reservedBooks` como texto | `LibReservationDto` con `resDate`, `retDate`, `phone` como texto y `reservedBooks` como lista |
| `createdBy` no se enviaba | La Activity no lo asignaba | `LibViewModel.save()` lo toma de `user_session` |
| Libros y sede hardcodeados | La sede era un `EditText` y los libros estaban en el código | Sedes desde Room (Spinner) y libros desde `lib_strings.xml` |
| Token perdido tras recrearse el proceso | `ApiClient.authToken` solo vive en memoria | `LibViewModel` lo restaura desde `user_session` |
| Filas locales duplicadas | Se guardaba una fila con `recordId = cédula` y luego otra con `LIB-xxxx` | Room solo se actualiza con la respuesta del servidor |


## 4. Problemas en archivos base (no modificados)
| Archivo | Problema | Propuesta |
|---|---|---|
| `ApiClient` | URL de Azure hardcodeada. El logging en nivel `BODY` expone el token y la contraseña en Logcat | URL por `BuildConfig` y logging solo en builds de debug |
| `ApiClient` | `LocalDateTimeAdapter` escribe fechas en formato ISO con `T`, distinto de `yyyy-MM-dd HH:mm` del examen. El `catch` del `read` es redundante | Un formato configurable, o mantener las fechas como `String` en los DTO (lo que hace este módulo) |
| `MainActivity` | `checkSession` asigna el token de forma asíncrona, así que se puede navegar antes de que esté listo | Esperar la sesión antes de habilitar los botones |
| `AppDatabase` | `fallbackToDestructiveMigration()` puede borrar la sesión sin avisar. Para registrar la tabla de sedes hubo que subir la versión | Definir migraciones reales |
| `IBaseViewModel` | `save` devuelve solo `Boolean`, sin el motivo del error | Devolver un resultado con mensaje |
| `util` | La clase está en minúscula y `parseStringToDateTimeModern` acepta formatos alternos sin avisar | Renombrar a `Util` y usar un parser estricto |
| `strings.xml` | `app_name` dice "Examen 1" | "Examen II" |