## Examen II - Saray Castillo

Mi módulo es el de Registro de autonomía por carga de vehículos eléctricos (VehListActivity y VehCrudActivity).
Trabajé en la rama saray y seguí los requerimientos del README del repositorio.
Para cada problema explico qué pasaba, cómo lo encontré y qué hice para arreglarlo.

## Problema - La app se cerraba al entrar a Vehicle

Cuando tocaba el botón VEHICLE la aplicación se cerraba de inmediato.
Revisé el Logcat y salía un error diciendo que el repositorio del ViewModel nunca se había creado.

![Error en el Logcat al entrar a Vehicle](evidencias/01_logcat_crash.png)

Puse un breakpoint en la lista y con Evaluate revisé el ViewModel para confirmar que el repositorio estaba vacío.

![Breakpoint en la lista](evidencias/02_breakpoint_list.png)

![Revisando el ViewModel con Evaluate](evidencias/03_evaluate_viewmodel.png)

Para arreglarlo hice que VehViewModel cree el repositorio al iniciar, usando la base de datos y el servicio del API.

## Problema - La app no se conectaba al API

Después de arreglar lo anterior la lista seguía vacía y no salía ningún error en pantalla.
En el Logcat vi que Retrofit se quejaba porque a las funciones de VehApiService les faltaba indicar si eran GET, POST, PUT o DELETE.

![Error de Retrofit en el Logcat](evidencias/04_logcat_http_annotation.png)

Con el debugger fui paso por paso dentro de la función del catálogo y vi que el error se caía directo en el catch, por eso nunca se mostraba nada.

![Breakpoint en la función del catálogo](evidencias/05_breakpoint_getcatalog.png)

![El error se va directo al catch](evidencias/06_step_catch.png)

![La lista solo mostraba lo que había en Room](evidencias/07_fallback_room.png)

Le agregué a cada función su tipo de petición y su ruta según el swagger del API.

## Problema - La lista salía con los datos vacíos

Ya con la conexión funcionando, la lista mostraba los registros pero sin nombre, sin placa y sin marca.

![Lista con los campos vacíos](evidencias/08_lista_campos_vacios.png)

Revisé en el Logcat lo que respondía el API y me di cuenta de que los nombres de los campos no eran los mismos que tenía el modelo de la app.

![Respuesta del API en el Logcat](evidencias/09_logcat_json_api.png)

![Campos que manda el API](evidencias/10_logcat_json_campos.png)

Cambié VehModel y VehEntity para que tengan los mismos campos que manda el API, como cédula, nombre, apellidos, teléfono, correo, dirección, vehículo, autonomía, baterías, marca, tipo, fecha y createdBy.

## Problema - Los tipos de vehículo estaban escritos a mano

El spinner de tipo de vehículo mostraba opciones que estaban escritas directamente en el código y que no existen en el API.

![Tipos de vehículo escritos a mano](evidencias/11_spinner_tipos_quemados.png)

Además el catálogo solo guardaba las marcas y no los tipos.
Lo arreglé para que al entrar a la lista se descargue el catálogo del API y se guarde en Room en las tablas tbl_marcas y tbl_tipos_vehiculo.
Agregué esas dos tablas al final de AppDatabase y subí la versión a 3.
Ahora los dos spinners leen las opciones desde Room.

![Tipos de vehículo que vienen del API](evidencias/14_spinner_tipos_api.png)

## Problema - La app decía que guardaba aunque no fuera cierto

Cuando la app se reiniciaba se perdía el token y el API respondía que no estaba autorizada.
Aun así la app decía que se había guardado y metía el registro en la lista como si nada.

![Guardado falso con error 401](evidencias/12_guardado_falso_401.png)

También pasaba que el API rechazaba los datos por estar incompletos y la app igual volvía a la lista como si todo estuviera bien.
Lo arreglé de tres formas.
Primero, el ViewModel recupera el token de user_session si se perdió.
Segundo, el guardado y el borrado ahora van directo al API y solo dicen que salió bien si el API responde que sí.
Tercero, si el API responde con un error, la app muestra el mensaje que manda el API.

## Problema - Room no dejaba abrir la app

Al cambiar las tablas la app se cerraba con un error de Room porque la estructura cambió y la versión era la misma.

![Error de Room](evidencias/13_room_schema.png)

Al principio lo resolví borrando los datos de la app desde el emulador.
Después, cuando agregué las tablas de catálogo, subí la versión de la base de datos a 3 y ya no volvió a pasar.

## Problema - Salía el mensaje Job was cancelled

Si tocaba el botón de guardar dos veces seguidas salía el mensaje Job was cancelled.

![Mensaje Job was cancelled](evidencias/17_job_cancelled.png)

Esto pasaba porque la pantalla se cerraba mientras la petición seguía en camino y el repositorio lo tomaba como un error.
Hice que el repositorio deje pasar esa cancelación sin tratarla como error y que no se pueda guardar dos veces mientras se está guardando.

## Otros arreglos

- Al tocar un registro de la lista se mandaba la cédula en vez del código del registro, así que no se podía editar ni borrar bien.
- El botón de eliminar también usaba la cédula, lo cambié para que use el código del registro.
- Los textos del formulario estaban escritos directamente en el layout, los pasé a archivos de strings en español y en inglés.
- El campo createdBy ahora se llena con el usuario que inició sesión.
- El buscador de la lista ahora busca por cédula, nombre, placa y tipo de vehículo.

## Validaciones

Antes de enviar los datos al API la app revisa que esté todo bien.

- Todos los campos tienen que estar llenos.
- La cédula tiene que tener de 9 a 12 números.
- El teléfono tiene que tener 8 números.
- El correo tiene que ser válido.
- La autonomía tiene que ser mayor a 0.
- Las baterías tienen que estar entre 0 y 100.
- La batería final tiene que ser mayor que la inicial.
- La fecha tiene que tener el formato correcto y no puede ser en el futuro.

![Aviso de campos incompletos](evidencias/15_validacion_campos.png)

![Aviso de autonomía en 0](evidencias/16_validacion_autonomia.png)

## Pruebas en el emulador

Después de los arreglos probé todo el módulo en el emulador.

El registro que creé aparece en la lista.

![Registro creado en la lista](evidencias/18_lista_registro_creado.png)

Edité el registro cambiando la autonomía y la batería inicial, y el API lo actualizó.

![Editando el registro](evidencias/19_editar_formulario.png)

![Registro actualizado](evidencias/20_editar_guardado.png)

Intenté registrar la misma carga dos veces y el API no lo permitió.

![Carga repetida rechazada](evidencias/21_duplicado_409.png)

Eliminé el registro, la app pidió confirmación y después desapareció de la lista.

![Confirmación para eliminar](evidencias/22_eliminar_confirmacion.png)

![Registro eliminado](evidencias/23_eliminado_lista.png)

## Malas prácticas en archivos que no se podían modificar

- En ApiClient el token solo se guarda en memoria, entonces si Android cierra la app se pierde y las peticiones fallan. Lo ideal sería que ApiClient lo tome de user_session, yo lo resolví desde mi ViewModel.
- En ApiClient se imprime en el Logcat todo lo que se manda y se recibe, incluyendo la contraseña del login y el token. Lo ideal sería que eso solo se haga en modo de pruebas.
- En Person el teléfono es un número entero, pero el API lo maneja como texto. Si un teléfono empezara con 0 se perdería ese número, lo ideal sería que fuera texto.
