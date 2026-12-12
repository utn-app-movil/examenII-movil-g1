# Proyecto corriendo correctamente

![Evidencia de la página 1](evidencias/pagina-01-1.png)

## 1- Repositorio sin inicializar

**Archivo:** `EnsViewModel.kt`

Al ejecutar la aplicación e ingresar al módulo de pólizas de seguros, la aplicación se cerraba automaticamente. Esto pasa pq el repositorio se estaba utilizando antes de ser inicializado, provocando el error, se corrigio inicializando el repositorio antes de utilizarlo, conectándolo con la bd y el servicio de la API.

![Evidencia de la página 2](evidencias/pagina-02-1.png)

![Evidencia de la página 2](evidencias/pagina-02-2.png)

**CORREGIDO:**

![Evidencia de la página 3](evidencias/pagina-03-1.png)

## 2- Falta de anotaciones en Retrofit

**Archivo:** `EnsApiService.kt`

Al ingresar al módulo de pólizas, el listado esta vacío. El error IllegalArgumentException: HTTP method annotation is required, pasa pq los métodos del servicio no tenían las anotaciones necesarias para comunicarse con la API.

![Evidencia de la página 4](evidencias/pagina-04-1.png)

**CORREGIDO:**

![Evidencia de la página 4](evidencias/pagina-04-2.png)

## 3- Carga incompleta de catálogos

**Archivos:** `EnsRepository.kt`, `EnsViewModel.kt` y `EnsCrudActivity.kt`.

Se encontro que la API devolvía correctamente los catálogos de empresas y tipos de seguro. Sin embargo, el repositorio únicamente procesaba las empresas y la Activity utilizaba valores definidos manualmente. Se modificó el repositorio para almacenar ambos catálogos en labd Room. También se modificaron el ViewModel y la Activity para consultar estos datos y cargar las listas desplegables. Y asi se cargaran correctamente usando el API

![Evidencia de la página 5](evidencias/pagina-05-1.png)

**CORREGIDO:**

![Evidencia de la página 6](evidencias/pagina-06-1.png)

## 4-Validación y guardado incorrecto de pólizas

**Archivos:** `EnsRepository.kt`, `EnsCrudActivity.kt` y `EnsApiService.kt`.

Se encontro que la API rechazaba el registro porque el teléfono se enviaba como número y el campo createdBy estaba vacío. Se convirtió el teléfono a String y se obtuvo el identificador del usuario autenticado desde Room. También se corrigió la validación de la respuesta de la API, se agregó la anotación @JvmSuppressWildcards para evitar errores en Retrofit y se validó el ingreso de la prima.

![Evidencia de la página 7](evidencias/pagina-07-1.png)

**CORREGIDO GUARDADO EXITOSAMENTE:**

![Evidencia de la página 8](evidencias/pagina-08-1.png)

## 5- Identificador incorrecto al editar pólizas

**Archivos:** `EnsListActivity.kt` y `EnsDao.kt`.

Mediante el debugging se identificó que la aplicación utilizaba la cédula del asegurado para seleccionar una póliza, en lugar del recordId generado por la API. Esto podía provocar errores al editar registros, ya que una persona puede tener varias pólizas. Se modificó la Activity y el DAO para utilizar el recordId al seleccionar y consultar una póliza. Después de realizar los cambios, se comprobó que la edición funciona correctamente cambiando el monto de 50000 a 600000.

![Evidencia de la página 9](evidencias/pagina-09-1.png)

**CORREGIDO:**

![Evidencia de la página 10](evidencias/pagina-10-1.png)

## 6- Eliminación incorrecta de pólizas

**Archivos:** `EnsCrudActivity.kt` y `EnsRepository.kt`.

Se encontro que la aplicación utilizaba la cédula del asegurado en lugar del recordId para eliminar una póliza. Se modificó la eliminación para utilizar el identificador único generado por la API. También se corrigió el repositorio para eliminar el registro de Room únicamente cuando la respuesta del servidor fuera exitosa.

![Evidencia de la página 11](evidencias/pagina-11-1.png)

**CORREGIDO ELIMINADO:**

![Evidencia de la página 12](evidencias/pagina-12-1.png)
