# Examen II – Módulo Capacitación (Train)

**José Pablo Ríos Brenes** · Grupo 2 · Rama `jp-rios` · Prefijo `train_`

Inscripción de personas a cursos: lista y CRUD conectados directo a la API (`api/trainings`). El catálogo de cursos y la nota mínima se descargan al abrir la pantalla y se guardan en Room.

---

## Errores encontrados

### Error 1: La app se cerraba al entrar a Training
**Cómo lo encontré:** Al tocar TRAINING la app se cerraba. En Logcat salía `UninitializedPropertyAccessException`: el `repository` del `TrainViewModel` era `lateinit` y nunca se inicializaba (`TrainViewModel.kt:13` y `:15`).

<img src="evidencias/train/01-crash-emulador.png" width="220"> <img src="evidencias/train/02-crash-logcat.png" width="600">

**Solución:** Quité el `lateinit`. Ahora el repositorio entra por el constructor del ViewModel, con una `Factory` que usa `RepositoryFactory.getTrainRepository()`. La pantalla ya abre.

<img src="evidencias/train/03-pantalla-abre.png" width="220">

### Error 2: La lista salía vacía y no se descargaba el catálogo
**Cómo lo encontré:** Puse un breakpoint en `TrainRepository.fetchCatalog()` y vi que nunca llegaba a `return list`: caía en el `catch` y leía Room vacío. `TrainApiService` no tenía las anotaciones de Retrofit (`@GET`, `@POST`, `@PUT`, `@DELETE`, `@Body`, `@Path`), y el `try/catch` escondía el error.

<img src="evidencias/train/04-breakpoint-catch.jpg" width="420"> <img src="evidencias/train/05-breakpoint-sin-datos.jpg" width="420">

**Solución:** Agregué las anotaciones con los endpoints de la API. La lista ya trae los registros de la API.

### Error 3: Los datos no coincidían con la API
**Cómo lo encontré:** En la lista salía `()` vacío. La API manda `approved` (Boolean) y `phone` como texto, pero `TrainEntity` y `TrainModel` tenían `status`, `completionDate` y `phone` como `Int`. Además, la lista y el CRUD se guardaban en Room, y el enunciado dice que Room es solo para la sesión y los catálogos.

<img src="evidencias/train/06-lista-campos-incorrectos.png" width="250">

**Solución:** Corregí los campos de `TrainEntity` y `TrainModel` para que coincidan con la API. La lista y el CRUD van directo a la API.

<img src="evidencias/train/07-lista-corregida.png" width="250">

### Error 4: Guardar y eliminar siempre decían "éxito"
**Cómo lo encontré:** En `TrainRepository`, `save()` y `delete()` siempre devolvían `true` y guardaban en Room aunque la API fallara.

**Solución:** Ahora devuelven `true` solo si la API responde bien. Si falla, se muestra el mensaje de la API (por ejemplo el 409 cuando la persona ya aprobó ese curso, que es el control de duplicados).

### Error 5: No se enviaba `createdBy`
**Cómo lo encontré:** La API exige `createdBy` en POST y PUT, y el código no lo mandaba.

**Solución:** Se toma el `userId` de la sesión guardada en Room (`user_session`). En Logcat se ve `"createdBy":"USR-047"`.

### Error 6: Se usaba la cédula en vez del `recordId`
**Cómo lo encontré:** Al tocar un registro se mandaba la cédula (`obj.id`), y el PUT/DELETE también la usaban. Una persona puede tener varios cursos y la API identifica cada registro por su `recordId` (`TRAIN-0001`).

**Solución:** En `onItemClick` envío `item.recordId`, y el CRUD usa `GET`, `PUT` y `DELETE` con `api/trainings/{recordId}`.

### Error 7: El catálogo no se guardaba completo
**Cómo lo encontré:** `fetchCatalog()` solo guardaba los cursos y perdía la nota mínima.

**Solución:** Creé las tablas `tbl_cursos` (`CourseEntity`) y `tbl_nota_minima` (`MinimumGradeEntity`) con su DAO y `@Upsert`, y las registré en `AppDatabase` subiendo la versión. El catálogo se descarga al entrar a la pantalla y el layout lo lee desde Room.

### Error 8: Datos hardcoded y sin prefijo
**Cómo lo encontré:** El CRUD tenía valores fijos (instructor, horas, nota, estado) y los cursos fijos en checkboxes. El layout no tenía el prefijo `train_` y los textos estaban escritos directo.

**Solución:** El curso se elige en un Spinner cargado desde Room, las horas salen del catálogo y "Aprobado" se calcula con la nota mínima. Los IDs llevan `train_` y los textos están en `train_strings.xml`, porque `strings.xml` no se puede modificar.

### Observación sobre la API
El enunciado pide escoger varios cursos y una fecha, pero la API guarda un curso por registro y no tiene campo de fecha. Seguí la API, como indicó el profesor.

---

## Pruebas en el emulador

| Formulario | Registro guardado |
|---|---|
| <img src="evidencias/train/08-formulario-catalogo.png" width="250"> | <img src="evidencias/train/09-registro-guardado.png" width="250"> |
| El curso viene de Room, las horas se llenan solas y "Aprobado" se marca solo con nota ≥ 70. | La API respondió `201 Created` (`TRAIN-0002`, `createdBy: USR-047`) y el registro aparece en la lista. |

---

## Cambios realizados

- **TrainViewModel:** Factory y repositorio por constructor.
- **TrainApiService:** anotaciones de Retrofit y endpoint `getById`.
- **TrainRepository:** catálogo en Room; lista, guardar y eliminar directo a la API; `createdBy` desde la sesión.
- **TrainEntity / TrainModel:** campos iguales a la API.
- **TrainCatalogEntities y TrainCatalogDao (nuevos):** tablas `tbl_cursos` y `tbl_nota_minima`.
- **AppDatabase:** registro de las tablas nuevas y versión de la base de datos.
- **TrainCrudActivity:** Spinner, validaciones (cédula, teléfono, correo, nota), diálogo de confirmación y mensajes de la API.
- **TrainListActivity:** IDs con `train_` y envío del `recordId`.
- **activity_train_crud / activity_train_list:** IDs con prefijo `train_`.
- **train_strings.xml (nuevo):** textos del módulo.
