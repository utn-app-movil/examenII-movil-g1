Error percibido 1: Después de iniciar sesión podía entrar a la pantalla principal, pero al abrir Med Checking la aplicación se cerraba.

Revisión: Consulté Logcat y encontré que MedViewModel usaba el repositorio antes de inicializarlo. Capturas: captures/loginerror.png y captures/loginerror2.png.

Solución: En MedViewModel.kt importé MedRepository, ApiClient y MedApiService. Inicialicé el repositorio con los DAO de Med y catálogos y el servicio de la API.

Verificación: La compilación terminó correctamente. Falta probar en el emulador que Med Checking abra sin cerrarse.
