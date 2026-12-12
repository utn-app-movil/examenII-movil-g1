# Examen II – Desarrollo de Aplicaciones Móviles

**Estudiante:** Diana Gómez Alvarado · **Grupo:** 1
**Escenario:** 22 – Campañas de Marketing (`Mark`, prefijo `mark_`)
**Rama:** `diana` → PR hacia `development` · **Título del PR:** `DianaGomez-Marketing`

---

## 1. Resumen

Se corrigió el módulo de Marketing para que la lista y el CRUD (POST, PUT y DELETE) trabajen directo contra el API (`/api/campaigns`). Room se usa solo para la sesión y los catálogos, como pide el README. El catálogo `GET /api/campaigns/catalog` se guarda en Room en `tbl_canales_difusion` y `tbl_limites_presupuesto`, y desde ahí se llenan los Spinners y se valida el presupuesto máximo por canal. Todo POST y PUT envía `createdBy` con el usuario logueado.

### Archivos modificados / creados

| Archivo | Cambio |
|---|---|
| `viewmodel/MarkViewModel.kt` | `repository` inicializado con `RepositoryFactory` |
| `data/remote/MarkApiService.kt` | Anotaciones Retrofit (`@GET`, `@POST`, `@PUT`, `@DELETE`, `@Body`, `@Path`) |
| `data/repository/MarkRepository.kt` | Lista desde API (StateFlow), save/delete con resultado real, catálogo a Room |
| `data/local/MarkEntity.kt` | Campos `code`, `leader`, `province`, `actualExpense`, `active`; `phone` como String; sin `?:` innecesarios |
| `domain/model/MarkModel.kt` | Mismos campos nuevos |
| `data/local/MarkCatalogEntities.kt` (nuevo) | `MarkChannelEntity` (`tbl_canales_difusion`), `MarkBudgetLimitEntity` (`tbl_limites_presupuesto`) |
| `data/local/MarkCatalogDao.kt` (nuevo) | DAO con `@Upsert` para canales y límites |
| `data/local/AppDatabase.kt` | Registro de las 2 entidades nuevas, `markCatalogDao()`, versión 3 (indicado por el profesor) |
| `data/repository/RepositoryFactory.kt` | `getMarkRepository` usa `markCatalogDao()` |
| `MarkCrudActivity.kt` | Spinners desde Room, campos código/líder/provincia, validaciones, `createdBy`, `recordId`, carga ordenada |
| `MarkListActivity.kt` | Abre el CRUD con `recordId` |
| `res/values/mark_strings.xml`, `res/values-en/mark_strings.xml` (nuevos) | Mensajes de validación en español e inglés |

---

## 2. Errores encontrados y solución

### Error 1 – La app se cae al abrir Marketing
**Causa:** en `MarkViewModel.kt`, `lateinit var repository` nunca se inicializa y `itemsFlow` lo usa al crear el ViewModel → `UninitializedPropertyAccessException`.
**Solución:** `private val repository = RepositoryFactory.getMarkRepository(application)`.

![Crash en Logcat](evidencias/error1_crash.png)
![Código con el error](evidencias/error1_code.png)
![Código corregido](evidencias/fix1_code.png)
![Pantalla de Marketing abre](evidencias/fix1_list.png)

### Error 2 – Ninguna llamada al API funciona
**Causa:** `MarkApiService` no tiene anotaciones de Retrofit → `IllegalArgumentException: HTTP method annotation is required`. No se nota en la app porque el `catch` del repositorio solo hace `printStackTrace()`.
**Solución:** se agregaron `@GET("api/campaigns/catalog")`, `@GET("api/campaigns")`, `@POST("api/campaigns")`, `@PUT("api/campaigns/{id}")`, `@DELETE("api/campaigns/{id}")` con `@Body` y `@Path("id")`.

![Logcat del error](evidencias/error2_logcat.png)
![Interfaz sin anotaciones](evidencias/error2_code.png)
![Interfaz corregida y API respondiendo 200](evidencias/fix2_code.png)

### Error 3 – Guardar siempre dice "éxito" aunque el API falle
**Causa:** `MarkRepository.save()` no revisa `isSuccessful`; ante un error guarda en Room y devuelve `true`. La campaña aparecía en la lista aunque el servidor respondió 400.
**Solución:** `save()` devuelve `res.isSuccessful` y `false` en el `catch`. Ya no se guarda en Room.

![Toast de éxito falso](evidencias/error3_toast.png)
![Logcat: el servidor no guardó](evidencias/error3_logcat.png)

### Error 4 – Eliminar usa la cédula en lugar del `recordId`
**Causa:** `MarkListActivity` abre el CRUD con `obj.id` (cédula) y `doDelete()` elimina con `txtId`. El API espera el `recordId` (ej. `MARK-0001`) → `404 Not Found`. Como la cédula se puede repetir, se podría afectar otro registro. Además `delete()` siempre devolvía `true` y el PUT también usaba la cédula.
**Solución:** la lista envía `recordId`; `doDelete()` usa `currentId`; el modelo lleva `recordId = currentId` para el PUT; `delete()` devuelve el resultado real.

![DELETE con cédula → 404](evidencias/error4_delete.png)
![Código corregido](evidencias/fix4_code.png)

### Error 5 – La lista se muestra desde Room y no desde el API
**Causa:** `getAllFlow()` lee `tbl_marketing` y `syncList()` solo hace upsert, por lo que aparecían registros que no existen en el servidor. Incumple el README (la lista va directo al API).
**Solución:** el repositorio mantiene un `MutableStateFlow` que se llena con `GET /api/campaigns`; `getById()` también consulta el API.

![Lista con registro inexistente](evidencias/error5_list.png)
![Lista corregida](evidencias/fix5_list.png)

### Error 6 – Canales hardcoded y límites de presupuesto ignorados
**Causa:** `MarkCrudActivity` (línea 40) arrancaba con `"Digital", "TV", "Radio", "Prensa"`; "Digital" y "TV" no existen en el catálogo. `fetchCatalog()` ignoraba `budgetLimits`.
**Solución:** la lista arranca vacía y se llena desde Room; el catálogo se guarda en `tbl_canales_difusion` y `tbl_limites_presupuesto` (cambio en `AppDatabase` indicado por el profesor).

![Canales hardcoded](evidencias/error6_code.png)
![Spinner con canales del API](evidencias/fix6_spinner.png)
![Canales desde Room](evidencias/fix_channels_room.png)

### Error 7 – Campos del layout que no se guardan
**Causa:** el layout tiene `txtCode`, `txtLeader` y `spnProvince`, pero el Activity no los enlazaba y el modelo no tenía esos campos (se enviaba `targetAudience` vacío). El Spinner de provincia quedaba vacío.
**Solución:** se agregaron `code`, `leader`, `province` (y `actualExpense`, `active` del README) al modelo y entity; provincia desde `tbl_provincias` (Room); el código no se puede editar en modo actualizar.

![Provincias desde Room](evidencias/fix_provinces_room.png)

### Error 8 – No se envía `createdBy`
**Causa:** `doSave()` nunca asigna `createdBy`. El API responde `400 VALIDATION_ERROR` (`createdBy: Campo requerido`; también `phone: Debe ser de tipo texto`).
**Solución:** se lee `userId` de `user_session` y se envía con `model.copy(createdBy = userId)`. `phone` viaja como String en `MarkEntity`.

![POST rechazado con 400](evidencias/error8_createdby.png)

### Error 9 – Sin validaciones
**Causa:** solo se validaban `id` y `campaignName`; un presupuesto inválido se convertía en `0.0` sin avisar.
**Solución:** campos obligatorios, cédula de 9 a 12 dígitos, presupuesto > 0, presupuesto ≤ límite del canal, canal dentro del catálogo, provincia seleccionada, formato de fecha `yyyy-MM-dd`, fecha inicio ≤ fecha fin y duplicados (mismo código o nombre, excluyendo el registro en edición).

![Cédula inválida](evidencias/val_id.png)
![Presupuesto 0](evidencias/val_budget.png)
![Presupuesto sobre el límite del canal](evidencias/val_limit.png)

### Error 10 – Al editar se podía perder el canal seleccionado
**Causa:** el catálogo y `loadExistingData()` se lanzaban en corrutinas paralelas; si los datos llegaban antes que el catálogo, `setSelection` usaba una lista vieja.
**Solución:** una sola corrutina: primero `loadCatalogs()` y después `loadExistingData()`.

### Error 11 – Textos hardcoded
**Causa:** Toast "Por favor complete los campos requeridos." y textos del `fullName` hardcoded.
**Solución:** mensajes en `mark_strings.xml` (es/en). Los mensajes se muestran traducidos según el idioma del dispositivo.

### Error 12 – Malas prácticas en el módulo
- `MarkEntity.toDomain()` usaba `?:` sobre tipos no nulos (código muerto) → eliminado.
- El botón Eliminar en modo "nuevo" no hacía nada → ahora muestra un mensaje.
- Catálogo guardado con texto repetido en `master_catalogs` → tablas propias con DAO.

---

## 3. Malas prácticas en archivos que no se pueden modificar (solo se documentan)

- **`Person.phone` es `Int`:** pierde ceros a la izquierda y no admite `+506`; el API exige texto (`phone: Debe ser de tipo texto`). Debería ser `String`.
- **`Person.birthDate`** usa `LocalDate.now()` como valor por defecto.
- **`ApiClient`:** logging en nivel `BODY` siempre; expone en Logcat el token y la contraseña del login. Debería activarse solo en debug. `BASE_URL` hardcoded (mejor en `buildConfigField`).
- **Manifest:** `usesCleartextTraffic="true"` innecesario (el API es HTTPS).
- **`LoginActivity`:** textos hardcoded en español.
- **`AppDatabase`:** `fallbackToDestructiveMigration()` borra los datos al cambiar de versión.
- **Clase `util`** en minúscula (convención Kotlin: `Util`).
- **Swagger:** la lista de *Servers* solo ofrece `localhost:3000` y `10.0.2.2:3000`, no el servidor de Azure, por lo que "Try it out" no funciona desde el navegador.
- Los errores 1 y 2 (ViewModel sin inicializar y servicios sin anotaciones) se repiten en los demás módulos del proyecto base; solo se corrigió el de Marketing.

---

## 4. Funcionalidad final

![Crear campaña: guardada en el API](evidencias/crud_create.png)

- **Lista:** `GET /api/campaigns`.
- **Crear:** `POST /api/campaigns` con `createdBy`.
- **Actualizar:** `PUT /api/campaigns/{recordId}` (código bloqueado).
- **Eliminar:** `DELETE /api/campaigns/{recordId}` con confirmación.
- **Catálogo:** `GET /api/campaigns/catalog` → Room (`tbl_canales_difusion`, `tbl_limites_presupuesto`) → Spinner de canal y límite de presupuesto.
