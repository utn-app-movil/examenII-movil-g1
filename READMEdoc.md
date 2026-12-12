Error percibido 1: Después de iniciar sesión podía entrar a la pantalla principal, pero al abrir Med Checking la aplicación se cerraba.

Solución: Logcat mostró que MedViewModel usaba el repositorio antes de inicializarlo. En MedViewModel.kt importé MedRepository, ApiClient y MedApiService, y luego inicialicé el repositorio. Capturas: captures/loginerror.png y captures/loginerror2.png.

Cambio 2: Conexión del catálogo y listado de Med.

Motivo: El examen pide cargar los medicamentos desde la API y guardarlos en Room, mientras el listado se consulta directamente a la API. Postman confirmó que el catálogo devuelve id y nombre de cada medicamento y que la lista devuelve los registros de prescripciones.

Implementación: Se agregaron las rutas de Med en MedApiService.kt y un modelo para leer la lista. MedRepository guarda id y nombre del catálogo en Room. MedListActivity muestra los registros recibidos de la API. Captura: captures/med_list.png.
