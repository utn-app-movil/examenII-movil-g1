# Examen II: Desarrollo de Aplicaciones Móviles

## 1. Descripción general

Se proporciona un proyecto base en el repositorio:

- **Repositorio:** https://github.com/utn-app-movil/examenII-movil-g1
- **Requerimientos:** consultar el archivo `README.md` del repositorio, según el módulo asignado.
- **Documentación de la API (Swagger):** https://examen2-api-movil-asa8hud6ghfddvfv.eastus-01.azurewebsites.net/swagger/

Cada estudiante debe implementar **una funcionalidad específica** dentro del proyecto compartido, incluyendo una pantalla con operaciones **CRUD** (crear, consultar, actualizar y eliminar).

## 2. Requerimientos técnicos y de implementación

1. Todos los archivos nuevos y su código deben estar escritos **en inglés**.
2. Cada estudiante debe crear su propia rama (**branch**) a partir de `development`, implementar los cambios, resolver los conflictos que correspondan y crear un **Pull Request (PR)** hacia `development`.
3. El título del PR debe seguir el formato **`NombrePersona-NombreEscenario`**. Ejemplo: `EverBarahona-Incidents`.
4. El PR debe incluir:
   - Descripción de la funcionalidad implementada, ya sea en la descripción del PR o en un archivo Markdown (`.md`) nuevo.
   - Capturas de pantalla que demuestren que la aplicación se ejecuta en un emulador o dispositivo físico.
   - Evidencias del proceso de depuración (*debugging*) utilizado para identificar errores.
   - Explicación de los errores encontrados y de sus respectivas soluciones.
5. Se debe respetar el **prefijo asignado** en los nombres de `Activities`, clases y objetos XML, incluidos `layouts`, `TextView`, `Button` y otros componentes relacionados con el escenario.
6. Las operaciones CRUD deben conectarse **directamente con los endpoints correspondientes** de la API.
7. Cada `Activity` cuenta con datos de catálogo que deben obtenerse desde la API y almacenarse localmente en la base de datos:
   - La consulta y el almacenamiento de los catálogos deben ejecutarse **al ingresar a la pantalla de lista**.
   - Los datos almacenados localmente deben mostrarse y utilizarse en el layout del CRUD, por lo que se deben realizar las modificaciones necesarias a la interfaz.

## 3. Lineamientos y restricciones

- Aplicar buenas prácticas de programación, procurando que la solución tenga calidad adecuada para un entorno de producción.
- **No se permite modificar** los siguientes elementos del proyecto base:
  - `AndroidManifest.xml` (Manifest).
  - Todo lo relacionado con `MainActivity`.
  - Todo lo relacionado con la pantalla de inicio de sesión (*login*).
  - Recursos `String`.
  - Menú.
  - Utilidades (`Útil`).
  - `IBaseViewModel`, `IRepository`, `Country`, `Identifier`, `Person`, `AppDatabase`, `ApiClient`, `ApiResponse`, `AuthApiService`.
  - Todo lo relacionado con `Territory` y `UserSession`.
- Se permite crear clases nuevas relacionadas con el escenario asignado y modificar las `Activities` y los `layouts` correspondientes a dicho escenario.
- Si se identifica una mala práctica cuya corrección requiera modificar un archivo restringido, **no se debe modificar**. Se debe documentar el problema y explicar la solución propuesta.
- Si un endpoint presenta un funcionamiento incorrecto, se debe documentar como parte de los errores encontrados.

## 4. Rúbrica de evaluación

| Criterio | Descripción | Puntaje |
|---|---|---:|
| 1. Ejecución | El proyecto compila, se instala y se ejecuta en un dispositivo físico o emulador. | 20 |
| 2. Funcionalidad | Implementación de la funcionalidad asignada conforme a los requisitos indicados abajo. | 25 |
| 3. Buenas prácticas | Aplicación de orientación a objetos y convenciones de programación. | 5 |
| **Total** | | **50** |

### 4.1. Funcionalidad (25 puntos)

Se evaluará:

- CRUD completo, incluida la verificación de registros duplicados, la actualización y la eliminación.
- Consumo de API y uso de base de datos local.
- Validaciones conforme a los requerimientos e integración de la información.
- Consistencia de los datos.

### 4.2. Buenas prácticas (5 puntos)

Se evaluará:

- Uso apropiado de herencia y programación orientada a objetos.
- Evitar nuevos valores o textos escritos directamente en el código (*hardcoding*).
- Nombres de objetos y variables en inglés.

> **Nota:** Los 25 puntos de funcionalidad y los 5 puntos de buenas prácticas no tienen subdivisiones de puntaje especificadas en el enunciado original.

## 5. Asignación de funcionalidades, prefijos y ramas

| N.º | Funcionalidad | Prefijo de objetos | Nombre de branch |
|---:|---|---|---|
| 1 | Citas | `app_` | `pablo-aguero` |
| 2 | Control de vacunación | `vac_` | `carlos` |
| 3 | Control renovación de licencia | `lic_` | `jose-andres` |
| 4 | Control enfermería | `med_` | `luis-blandon` |
| 5 | Gestión de clientes | `cli_` | `c-bonilla` |
| 6 | Registro Vuelos | `fli_` | `b-conejo` |
| 7 | Alquileres | `rent_` | `yordi` |
| 8 | Eventos | `eve_` | `isaac` |
| 9 | Farmacia | `pha_` | `jeremy` |
| 10 | Reclutamiento | `recru_` | `mario` |
| 11 | Subasta | `bid_` | `krystal` |
| 12 | sinpe | `sin_` | `esmeralda` |
| 13 | Nomina | `pay_` | `sharon` |
| 14 | Inventario | `inv_` | `bryan` |
| 15 | Naviera | `ship_` | `maria` |
| 16 | Biblioteca | `lib_` | `f-quiros` |
| 17 | Tipo de cambio | `exch_` | `yul-reyes` |
| 18 | Capacitación | `train_` | `jp-rios` |
| 19 | Servicio de correo | `notif_` | `nailea` |
| 20 | Contribution dashboard | `dash_` | `kristel` |
| 21 | Seguro | `payen_` | `allen` |
| 22 | Gestión de campañas de marketing | `mark_` | `diana` |
| 23 | Control de pólizas de seguro empresarial | `ens_` | `jimena` |
| 24 | Registro de autonomía por carga | `veh_` | `saray` |
| 25 | Control de órdenes de producción | `prod_` | `jordan` |
| 26 | Monitoreo de calidad del agua | `wat_` | **No especificado** |

> **Pendiente:** No se proporcionó el nombre de la rama para la funcionalidad 26.

## 6. Lista de verificación para la entrega

- [ ] Implementé el escenario asignado conforme al `README.md`.
- [ ] Utilicé el prefijo de objetos correspondiente.
- [ ] Escribí los archivos y el código nuevos en inglés.
- [ ] Implementé las operaciones CRUD y sus validaciones.
- [ ] Integré los endpoints requeridos.
- [ ] Consulté los catálogos al entrar a la lista y los almacené localmente.
- [ ] Mostré y utilicé los datos de catálogo en la interfaz CRUD.
- [ ] Respeté los archivos y componentes restringidos.
- [ ] Verifiqué que la aplicación se instala y funciona en un dispositivo o emulador.
- [ ] Creé mi rama desde `development` y resolví los conflictos aplicables.
- [ ] Abrí el PR hacia `development` con el título solicitado.
- [ ] Documenté la implementación, adjunté capturas y evidencias de debugging y expliqué los errores y sus soluciones.
