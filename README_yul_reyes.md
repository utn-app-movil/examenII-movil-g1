EXAMEN II - DISPOSITIVOS MOVILES I
Modulo: Cambio de Divisas (EXCHANGE)
Prefijo: exch_
Rama: yul-reyes
Estudiante: Yul Reyes

-------
1. DESCRIPCION DEL MODULO

Se implemento el modulo de Cambio de Divisas manteniendo la arquitectura MVVM del proyecto base y el prefijo obligatorio exch_. El modulo consulta los catalogos desde la API REST, los guarda localmente en Room para poblar los controles de la interfaz y ejecuta el listado y las operaciones CRUD directamente contra el backend.

-------
2. ARCHIVOS PRINCIPALES

- ExchListActivity: pantalla de listado y busqueda de registros.
- ExchCrudActivity: formulario para crear, editar y eliminar registros.
- ExchViewModel: comunicacion entre las vistas, el repositorio, Room y Retrofit.
- ExchRepository: consumo de endpoints REST y sincronizacion de catalogos.
- ExchApiService: definicion de las rutas HTTP del modulo.
- ExchEntity y ExchModel: modelo de datos del modulo.
- ExchDao y ExchCatalogDao: acceso local a Room para los catalogos.
- ExchCurrencyEntity, ExchBankEntity y ExchRateEntity: entidades de catalogos en Room.
- AppDatabase: se agregaron unicamente las referencias de exch_ al final del archivo con autorizacion del profesor.

-------
3. ENDPOINTS CONSUMIDOS

- GET /api/exchanges/catalog: obtiene monedas, tasas de cambio y bancos.
- GET /api/currencies/rates: obtiene y actualiza las tasas de cambio.
- GET /api/exchanges: obtiene el listado de transacciones directamente de la API.
- POST /api/exchanges: crea un registro enviando createdBy.
- PUT /api/exchanges/{id}: actualiza un registro usando recordId (o id si no existe recordId) y enviando createdBy.
- DELETE /api/exchanges/{id}: elimina un registro usando recordId (con respaldo por id si devuelve 404).

-------
4. USO DE ROOM (examen_database)

Room se utiliza unicamente para la sesion activa y los catalogos del modulo:

- user_session: lectura de userId del usuario logueado para enviarlo en createdBy al ejecutar POST y PUT.
- tbl_monedas: 3 registros guardados con Upsert (CRC, USD y EUR).
- tbl_tasas_cambio: 3 registros guardados con Upsert (CRC 1.0, USD 515.5 y EUR 560.25).
- tbl_bancos: 6 registros guardados con Upsert (BNCR, BCR, BAC, BP, DAV y PROM).

Las transacciones del listado y el mantenimiento CRUD operan directamente contra la API REST sin almacenarse en Room.

-------
5. VALIDACIONES Y FUNCIONALIDADES

- Carga de selectores de moneda y banco desde Room.
- Actualizacion automatica del tipo de cambio segun la moneda seleccionada.
- Calculo automatico de totalAmountToPay (exchangeRate x amountToExchange).
- Busqueda y filtrado en memoria sobre los registros obtenidos de la API.
- Validacion de campos obligatorios (cedula, nombre, fecha y hora).
- Validacion de tipo de cambio y monto mayores a 0.
- Validacion de fecha y hora no mayor a la actual.
- Campo de telefono restringido a digitos numericos en la interfaz, enviado como String en JSON segun exige la API.
- Bloqueo de guardado si no existe sesion activa en user_session.
- Dialogo de confirmacion antes de eliminar un registro.

-------
6. PRUEBAS REALIZADAS

- Network Inspector: GET /api/exchanges/catalog respondio HTTP 200 (764 B, 90 ms).
- Network Inspector: GET /api/currencies/rates respondio HTTP 200 (257 B, 81 ms).
- Network Inspector: GET /api/exchanges respondio HTTP 200 (1.3 KB, JSON con arreglo data).
- Database Inspector: verificacion de tbl_monedas (3), tbl_tasas_cambio (3) y tbl_bancos (6) con llave primaria code.
- Emulador: verificacion de listado, filtrado en buscador, calculo de monto total y validaciones en formulario.
- Evidencia adicional de pruebas y capturas documentada en el archivo Word de entrega.

-------
7. ERRORES ENCONTRADOS Y SOLUCIONES

- Error de integridad de Room (Room cannot verify the data integrity): se produjo al agregar la propiedad dateTime en ExchEntity, lo que cambiaba el esquema version 2 de tbl_exchanges. Se restauro exchangeDateTime como columna para conservar el esquema exacto.
- Error HTTP 400 VALIDATION_ERROR en dateTime (Campo requerido): ExchEntity tenia @SerializedName(value = "exchangeDateTime", alternate = ["dateTime"]), por lo que Gson enviaba exchangeDateTime al servidor. Se invirtio a @SerializedName(value = "dateTime", alternate = ["exchangeDateTime"]) para enviar dateTime sin modificar el esquema de Room.
- Error HTTP 400 VALIDATION_ERROR en phone (Debe ser de tipo texto): el backend exige phone como String entre comillas. Se mantuvo phone como String en ExchEntity y se agrego InputType numerico e InputFilter en ExchCrudActivity para permitir solo numeros en pantalla.
- Carga de registro al editar o eliminar (ExchViewModel.getById): al abrir ExchCrudActivity con su propia instancia de ViewModel, la lista en memoria estaba vacia. Se ajusto getById para consultar fetchExchangesFromApi() cuando no se encuentre en memoria y recuperar recordId correctamente.

-------
8. CONSIDERACIONES DE INTEGRACION

- No se modificaron archivos restringidos del proyecto base ni modulos de otros companeros.
- Los cambios realizados en AppDatabase se ubicaron al final del archivo segun la instruccion del profesor.
- El trabajo se desarrollo y valido en la rama yul-reyes.