# Evidencias – Módulo de Citas

**Estudiante:** Pablo Agüero  
**Rama:** `pablo-aguero`  
**Proyecto:** Examen II – Aplicaciones móviles  
**Módulo:** Citas (`app_`)

## 1. Descripción

Este documento reúne las evidencias de funcionamiento y pruebas realizadas en el módulo de citas. Se incluyen el inicio de sesión, el acceso al formulario, la consulta de catálogos, el registro y listado de citas, las validaciones y las solicitudes realizadas a la API.

## 2. Evidencias de funcionamiento

> Guarda las imágenes dentro de una carpeta llamada `evidencias` en la raíz del proyecto. Los nombres indicados abajo deben coincidir con los archivos de esa carpeta.

### 2.1 Inicio de sesión

![Pantalla de inicio de sesión](evidencias/01-login.png.png)

La aplicación presenta la pantalla de inicio de sesión para ingresar con las credenciales proporcionadas para el examen.

![Inicio de sesión exitoso](evidencias/02-loginExitoso.png.png)

Se muestra el acceso exitoso y el menú principal de la aplicación.

### 2.2 Formulario y catálogos

![Formulario de citas](evidencias/03-formulario.png.png)

Se muestra el formulario para registrar una cita con la información del paciente y los datos requeridos.

![Catálogos de especialidades y médicos](evidencias/04-catalogos.png.png)

Se evidencia la selección de especialidades y médicos mediante listas desplegables.

### 2.3 Listado de citas

![Listado de citas](evidencias/05-listado-citas.png.png)

Se muestra el listado de citas registradas en la aplicación.

## 3. Pruebas, errores y soluciones

### 3.1 Validación de citas duplicadas

![Validación de citas duplicadas](evidencias/06-validacion-duplicados.png.png)

**Situación observada:** durante las pruebas se intentó registrar más de una cita para un mismo paciente. Inicialmente se interpretó que el sistema debía impedir cualquier segunda cita del paciente.

**Análisis:** al repetir la prueba utilizando la misma especialidad y el mismo día, se mostró el mensaje: *“El paciente ya tiene una cita de esa especialidad ese día”*. Al utilizar una especialidad diferente, el sistema permitió el registro.

**Resultado y solución:** se comprobó que la validación corresponde a la combinación de paciente, especialidad y día, no simplemente a que el paciente ya tenga otra cita. El primer resultado no representaba un fallo del sistema, sino una interpretación incorrecta de la condición que se estaba probando.

### 3.2 Validación de fecha y hora

![Validación de fecha y hora](evidencias/07-validacion-fecha.png.png)

**Situación observada:** se realizó una prueba ingresando una fecha y hora que no cumplían la condición requerida.

**Resultado:** la aplicación mostró un mensaje indicando que la fecha y hora de la cita deben ser posteriores a la fecha y hora actuales.

**Solución:** se verificó el comportamiento de la validación y se comprobó que la aplicación impide continuar con una fecha que no cumple la condición establecida.

## 4. Verificación de los endpoints

### 4.1 Consulta de catálogos – GET

![Respuesta GET de catálogos](evidencias/09-endpoints-get.png.png)

Se verificó la solicitud GET al endpoint de catálogos. La respuesta observada fue **HTTP 200**, con información de especialidades y médicos.

### 4.2 Eliminación de citas – DELETE

![Respuesta DELETE](evidencias/08-endpoints-delete.png.png)

Se verificó la solicitud DELETE para eliminar una cita. La respuesta observada fue **HTTP 200** y el mensaje de respuesta indica: *“Cita eliminada correctamente”*.

**Observación:** en estas capturas no se evidencia un fallo de los endpoints GET o DELETE; ambas solicitudes muestran respuestas exitosas.

## 5. Verificación de la sesión y base de datos local

![Inspección de la base de datos](evidencias/10-sesion.png)

Mediante Database Inspector se observa el registro de la sesión del usuario en la tabla `user_session`, incluyendo los datos de usuario y el rol.

## 6. Conclusión

Las evidencias muestran el acceso a la aplicación, el formulario y listado de citas, la consulta de catálogos, las validaciones de duplicidad y fecha, y las operaciones GET y DELETE contra la API.

Durante las pruebas se aclaró el criterio de la validación de citas duplicadas: se rechaza una cita del mismo paciente para la misma especialidad y el mismo día, mientras que una cita de otra especialidad puede registrarse. También se comprobó la validación de fecha y hora.

Las capturas incluidas no muestran errores de compilación ni trazas de excepciones del entorno de desarrollo. Si durante el desarrollo se corrigieron errores técnicos adicionales, deben agregarse aquí indicando el mensaje original, la causa comprobada, el cambio realizado y una captura del debugging correspondiente.


## 3. Errores identificados

3.1. Inicialización de ViewModels

Se identificó que AppViewModel declara un repositorio mediante lateinit, pero no se observa su inicialización dentro de la clase.

Esto puede ocasionar un error UninitializedPropertyAccessException cuando se intenta utilizar alguna operación del ViewModel.

Posible solución: inicializar el repositorio mediante RepositoryFactory o implementar un ViewModelFactory.

3.2. Manejo incorrecto de errores en operaciones CRUD

En AppRepository se identificó que algunos métodos devuelven true incluso cuando ocurre una excepción durante la comunicación con el servidor.

Esto puede provocar que la aplicación muestre mensajes de éxito aunque los datos no hayan sido registrados o eliminados correctamente.

Posible solución: comprobar el resultado de las respuestas HTTP y devolver el estado real de la operación.

3.3. Seguridad de la información

En ApiClient se utiliza HttpLoggingInterceptor con nivel BODY.

Esta configuración puede exponer información sensible durante las peticiones y respuestas HTTP.

Posible solución: desactivar el registro detallado en producción y evitar mostrar contraseñas o tokens.

3.4. Recuperación de la sesión

En MainActivity se realiza una consulta a Room para verificar si existe una sesión activa.

Sin embargo, la configuración de los botones de navegación se ejecuta sin esperar a que termine la consulta.

Posible solución: completar la verificación de sesión antes de habilitar las opciones de navegación.

3.5. Sincronización de catálogos

En AppRepository se observa que la recuperación de especialidades y doctores utiliza una expresión que selecciona una lista u otra.

Esto puede provocar que uno de los catálogos no se almacene correctamente.

Posible solución: procesar y almacenar ambos catálogos de manera independiente.

3.6. Validación de formularios

En AppCrudActivity se identificó que las validaciones de los campos del formulario son limitadas.

Es necesario verificar los campos obligatorios, los formatos de correo electrónico, los números telefónicos y los datos seleccionados en los Spinner.

Posible solución: implementar validaciones antes de ejecutar las operaciones de creación y actualización.

3.7. Identificación del usuario

El modelo AppModel dispone del atributo createdBy, pero en la construcción del objeto desde AppCrudActivity no se proporciona el identificador del usuario autenticado.

Posible solución: recuperar el identificador desde la sesión almacenada en Room y garantizar que se envíe en las peticiones correspondientes.

3.8. Migraciones de base de datos

En AppDatabase se utiliza fallbackToDestructiveMigration(), configuración que puede ocasionar la pérdida de información cuando se realizan cambios de versión sin migraciones definidas.
