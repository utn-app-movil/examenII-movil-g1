# PR: Jordan - ProductionOrders

## 1. Descripción de la Funcionalidad Implementada
Se implementó el módulo de **Control de órdenes de producción** respetando el prefijo `Prod`.
Esta funcionalidad permite:
- Registrar órdenes de producción con los siguientes datos: número de orden, productos (selección múltiple a través de CheckBoxes), cantidad, fecha de inicio, fecha de entrega y empresa destino.
- Consumir el API para descargar el catálogo de **Empresas** y almacenarlo localmente en la base de datos (Room) al ingresar a la lista principal (`ProdListActivity`).
- Poblar dinámicamente el listado de empresas (Spinner) en el formulario (`ProdCrudActivity`) leyendo el catálogo desde la base de datos local.
- Realizar las operaciones CRUD conectándose directamente a los endpoints del API correspondientes, garantizando un flujo correcto desde el guardado hasta el pintado en la pantalla de lista.

## 2. Validaciones Aplicadas
- **Cantidad (Quantity):** Debe ser mayor a cero.
- **Fecha de entrega (Delivery Date):** Debe ser posterior a la fecha de inicio (Start Date).
- **Control de Duplicados (Order Number):** Se implementó una verificación asíncrona dentro del flujo de guardado (`doSave()`) que consulta la base de datos a través del `viewModel`. Utilizando `itemsFlow.first()`, se verifica si existe alguna otra orden con el mismo número de orden (`orderNumber`) que no corresponda al ID (cédula) actual (para permitir actualizaciones). Si existe, el sistema interrumpe el guardado y alerta al usuario mediante un Toast.

## 3. Manejo de Errores y Debugging
### Error 1: Cierre Inesperado al ingresar a "Production" (UninitializedPropertyAccessException)
- **Descripción:** Al hacer tap en el botón `Production` desde el menú principal (`MainActivity`), la aplicación se cerraba abruptamente mostrando el mensaje *"Examen 1 keeps stopping"*. El logcat (Debug) indicaba un `UninitializedPropertyAccessException: lateinit property repository has not been initialized`.
<br>![keeps stopping](https://i.imgur.com/KHgvT0x.png)<br>

- **Explicación del Error:** Al abrir `ProdListActivity`, el ViewModel (`ProdViewModel`) intenta acceder a su variable `repository` para llenar la lista. Sin embargo, en el archivo `ProdViewModel.kt` la variable `repository` está declarada con `lateinit` pero **jamás es inicializada** en el constructor.
*(Pegar pantallazo del Logcat mostrando el UninitializedPropertyAccessException aquí)*

- **Solución:** Se inicializó la variable `repository` en el constructor (bloque `init`) del `ProdViewModel`, instanciando el repositorio correcto y pasando el DAO respectivo (`AppDatabase.getInstance(application).prodDao()`) junto con el ApiService de Producción.
```kotlin
    var repository: IBaseRepository<ProdEntity>

    init {
        val database = AppDatabase.getInstance(application)
        val apiService = ApiClient.createService(cr.ac.utn.examenI.data.remote.ProdApiService::class.java)
        repository = cr.ac.utn.examenI.data.repository.ProdRepository(database.prodDao(), database.masterCatalogDao(), apiService)
    }
```
*(Pegar pantallazo del código arreglado en ProdViewModel.kt aquí)*

### Error 2: Prevención de duplicados en número de orden
- **Descripción:** Para evitar que se registren órdenes de producción duplicadas, primero se consulta la base de datos mediante `viewModel.itemsFlow.first()` para obtener la lista actual de órdenes almacenadas. Luego, se utiliza la función `any { ... }` de Kotlin para recorrer cada registro y verificar si existe una orden con el mismo número ingresado por el usuario (`it.orderNumber == orderNum`). Además, se incluye la condición `it.id != currentId`, la cual es fundamental cuando se está editando una orden existente, ya que evita que el sistema considere como duplicado el propio registro que se encuentra abierto. Si ambas condiciones se cumplen, significa que existe otra orden distinta con el mismo número, por lo que se marca como duplicada, se muestra un mensaje de advertencia al usuario mediante un Toast y se interrumpe inmediatamente el proceso de guardado con `return@launch`, garantizando así la integridad y unicidad de los datos.
- **Solución:**
```kotlin
        lifecycleScope.launch {
            // Validacion de Numero de orden duplicado
            val allOrders = viewModel.itemsFlow.first()
            val isDuplicate = allOrders.any { it.orderNumber == orderNum && it.id != currentId }
            if (isDuplicate) {
                Toast.makeText(this@ProdCrudActivity, "Error: El número de orden '$orderNum' ya existe.", Toast.LENGTH_LONG).show()
                return@launch
            }
```

## 4. Buenas Prácticas Aplicadas
- **Nomenclatura:** Todos los nombres de archivos, clases, variables y controles XML están en inglés y utilizan el prefijo `Prod` (ej. `ProdCrudActivity`, `ProdEntity`, `txtOrderNumberProd`).
- **Arquitectura:** Se respeta el uso de ViewModels, Repositories y Room (orientación a objetos).
- **Herencia Correcta (OOP):** Se corrigió la herencia de `ProdModel`. Inicialmente heredaba de `Person` (lo cual obligaba a tener Nombre, Apellidos, Correo para una orden de producción, lo cual es incorrecto a nivel de objetos). Se cambió para heredar limpiamente de `Identifier`.
- **UX en Fechas (Mejora):** En lugar de dejar que el usuario digite manualmente las fechas, se bloqueó la edición manual y se implementó un `DatePickerDialog` combinado con un `TimePickerDialog` garantizando el formato correcto `yyyy-MM-dd HH:mm`.

## 5. Excepciones y Archivos Restringidos (Justificaciones)
De acuerdo a los lineamientos del examen, si una mala práctica requería tocar un archivo restringido, se debía documentar la solución:
1. **Archivo `AppDatabase.kt`:** Los lineamientos indicaban no modificar este archivo. Sin embargo, al ajustar `ProdEntity` a los requerimientos reales (agregando `deliveryDate` y quitando los campos de persona), la base de datos de Room crasheaba por un error de integridad (`Room cannot verify the data integrity`). La **única solución técnica posible** en Room para aplicar un cambio de esquema es subir la versión de la base de datos. Por lo tanto, se modificó `AppDatabase.kt` únicamente para cambiar `version = 2` a `version = 3`.
2. **Archivo `strings.xml` (Textos Hardcoded):** La rúbrica pide evitar el hardcoding, pero al mismo tiempo prohíbe modificar el archivo `strings.xml`. Ante esta contradicción de los lineamientos, se optó por dejar los títulos nuevos del layout (`activity_prod_crud.xml`) como textos directos (ej. "Fecha Inicio"), respetando la regla principal de no tocar los archivos prohibidos.
