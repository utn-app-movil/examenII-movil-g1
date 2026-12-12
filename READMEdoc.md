Error percibido 1: Después de iniciar sesión podía entrar a la pantalla principal, pero al abrir Med Checking la aplicación se cerraba.

Solución: Logcat mostró que MedViewModel usaba el repositorio antes de inicializarlo. En MedViewModel.kt importé MedRepository, ApiClient y MedApiService, y luego inicialicé el repositorio. Capturas: captures/loginerror.png y captures/loginerror2.png.

Cambio 2: Conexión del catálogo y listado de Med.

Motivo: El examen pide cargar los medicamentos desde la API y guardarlos en Room, mientras el listado se consulta directamente a la API. Postman confirmó que el catálogo devuelve id y nombre de cada medicamento y que la lista devuelve los registros de prescripciones.

Implementación: Se agregaron las rutas de Med en MedApiService.kt y un modelo para leer la lista. MedRepository guarda id y nombre del catálogo en Room. MedListActivity muestra los registros recibidos de la API. Captura: captures/med_list.png.

Cambio 3: Lectura de una prescripción.

Motivo: Al tocar un registro del listado, el formulario debe mostrar los datos de ese registro obtenidos por su recordId.

Implementación: MedCrudActivity consulta GET /api/prescriptions/{recordId} y muestra los datos del paciente, presión, peso, altura, oxigenación y fecha en los campos existentes. Captura: captures/med_detail.png.

Cambio 4: Selección de medicamentos y guardado remoto.

Motivo: El formulario necesita elegir varios medicamentos del catálogo local y enviar los datos reales de enfermería a la API.

Implementación: Se añadió el selector de medicamentos al layout Med. El formulario valida la presión arterial y los campos numéricos, toma createdBy de la sesión en Room y envía POST o PUT a /api/prescriptions. Después de PUT vuelve a consultar el registro para confirmar que los cambios se conservaron. Captura: captures/med_edit.png.

Cambio 5: Borrado remoto.

Motivo: El CRUD debe eliminar el registro seleccionado por su recordId en la API.

Implementación: El formulario pide confirmación, llama DELETE /api/prescriptions/{recordId} y comprueba que el registro ya no esté disponible antes de informar éxito. Capturas: captures/med_delete_before.png, captures/med_delete_confirm.png y captures/med_delete_after.png.
