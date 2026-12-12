# Examen 2 - Módulo Farmacia


## Errores que encontré

### Error 1: La app se cerraba al abrir Farmacia

Abría la pantalla de Farmacia y la app se cerraba. En el Logcat salía `UninitializedPropertyAccessException` y apuntaba a `PhaViewModel`. La variable `repository` estaba con `lateinit`, o sea que se declaraba sin valor para llenarla después. El problema es que `itemsFlow` se arma en la misma línea y ya usa `repository`, pero en ese momento todavía estaba vacía.

Lo arreglé dándole valor a `repository` desde el inicio con `RepositoryFactory.getPhaRepository(...)`, igual que en los otros módulos.

Antes:


lateinit var  repository: IBaseRepository<PhaEntity>


Después:


private val repository: IBaseRepository<PhaEntity> = RepositoryFactory.getPhaRepository(application.applicationContext)

![Error 1](app/capturas/errores/Error1.png)
### Error 2: Las llamadas al API no tenían la ruta

En `PhaApiService` los métodos estaban escritos pero sin las etiquetas de Retrofit. Sin `@GET`, `@POST`, `@PUT`, `@DELETE`, `@Path` y `@Body`, Retrofit no sabe a qué ruta llamar, así que nada de Farmacia podía funcionar. coloque las rutas en el Swagger y las puse una por una.

Antes:


suspend fun getAll(): Response<ApiResponse<List<PhaEntity>>>
suspend fun delete( id: String): Response<ApiResponse<Unit>>


Después:


@GET("api/pharmacy-stock")
suspend fun getAll(): Response<ApiResponse<List<PhaEntity>>>

@DELETE("api/pharmacy-stock/{recordId}")
suspend fun delete(@Path("recordId") id: String): Response<ApiResponse<Unit>>

![Error 2](app/capturas/errores/Error2.png)

### Error 3: No se usaba la sesión y el `createdBy` iba vacío

El módulo no leía la sesión de Room. Por eso `createdBy` iba vacío y el API respondía con error. Tampoco había nada que impidiera crear o borrar sin haber iniciado sesión. Agregué `getCurrentUserId()`, que lee la sesión, pone el token en `ApiClient` y devuelve el `userId`. Si no hay sesión, devuelve `null` y la operación no se hace.

Antes:

override suspend fun save(item: PhaModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)


Después:


suspend fun getCurrentUserId(): String? {
    val session = sessionDao.getSession()
    if (session == null || session.token.isEmpty()) return null
    ApiClient.authToken = session.token
    return session.userId
}

override suspend fun save(item: PhaModel, isNew: Boolean): Boolean {
    val userId = getCurrentUserId() ?: return false
    return repository.save(item.copy(createdBy = userId).toEntity(), isNew)
}

![Error 3](app/capturas/errores/Error3-5-9.png)

### Error 4: El catálogo no se guardaba bien en Room

El catálogo se guardaba usando el nombre del medicamento como código, y así podía chocar con otros catálogos. También el formulario pedía el catálogo pero no lo mostraba desde Room. Ahora, al abrir la lista o el formulario, se pide el catálogo al API y se guarda en Room con el código `PHA_` más el `id` que manda el API. Los `CheckBox` se arman leyendo Room. Si el API falla, se usa lo que ya estaba guardado.

Antes:


val list = response.body()?.data?.medicationTypes?.map { it.name } ?: emptyList()
catalogDao.upsertAll(list.map { MasterCatalogEntity(code = it, category = "PHA_CATALOG", description = it) })


Después:


catalogDao.clearCategory("PHA_CATALOG")
catalogDao.upsertAll(types.map {
    MasterCatalogEntity(code = "PHA_" + it.id, category = "PHA_CATALOG", description = it.name)
})
return catalogDao.getByCategory("PHA_CATALOG").map { it.description }

![Error 4](app/capturas/errores/Error4.png)

### Error 5: La entidad tenía campos que el API no manda

`PhaEntity` tenía `medicineCode`, `medicineName`, `quantity`, `unitPrice`, `totalPrice` y `saleDateTime`, que no existen en el JSON. El API manda `medicationTypes`, `totalAmount` y `dateTime`. Por eso los datos no se guardaban bien. Cambié los campos a los del API. Como `medicationTypes` es una lista y Room no guarda listas, hice `PhaConverters.kt` para guardarla como texto. Ese convertidor va solo en la entidad y en el DAO para no tocar `AppDatabase`.

Antes:


val medicineName: String = "",
val quantity: Int = 0,
val totalPrice: Double = 0.0,
val saleDateTime: String = ""


Después:


val medicationTypes: List<String> = emptyList(),
val totalAmount: Double = 0.0,
val dateTime: String = ""


![Error 5](app/capturas/errores/Error3-5-9.png)

### Error 6: La lista buscaba mal y abría el registro equivocado

El buscador usaba `medicineName` y `medicineCode`, que ya no existen. Al tocar un registro se pasaba la cédula y no el `recordId`, y la consulta en Room buscaba por `recordId` o por `id`. Como la cédula no es única, podía abrir otro registro o ninguno. Ahora el buscador usa nombre, apellido, cédula y `recordId`, y siempre se manda el `recordId`.

Antes:


override fun onItemClick(obj: Identifier) {
    util.openActivity(this, PhaCrudActivity::class.java, EXTRA_ID, obj.id)
}


Después:


override fun onItemClick(obj: Identifier) {
    if (obj is PhaModel) {
        util.openActivity(this, PhaCrudActivity::class.java, EXTRA_ID, obj.recordId)
    }
}

![Error 6](app/capturas/errores/Error6-7.png)


### Error 7: El formulario tenía los medicamentos escritos a mano

Había tres `CheckBox` fijos y al guardar escribía "Gripofria" y "MED-001". Si no marcabas nada, igual guardaba eso. Ahora los `CheckBox` se crean en código dentro de `pha_llMedications`, con la lista que está en Room. Al editar, se marcan los que ya tiene el registro.

Antes:


if (chkCrema.isChecked) selectedMeds.add("Crema")
medicineName = if (selectedMeds.isNotEmpty()) selectedMeds.joinToString(", ") else "Gripofria",
medicineCode = "MED-001"


Después:


for (option in options) {
    val checkBox = CheckBox(this)
    checkBox.text = option
    checkBox.isChecked = selected.contains(option)
    phaLlMedications.addView(checkBox)
}

![Error 7](app/capturas/errores/Error6-7.png)


### Error 8: Borraba con la cédula y los ids no tenían prefijo

Al borrar se mandaba la cédula. Eso podía borrar otro registro. Además el layout usaba ids como `txtId` o `chkCrema` y los textos en español estaban escritos directo en el XML y en los `Toast`. Ahora el formulario guarda el `recordId` que recibe de la lista y lo usa para buscar, editar y borrar. Los ids llevan el prefijo `pha_` y los textos salen de `strings_pha.xml`.

Antes:


val id = txtId.text.toString().trim()
val success = viewModel.delete(id)


Después:


val recordId = currentRecordId!!
val success = viewModel.delete(recordId)




### Error 9: El repositorio decía que guardó aunque el API fallara

`PhaRepository` guardaba en Room y devolvía `true` siempre. Si el API fallaba, la pantalla decía "guardado" y el registro nunca llegaba al servidor. Al borrar pasaba lo mismo. Ahora revisa la respuesta del servidor. Si viene con error, no toca Room y devuelve `false` para que salga el mensaje de error.

Antes:


val updated = res.body()?.data ?: item
dao.upsert(updated)
return true


Después:


val saved = response.body()?.data
if (response.isSuccessful && saved != null) {
    dao.upsert(saved)
    true
} else false

![Error 9](app/capturas/errores/Error3-5-9.png)
![Error 9](app/capturas/errores/Error9.png)

### Error 10: No había validaciones y la fecha se escribía a mano

El formulario aceptaba cualquier cosa: cédula de dos dígitos, nombre vacío, monto en cero y fecha futura. La fecha se escribía como texto, así que era fácil equivocarse en el formato. Hice `validate()` para revisar todo en orden y puse el calendario y el reloj para elegir la fecha.

Antes:


if (id.isEmpty() || name.isEmpty()) {
    Toast.makeText(this, "Por favor complete los campos requeridos.", Toast.LENGTH_SHORT).show()
    return
}


Después:


if (id.length < 9 || id.length > 12 || !id.all { it.isDigit() }) {
    return getString(R.string.pha_error_id)
}
if (name.isEmpty()) return getString(R.string.pha_error_name)
if (phone.isNotEmpty() && !phone.all { it.isDigit() }) {
    return getString(R.string.pha_error_phone)
}
if (getSelectedMedications().isEmpty()) return getString(R.string.pha_error_medications)
if (amount == null || amount <= 0) return getString(R.string.pha_error_total_amount)
if (dateTime == null || dateTime.isAfter(LocalDateTime.now())) {
    return getString(R.string.pha_error_date_time)
}

![Error 10](app/capturas/errores/Error10.png)



## Pruebas de la app

### Prueba 1: La lista abre bien

![Prueba 1](app/capturas/pruebas/01-lista.png)

### Prueba 2: El formulario arma los medicamentos desde Room

![Prueba 2](app/capturas/pruebas/02-formulario.png)

### Prueba 3: Editar un registro

![Prueba 3](app/capturas/pruebas/02-formulario.png)

![Prueba 3](app/capturas/pruebas/03-editar.png)

### Prueba 4: Validar la cédula


![Prueba 4](app/capturas/pruebas/04-validacion-cedula.png)

### Prueba 5: Validar el monto y la fecha

![Prueba 5](app/capturas/pruebas/05-validacion-monto-fecha1.png)

### Prueba 6: Crear un registro

![Prueba 6](app/capturas/pruebas/01-lista.png)

![Prueba 6](app/capturas/pruebas/06-crear.png)

### Prueba 7: Borrar un registro

![Prueba 7](app/capturas/pruebas/07-borrar1.png)
![Prueba 7](app/capturas/pruebas/07-borrar2.png)
![Prueba 7](app/capturas/pruebas/07-borrar3.png)
![Prueba 7](app/capturas/pruebas/07-borrar4.png)
![Prueba 7](app/capturas/pruebas/07-borrar5.png)

### Prueba 8: Sin sesión no deja guardar
![Prueba 8](app/capturas/pruebas/08-Sin-sesión-no-deja-guardar.png)
![Prueba 8](app/capturas/pruebas/08-Sin-sesión-no-deja-guardar2.png)
![Prueba 8](app/capturas/pruebas/08-Sin-sesión-no-deja-guardar3.png)
![Prueba 8](app/capturas/pruebas/08-Sin-sesión-no-deja-guardar4.png)