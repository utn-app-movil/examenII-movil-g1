# Errores y Soluciones — Módulo de Alquileres (`Rent`)

## Error #1 — Inconsistencia de dominio entre la vista (`RentCrudActivity` / `activity_rent_crud.xml`) y el modelo/API (`RentModel` / `RentEntity`)

**Problema:**
El layout `activity_rent_crud.xml` y `RentCrudActivity.kt` venían implementados bajo un dominio erróneo de alquiler de vehículos (`spnVehicleType` con valores quemados `"Hatchback"`, `"Sedan"`, `"SUV"`, `"Microbus"`, `txtPlate`, `txtMileage` y `txtDriverLicense`), mientras que el modelo (`RentModel`), la entidad de Room (`RentEntity`) y los endpoints de Azure (`GET /api/rentals` y `GET /api/rentals/catalog`) corresponden a alquiler de propiedades (`province`, `canton`, `district`, `propertyCode`, `monthlyRent`, `deposit`, `startDate`, `endDate`). Además, al guardar (`doSave`) y al cargar datos para editar (`loadExistingData`), los campos estaban cruzados (la placa como dirección de la propiedad, el kilometraje como renta mensual y la licencia como depósito) y la ubicación geográfica tenía valores fijos (`San José`, `San José Central`, `Merced`).

*Código de alquiler de autos con valores quemados:*
*(imagen)*

*Datos reales de alquiler de propiedad:*

<img width="550" height="382" alt="error1_autos_quemados" src="https://github.com/user-attachments/assets/b8fce4db-6a6f-4360-8996-3160ba70fe1b" />


**Solución:**
* Se ajustó el layout `activity_rent_crud.xml` y la lógica de `RentCrudActivity.kt` para que correspondan al flujo real de alquiler de propiedades que maneja la API.
* Se eliminaron los campos de vehículos y los valores quemados, integrando en su lugar los 3 selectores territoriales en cascada (`spnProvince` -> `spnCanton` -> `spnDistrict`) y el selector de propiedades (`spnProperty`) cargados directamente desde Room tras sincronizar con `/api/rentals/catalog`.
* Se corrigió el mapeo tanto al crear como al editar registros para que cada campo del formulario coincida con su propiedad en `RentModel` y `RentEntity`, incluyendo el envío del usuario autenticado (`createdBy` / `updatedBy`) desde `user_session`.

---

## Error #2 — `RentApiService.kt` no tiene anotaciones de Retrofit (`@GET`, `@POST`, `@PUT`, `@DELETE`, `@Path`)

**Problema:**
Los 5 métodos (`getCatalog()`, `getAll()`, `create()`, `update()`, `delete()`) estaban declarados sin las rutas HTTP de Retrofit (`@GET("api/rentals/catalog")`, `@GET("api/rentals")`, `@POST("api/rentals")`, `@PUT("api/rentals/{id}")`, `@DELETE("api/rentals/{id}")`), provocando un `IllegalArgumentException` en tiempo de ejecución al invocarlos.

<img width="617" height="622" alt="error1_datos_propiedad" src="https://github.com/user-attachments/assets/c876e326-7865-44a3-beca-239eb184712d" />


**Solución:**
* Se agregaron las anotaciones y rutas HTTP correspondientes en `RentApiService.kt`: `@GET("api/rentals/catalog")` en `getCatalog()`, `@GET("api/rentals")` en `getAll()`, `@POST("api/rentals")` en `create(@Body item: RentEntity)`, `@PUT("api/rentals/{id}")` en `update(@Path("id") id: String, @Body item: RentEntity)` y `@DELETE("api/rentals/{id}")` en `delete(@Path("id") id: String)`.

---

## Error #3 — `RentViewModel.kt` tiene `lateinit var repository` sin inicializar (`UninitializedPropertyAccessException`)

**Problema:**
En `RentViewModel`, `repository` estaba declarado como `lateinit var repository: IBaseRepository<RentEntity>` y en la línea siguiente (`override val itemsFlow = repository.getAllFlow()...`) se accedía inmediatamente al instanciar el ViewModel desde `by viewModels()`, provocando un cierre inesperado (crash) al abrir `RentListActivity` o `RentCrudActivity`.

<img width="710" height="335" alt="error2_retrofit_anotaciones" src="https://github.com/user-attachments/assets/72ab0b43-fb54-4a25-9932-254491f2caf6" />


**Solución:**
* Se eliminó la propiedad `lateinit var repository` sin inicializar y se heredó de `AndroidViewModel(application)` para obtener `AppDatabase.getInstance(application)`.
* Se instanció directamente `RentRepository` dentro de `RentViewModel` inyectando `rentDao()`, `masterCatalogDao()`, `ApiClient.createService(RentApiService::class.java)`, `territoryDao()` y `userSessionDao()`, exponiendo además los métodos de consulta territorial en cascada, propiedades, sincronización remota y validación de duplicados.

---

## Error #4 — `RentRepository.kt` oculta fallos reales de la API (`save` y `delete` siempre devuelven `true`) y no guarda la jerarquía territorial ni usa la API como fuente directa

**Problema:**
En `save()` y `delete()`, si la llamada a la API fallaba (`!res.isSuccessful` o lanzaba excepción), el repositorio capturaba el error, guardaba localmente en Room y retornaba `true` como si se hubiera guardado o eliminado en el servidor, generando falsos positivos. Además, `fetchCatalog()` solo extraía `properties?.map { it.name }` y descartaba `provinces`, `cantons` y `districts`, dejando vacías las tablas `tbl_provincias`, `tbl_cantones` y `tbl_distritos` necesarias para los 3 Spinners en cascada.

<img width="697" height="262" alt="error3_viewmodel_lateinit" src="https://github.com/user-attachments/assets/16efe0d7-61ac-4af7-9092-b9a4bef59b9c" />


<img width="652" height="80" alt="error4_repository_catalog" src="https://github.com/user-attachments/assets/6069a175-3104-4afb-81cc-bef89dac75c4" />


**Solución:**
* Se reemplazó el flujo local en `RentRepository.kt` por un `MutableStateFlow` respaldado directamente por `GET /api/rentals`, de modo que `save()` y `delete()` retornan `true` únicamente cuando `response.isSuccessful` es verdadero y ejecutan `syncList()` para refrescar el listado remoto.
* En `fetchCatalog()` se implementó la persistencia mediante `@Upsert` en Room de provincias (`tbl_provincias`), cantones (`tbl_cantones`), distritos (`tbl_distritos`) y propiedades (`tbl_catalogos`) recibidas desde `GET /api/rentals/catalog`.
* Se integró la consulta a `userSessionDao.getSession()` dentro de `save()` para enviar automáticamente el usuario autenticado en `createdBy` y `updatedBy`.

---

## Error #5 — `RentListActivity.kt` no consulta directamente la API REST para listar registros y usa hint quemado en español en `activity_rent_list.xml`

**Problema:**
En `RentListActivity`, `itemsFlow` leía exclusivamente de `dao.getAllFlow()` sin sincronizar directamente con la respuesta de `GET /api/rentals`, y `activity_rent_list.xml` utilizaba un texto de sugerencia (`hint`) quemado en español en el buscador.

**Solución:**
* En `RentListActivity.kt` se configuró la ejecución de `viewModel.fetchCatalog()` y `viewModel.syncList()` tanto en `onCreate()` como en `onResume()`, desplegando directamente los registros obtenidos desde `GET /api/rentals` y filtrando en tiempo real mediante `txtSearch`.
* En `activity_rent_list.xml` se actualizó el atributo `android:hint` del campo de búsqueda al inglés para mantener la uniformidad de idioma en toda la interfaz del módulo.
