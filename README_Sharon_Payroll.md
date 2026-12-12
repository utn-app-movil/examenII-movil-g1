# Examen II – Payroll (Nómina)

**Estudiante:** Sharon Yolanda Jacamo Alvarado  
**Profesor:** Ever Barahona Mendoza  
**Curso:** Programación de Dispositivos Móviles I – UTN  
**Rama:** `sharon`

## Lo que realicé

Trabajé en el módulo de Nómina que nos asignó el profesor. Me basé en el README del proyecto y en Swagger. Utilicé el código que ya venía en el proyecto y realicé los cambios necesarios para que funcionara.

- Conecté el listado, el guardado, la modificación y la eliminación directamente con la API.
- Acomodé el formulario con los datos personales, el puesto, el salario bruto y las horas extra. Quité los campos que no correspondían al README.
- Agregué las validaciones de los datos y los mensajes de éxito o error.
- Cargué los puestos, los porcentajes de ley y los tipos de cambio desde la API y los guardé en Room. El formulario utiliza los puestos y porcentajes guardados en la base de datos.
- Agregué el usuario de la sesión (`createdBy`) al guardar y modificar, y utilicé el `recordId` de la API para actualizar y eliminar.
- Agregué las tres tablas de catálogo y la migración de la base de datos de la versión 2 a la 3 sin borrar las tablas anteriores.

## Errores que encontré y cómo los solucioné

| Error encontrado | Solución que apliqué | Evidencia |
| --- | --- | --- |
| Al guardar, la API daba error 400, pero el registro aparecía en la lista porque se guardaba localmente. | Corregí el repositorio para revisar la respuesta de la API y no dar por guardado un registro rechazado. | [Error 400](evidencias_payroll/03_debug_error_400.png) · [Registro local](evidencias_payroll/04_registro_local_incorrecto.png) · [Guardado corregido](evidencias_payroll/12_debug_crear_201.png) |
| Las deducciones estaban fijas en un 10%, las horas extra en cero y no se enviaba el puesto. | Agregué el selector de puestos, las horas extra y el cálculo con los porcentajes activos del catálogo. También corregí los datos que se envían a la API. | [Debugging antes](evidencias_payroll/05_debug_calculo_original.png) · [Formulario corregido](evidencias_payroll/06_formulario_corregido.png) |
| Los catálogos se guardaban en una sola tabla general. | Agregué las tablas que pide el README y conecté las consultas y el guardado de los catálogos en Room. | [Antes](evidencias_payroll/08_catalogos_antes.png) · [Porcentajes](evidencias_payroll/09_porcentajes_ley.png) · [Puestos](evidencias_payroll/10_puestos.png) · [Tasas](evidencias_payroll/11_tasas_cambio.png) |
| El código de eliminar usaba la cédula y podía borrar localmente aunque la API fallara. | Cambié la eliminación para usar el `recordId` y revisar la respuesta de la API antes de quitar el registro del listado. | [Debugging de eliminación](evidencias_payroll/15_debug_eliminar_200.png) · [Listado actualizado](evidencias_payroll/16_listado_final.png) |

## Pruebas realizadas

Realicé las pruebas en mi teléfono Xiaomi conectado a Android Studio. La aplicación compiló y pude ingresar a Nómina. También utilicé puntos de interrupción para revisar las respuestas de la API.

| Prueba | Resultado | Evidencia |
| --- | --- | --- |
| Compilación y ejecución | BUILD SUCCESSFUL | [Captura](evidencias_payroll/01_compilacion.png) |
| Inicio de sesión | Acceso al menú principal | [Captura](evidencias_payroll/02_inicio_sesion.png) |
| Carga del catálogo | HTTP 200 OK | [Captura](evidencias_payroll/07_debug_catalogo_200.png) |
| Crear empleado | HTTP 201 Created | [Captura](evidencias_payroll/12_debug_crear_201.png) |
| Modificar empleado | HTTP 200 OK | [Captura](evidencias_payroll/13_debug_actualizar_200.png) |
| Empleado duplicado | HTTP 409 Conflict | [Captura](evidencias_payroll/14_debug_duplicado_409.png) |
| Eliminar empleado | HTTP 200 OK y desaparece del listado | [Captura](evidencias_payroll/15_debug_eliminar_200.png) · [Listado](evidencias_payroll/16_listado_final.png) |

También comprobé en Database Inspector que las tablas tenían datos: `tbl_puestos` con 6 puestos, `tbl_porcentajes_ley` con 2 registros y `tbl_tasas_cambio` con 3 monedas.

![Formulario de nómina en ejecución](evidencias_payroll/06_formulario_corregido.png)
