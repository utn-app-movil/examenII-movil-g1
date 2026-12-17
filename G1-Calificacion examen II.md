# Evaluación exhaustiva – Examen II Desarrollo Móvil (26 módulos)

**Revisión:** segunda revisión estricta; análisis estático del código de cada rama (Kotlin, XML, Gradle) contra `README.md`, `swagger.yaml`, `Examen_2_Desarrollo_Movil.md`, `Rubrica_Evaluacion_IA_Android_Examen_II.md` y `analisis_uso_ia_proyecto_android.md`.
**Fecha de corte:** ramas remotas obtenidas con `git fetch --all`; base comparada: `origin/development` (`d395bf3`).
**Alcance:** Activities, ViewModels, repositorios, ApiServices, entidades/DAO, layouts, recursos, dependencias, archivos protegidos, Pull Requests y commits.

---

## 1. Metodología

### 1.1 Estructura de la rúbrica aplicada

La solicitud menciona "E1–E3, F1–F8 y B1–B5", pero la rúbrica oficial (`Rubrica_Evaluacion_IA_Android_Examen_II.md`, líneas 24–67) define **E1–E4 (20 pts), F1–F9 (25 pts) y B1–B4 (5 pts)**. Se usa la estructura oficial, porque es la que suma 50. Los aspectos de reutilización, duplicación de clases o funciones y SOLID se evalúan dentro de **B1 (Orientación a objetos y diseño)**.

| Bloque | Indicadores | Máx. | Política aplicada |
|---|---|---:|---|
| Ejecución | E1 Compilación | 5 | **5 a todos, por instrucción del docente.** La compilación real se informa en §5.5 |
| | E2 Instalación | 5 | **3 a todos ("problemas menores"), por instrucción del docente** |
| | E3 Apertura de pantalla | 5 | **NV**: no hay evidencia de ejecución (capturas o Logcat verificables) |
| | E4 Estabilidad | 5 | **NV**: ídem. Se anotan riesgos estáticos de cierre, pero no se descuentan |
| Funcional | F1 Crear | 3 | POST que cumple el contrato, `createdBy` de la sesión y resultado real. 1 = la petición está bien planteada, pero el flujo no puede completarse |
| | F2 Consultar | 3 | GET al entrar a la lista. −1 si la lista se sirve desde Room; −1 más si conserva registros borrados o desactualizados |
| | F3 Actualizar | 3 | PUT `/{recordId}` con el usuario de la sesión. −1 si el registro se carga con el DAO en lugar del API |
| | F4 Eliminar | 3 | DELETE `/{recordId}` y refresco de la lista |
| | F5 Duplicados | 2 | 2 = regla 409 del escenario comprobada o con tratamiento propio; 1 = solo se muestra el mensaje del servidor, o la regla es incompleta; 0 = regla ajena al Swagger que bloquea datos válidos, o error oculto |
| | F6 API REST | 3 | Rutas, sobre `{data, responseCode, message}`, mensaje del servidor visible y aviso al usuario si falla la carga de lista o catálogos |
| | F7 BD local y catálogos | 3 | API → Room → spinner leído de Room. −1 si el spinner recibe datos del API o de memoria; −1 si hay listas fijas de respaldo |
| | F8 Validaciones | 3 | −1 si faltan formatos (cédula 9–12 dígitos, teléfono 8, correo) o campos obligatorios; −1 por una regla del escenario ausente, −2 por dos o más. Mínimo 1 si hay alguna validación |
| | F9 Consistencia | 2 | Coherencia API ↔ modelo ↔ layout (layout ajustado a los campos del escenario) |
| Buenas prácticas | B1 POO y diseño | 2 | −1 por evitar la factoría, hacer *casts* o usar DAOs en el ViewModel o la Activity; 0 si además hay duplicación, código muerto o varios de esos defectos |
| | B2 Hardcoding | 1 | Solo hardcoding **nuevo** (no se penalizan textos heredados del proyecto base) |
| | B3 Inglés | 1 | Identificadores en inglés |
| | B4 Prefijos y restricciones | 1 | 0 si se modifica un archivo protegido (`AppDatabase`, `ApiClient`, `strings.xml` base, Gradle, código de otro estudiante) o hay ids o clases nuevas sin prefijo. Los ids que nombra el README no se penalizan |

### 1.2 Reglas de calificación

1. **NV ≠ 0.** NV significa "no verificado" y queda **pendiente**; no resta puntos.
2. **Nota sobre 50:** solo se calcula si todos los indicadores están verificados. Como E3 y E4 están en NV para los 26 módulos, **no se publica nota final sobre 50**. Se reportan **puntos confirmados (máx. 40)** y **puntos pendientes (10)**.
3. **Sin doble penalización:** cada defecto se descuenta en un solo indicador:
   - Lista servida desde Room → solo F2. Registro cargado con el DAO antes de editar → solo F3.
   - Perder el mensaje del servidor o no avisar de un fallo de carga → solo F6, salvo que el 409 quede oculto junto a una regla errónea (F5).
   - Guardar o borrar informando un éxito falso → la operación afectada (F1 o F4).
   - Defectos de `createdBy` → F1 (creación) o F3 (actualización).
   - Layout no ajustado → solo F9. Archivos protegidos o prefijos → solo B4.
4. **Fallos compartidos:** los defectos del proyecto base (ver §2) se atribuyen al base. Solo se descuentan si el estudiante **debía corregirlos** según el enunciado y no lo hizo.
5. **IA:** el análisis de uso de IA (§ "Análisis de uso de IA" de cada módulo) es **informativo**. **No produce deducciones**.

### 1.3 Requisito técnico del escenario (recordatorio)

- **ListActivity:** al entrar, descarga los catálogos por REST, los guarda en Room (`MasterCatalogDao`/`MasterCatalogEntity` o tablas propias con prefijo) y obtiene la lista **desde la API**.
- **CrudActivity:** los spinners leen los catálogos **de Room**. Insertar, actualizar, consultar por id y eliminar se hacen **directamente por REST** (sin DAO para el CRUD).
- **`createdBy`** se toma del usuario autenticado mediante `UserSessionDao`.
- **Layout** ajustado a los campos del escenario.
- **Swagger:** `recordId` lo genera la API y es la clave de GET/PUT/DELETE `/{recordId}`. `id` es la cédula (9–12 dígitos) y **puede repetirse**. `createdBy` es obligatorio: 400 `VALIDATION_ERROR` / `CREATED_BY_MISMATCH` si no coincide con el usuario del token. Cada módulo tiene su regla 409 propia.

### 1.4 Segunda revisión estricta

Esta versión sustituye a la anterior. Se volvió a leer el código de las 24 ramas con los mismos criterios para todas, se compararon los campos enviados con el Swagger y se comprobó que cada cita de archivo y línea exista en su rama. Los cambios de puntuación están en §5.4.

---

## 2. Hallazgos compartidos del proyecto base (no atribuibles al estudiante)

| # | Defecto intencional del base | Evidencia | Corrección esperada del estudiante |
|---|---|---|---|
| S1 | `XxxApiService` sin anotaciones Retrofit | p. ej. `LicApiService.kt`, `WatApiService.kt`, `ProdApiService.kt` (0 anotaciones) | Anotar `@GET/@POST/@PUT/@DELETE` con `@Path("recordId")` |
| S2 | ViewModel con `lateinit var repository` usado en el inicializador de `itemsFlow` | `LicViewModel.kt:15`, `WatViewModel.kt:15` → `UninitializedPropertyAccessException` al abrir ListActivity | Inyectar el repositorio por constructor o factoría |
| S3 | `save()` escribe en Room si falla la API y devuelve `true`; `delete()` siempre devuelve `true` | Repositorios base | Propagar el resultado real de la API |
| S4 | Listas de catálogos hardcodeadas en CrudActivity | CrudActivity base | Leer catálogos desde Room |
| S5 | `AppDatabase` versión 2 con `.fallbackToDestructiveMigration()` | `AppDatabase.kt:91` | Archivo protegido: usar `MasterCatalogDao` |
| S6 | Token asignado en el login | `LoginActivity.kt:79` (`ApiClient.authToken = session.token`) | — (habilita `createdBy`) |

**Vacíos del API (no penalizables):**
- El catálogo de eventos no expone `tbl_tipos_evento` (Eve).
- El catálogo de biblioteca no expone `tbl_libros` (Lib).

Usar `string-array` local en esos casos es una solución aceptable si se documenta.

**Riesgos de ejecución detectados estáticamente (informativos; E3/E4 siguen en NV):**
- **Lic y Wat:** cierre determinista por S2 (código base sin cambios).
- **Esquema de Room cambiado sin subir la versión de `AppDatabase`:** App, Vac, Fli, Rent, Bid, Inv, Ship, Notif y Payen. Al actualizar sobre una instalación previa, Room puede cerrar la app por *identity hash* distinto. En una instalación limpia no ocurre.
- **Prod (Jordan):** modifica `ApiClient.kt` (quita los adaptadores `LocalDate` de Gson). Es un riesgo transversal si se integra a `development`. Además, su servicio sin anotaciones impide toda llamada al API.
- **Integración conjunta:** Sin, Pay, Lib, Exch, Dash, Mark, Ens, Veh y Prod suben `AppDatabase` a la versión 3, y Pha y Train a la 4, con esquemas distintos. Habrá conflictos al unir las ramas.

---

## 3. Entregas y Pull Requests

- **Ramas sin entrega:** no hay rama ni PR para **Lic (jose-andres)** ni para **Wat** (módulo sin estudiante asignado). `git log --all` no muestra cambios sobre los archivos `Lic*`/`Wat*` más allá del base.
- **PR contra `main` en lugar de `development`:** #18 (luism), #20 (maria), #21 (f-quiros), #24 (Jordan).
- **Título fuera del formato `NombreApellido-Modulo`:** #7 (Brandon), #12 (Nailea), #24 (Jordan).
- **Descripción vacía o mínima:** #6, #8, #13, #18, #22.

Estos puntos son de proceso. No forman parte de la rúbrica de 50 pts, pero se informan para la retroalimentación.

---

## 4. Evaluación por estudiante

> **Formato de cada módulo:** datos de entrega → tabla de 17 indicadores (máx./obtenido/estado/evidencia) → deducciones con recomendación → confirmados vs pendientes → análisis de uso de IA → preguntas de verificación.
> **Estados:** **C** = confirmado por evidencia estática; **A** = asignado por instrucción del docente; **NV** = no verificado (pendiente).
> En todos los módulos E1 = 5 (A), E2 = 3 (A, "problemas menores"), E3 = NV y E4 = NV. Para no repetirlo, la tabla solo detalla F y B; las filas E se resumen en una línea.

### 4.1 Módulo 1 – Citas médicas (`app_`) – pablo-aguero

**Entrega:** rama `pablo-aguero` (`d927153`), PR #6 "PabloAguero-Citas" → development (sin descripción). 10 commits de código entre 18:31:05 y 18:33:01, más documentación entre 20:02 y 20:22.
**Ejecución:** E1 5 (A; compilación comprobada) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `AppRequest.kt:13-20`: el choque de cita solo se conoce por el mensaje del servidor |
| F6 | 3 | 3 | C | Rutas correctas; muestra el mensaje del servidor y avisa de los fallos de carga |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 2 | C | `AppCrudActivity.kt:140`: solo comprueba que los campos no estén vacíos; no valida cédula (9–12 dígitos), teléfono (8) ni correo |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 2 | C | Responsabilidades separadas y repositorio obtenido por la factoría |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F5 (−1):** `AppRequest.kt:13-20`: el choque de cita solo se conoce por el mensaje del servidor. *Corrección:* mapear el 409 del módulo o comprobar médico + fecha/hora antes del POST.
- **F8 (−1):** `AppCrudActivity.kt:140`: solo comprueba que los campos no estén vacíos; no valida cédula (9–12 dígitos), teléfono (8) ni correo. *Corrección:* validar los tres formatos antes de enviar.
- *Observación sin descuento:* `AppCrudActivity.kt:151` tampoco deja editar citas ya pasadas.

**Confirmado:** 36 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA (informativo, sin deducción):**
- 10 commits con mensajes *conventional commits* en menos de 2 minutos: indica commits preparados o divididos en lote, no un desarrollo incremental.
- El estilo es homogéneo (extensión genérica `appRequest`, `StateFlow`).
- *Rango orientativo:* 40–70 % (no verificable). *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué los 10 commits se registran en 2 minutos? Muestre su historial local.
2. Explique `appRequest`: ¿qué ocurre con una respuesta 409 sin cuerpo?
3. ¿Cómo se actualiza el spinner de médicos al cambiar la especialidad?
4. *Práctica:* agregue la validación de choque médico/fecha/hora antes del POST.

---

### 4.2 Módulo 2 – Vacunación (`vac_`) – carlos

**Entrega:** rama `carlos` (`6add60d`), PR #2 "CarlosAguirre-Vaccination". 2 commits.
**Ejecución:** E1 5 (A; compilación comprobada) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `VacCrudActivity.kt`: sin regla de duplicado; solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `VacListActivity.kt` (`onResume`): los fallos de lista y catálogo solo van a `Log.e` |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 2 | C | `VacCrudActivity.kt:232-236`: el teléfono solo debe ser > 0, no de 8 dígitos |
| F9 | 2 | 1 | C | `VacCrudActivity.kt:76-99`: `txtLocation` y `txtDateTime` se reutilizan con otro significado mediante `setLabel`; el layout no se modificó |
| B1 | 2 | 1 | C | `VacViewModel.kt:20-22,38-42`: el ViewModel usa `catalogDao` y `sessionDao` directamente |
| B2 | 1 | 0 | C | `VacCrudActivity.kt:80-84,217,228,235,240,248,262,270`: textos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F5 (−1):** `VacCrudActivity.kt`: sin regla de duplicado; solo muestra el mensaje del servidor. *Corrección:* comprobar la regla 409 del módulo o mapear su código.
- **F6 (−1):** `VacListActivity.kt` (`onResume`): los fallos de lista y catálogo solo van a `Log.e`. *Corrección:* avisar al usuario cuando falle la carga.
- **F8 (−1):** `VacCrudActivity.kt:232-236`: el teléfono solo debe ser > 0, no de 8 dígitos. *Corrección:* exigir 8 dígitos.
- **F9 (−1):** `VacCrudActivity.kt:76-99`: `txtLocation` y `txtDateTime` se reutilizan con otro significado mediante `setLabel`; el layout no se modificó. *Corrección:* crear controles propios en el layout.
- **B1 (−1):** `VacViewModel.kt:20-22,38-42`: el ViewModel usa `catalogDao` y `sessionDao` directamente. *Corrección:* mover ese acceso al repositorio.
- **B2 (−1):** `VacCrudActivity.kt:80-84,217,228,235,240,248,262,270`: textos incrustados. *Corrección:* pasarlos a recursos `vac_`.

**Confirmado:** 32 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Pocos commits grandes.
- La clase `VacApiException` y `requireData` tienen un estilo de plantilla, pero conviven con atajos manuales (`setLabel`) típicos de una adaptación humana.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué no se modificó el layout? ¿Qué pasa con `contentDescription` y la accesibilidad?
2. Explique el flujo de `VacApiException` hasta el Toast.
3. *Práctica:* agregue un campo `vac_txtNextDose` real y elimine el `setLabel`.

---

### 4.3 Módulo 3 – Control de enfermería (`med_`) – luism

**Entrega:** rama `luism` (`a46043d`), PR #18 "luisBlandon-Controlenfermeria" → **main** (rama destino incorrecta). 3 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `MedCrudActivity.kt`: sin regla de duplicado; solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `MedRepository.kt:11,17`: en los GET muestra "HTTP código" y pierde el `message` del servidor |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `MedCrudActivity.kt:133` no valida formatos de cédula, teléfono y correo; `:137` no exige sistólica > diastólica |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 0 | C | `MedRepository.kt:58-88` conserva `save`/`delete` del base con éxito falso junto a los métodos nuevos; el lector de errores está repetido (`:26-29`, `:47-50`); `MedViewModel.kt:18-19` evita la factoría |
| B2 | 1 | 0 | C | `MedCrudActivity.kt:99,105,107,112,117,134,138,142,146,171` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F5 (−1):** `MedCrudActivity.kt`: sin regla de duplicado; solo muestra el mensaje del servidor. *Corrección:* comprobar la regla 409 del módulo o mapear su código.
- **F6 (−1):** `MedRepository.kt:11,17`: en los GET muestra "HTTP código" y pierde el `message` del servidor. *Corrección:* reutilizar el lector de errores del guardado.
- **F8 (−2):** `MedCrudActivity.kt:133` no valida formatos de cédula, teléfono y correo; `:137` no exige sistólica > diastólica. *Corrección:* agregar ambas validaciones.
- **B1 (−2):** `MedRepository.kt:58-88` conserva `save`/`delete` del base con éxito falso junto a los métodos nuevos; el lector de errores está repetido (`:26-29`, `:47-50`); `MedViewModel.kt:18-19` evita la factoría. *Corrección:* borrar los métodos antiguos, extraer el lector de errores y usar `RepositoryFactory`.
- **B2 (−1):** `MedCrudActivity.kt:99,105,107,112,117,134,138,142,146,171`. *Corrección:* externalizar los textos.
- *Observación sin descuento:* la comparación posterior al PUT (`MedRepository.kt:33-39`) puede mostrar un error aunque el servidor haya guardado.

**Confirmado:** 31 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- La coexistencia de dos API paralelas (legado + nueva) es típica de código generado por partes sin integrar.
- La verificación con un GET tras el PUT es un patrón defensivo poco usual en el curso.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué métodos de `MedApiService` se usan realmente? Elimine en vivo los que no.
2. ¿Por qué hacer un GET después del PUT si el PUT ya devuelve `data`?
3. *Práctica:* agregue la validación sistólica > diastólica.

---

### 4.4 Módulo 4 – Clientes (`cli_`) – c-bonilla

**Entrega:** rama `c-bonilla` (`9cfb179`), PR #14 "CristhianBonilla-Clients". 2 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 2 | C | `CliRepository.kt:18,94-97`: la lista se sirve desde Room, no directamente del API |
| F3 | 3 | 2 | C | `CliRepository.kt:20`: el registro por editar se carga con el DAO |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 2 | C | `CliCrudActivity.kt:315,344`: comprueba `corporateId` y trata el 409 |
| F6 | 3 | 2 | C | `CliRepository.kt:131`: conserva solo el código de error; los fallos de lista y catálogo son silenciosos |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | Campos obligatorios, formatos y reglas del escenario |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `CliViewModel.kt:20`: crea el repositorio sin la factoría y lo expone como público |
| B2 | 1 | 0 | C | `CliCrudActivity.kt:275-310,337,357` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** `CliRepository.kt:18,94-97`: la lista se sirve desde Room, no directamente del API. *Corrección:* exponer la respuesta del API en un `StateFlow`.
- **F3 (−1):** `CliRepository.kt:20`: el registro por editar se carga con el DAO. *Corrección:* usar GET `/{recordId}`.
- **F6 (−1):** `CliRepository.kt:131`: conserva solo el código de error; los fallos de lista y catálogo son silenciosos. *Corrección:* conservar y mostrar el `message`.
- **B1 (−1):** `CliViewModel.kt:20`: crea el repositorio sin la factoría y lo expone como público. *Corrección:* usar `RepositoryFactory` y hacerlo privado.
- **B2 (−1):** `CliCrudActivity.kt:275-310,337,357`. *Corrección:* externalizar los textos.

**Confirmado:** 33 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- La sincronización `deleteAll + upsert` y `lastErrorCode` son correctos y consistentes; hay mezcla de estilos en los Toasts.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué el getById usa Room si la consigna exige REST?
2. ¿Qué ocurre con la caché si otro usuario borra un cliente?
3. *Práctica:* cambie la verificación de `corporateId` a un GET filtrado al API.

---

### 4.5 Módulo 5 – Vuelos (`fli_`) – BrandonConejo-Flights

**Entrega:** rama `BrandonConejo-Flights` (`982424e`), PR #7 "Added CRUD for flight module" (título fuera de formato). 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 2 | C | `FliCrudActivity.kt:191-192`: si no hay sesión envía `"USR-001"` como `createdBy` |
| F2 | 3 | 1 | C | `FliRepository.kt:22`: la lista se sirve desde Room, no directamente del API; `:56-61` nunca elimina de Room los registros borrados en el servidor |
| F3 | 3 | 1 | C | `FliEntity` no guarda aerolínea ni pasajeros y `toDomain` los rellena con `""` y `1`; como la carga usa el DAO (`FliRepository.kt:24`), al editar se sobrescriben con datos falsos |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `FliCrudActivity.kt:217`: solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `FliRepository.kt`: los fallos de lista y catálogo no se informan |
| F7 | 3 | 1 | C | `FliRepository.kt:44` devuelve los aeropuertos desde el API sin leerlos de Room; `FliCrudActivity.kt:42-58` tiene listas fijas de respaldo |
| F8 | 3 | 2 | C | `FliCrudActivity.kt:163`: solo exige cédula, nombre y vuelo; sin formatos |
| F9 | 2 | 0 | C | `FliEntity.kt`: faltan `airline` y `passengers`, que sí están en el contrato y en el layout |
| B1 | 2 | 0 | C | `FliViewModel.kt:16,19,28,34`: *casts* `as? FliRepository` y repositorio público mutable; `FliCrudActivity.kt:191` accede al DAO |
| B2 | 1 | 0 | C | `FliCrudActivity.kt:42-58,191`: listas, usuario y textos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados; los ids sin prefijo son los que nombra el README |

**Deducciones:**
- **F1 (−1):** `FliCrudActivity.kt:191-192`: si no hay sesión envía `"USR-001"` como `createdBy`. *Corrección:* cancelar el guardado si no hay sesión.
- **F2 (−2):** `FliRepository.kt:22`: la lista se sirve desde Room, no directamente del API; `:56-61` nunca elimina de Room los registros borrados en el servidor. *Corrección:* mostrar la respuesta del API.
- **F3 (−2):** `FliEntity` no guarda aerolínea ni pasajeros y `toDomain` los rellena con `""` y `1`; como la carga usa el DAO (`FliRepository.kt:24`), al editar se sobrescriben con datos falsos. *Corrección:* cargar con GET `/{recordId}` y mapear todos los campos.
- **F5 (−1):** `FliCrudActivity.kt:217`: solo muestra el mensaje del servidor. *Corrección:* comprobar la regla 409 del módulo o mapear su código.
- **F6 (−1):** `FliRepository.kt`: los fallos de lista y catálogo no se informan. *Corrección:* avisar al usuario.
- **F7 (−2):** `FliRepository.kt:44` devuelve los aeropuertos desde el API sin leerlos de Room; `FliCrudActivity.kt:42-58` tiene listas fijas de respaldo. *Corrección:* leer siempre de Room y quitar las listas.
- **F8 (−1):** `FliCrudActivity.kt:163`: solo exige cédula, nombre y vuelo; sin formatos. *Corrección:* validar todos los campos obligatorios y sus formatos.
- **F9 (−2):** `FliEntity.kt`: faltan `airline` y `passengers`, que sí están en el contrato y en el layout. *Corrección:* completar la entidad.
- **B1 (−2):** `FliViewModel.kt:16,19,28,34`: *casts* `as? FliRepository` y repositorio público mutable; `FliCrudActivity.kt:191` accede al DAO. *Corrección:* factoría tipada y sesión en el repositorio.
- **B2 (−1):** `FliCrudActivity.kt:42-58,191`: listas, usuario y textos incrustados. *Corrección:* quitar los valores fijos.

**Confirmado:** 23 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Un único commit con todo el módulo: no hay trazabilidad incremental.
- Los respaldos hardcodeados sugieren código "para que funcione" sin integrar los catálogos.
- *Rango orientativo:* no determinable (30–60 %). *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué existe `"USR-001"`? ¿Qué responde el API si no coincide con el token?
2. ¿Cuándo se usan las listas de las líneas 42–58?
3. *Práctica:* elimine el *cast* y cree una factoría de ViewModel.

---

### 4.6 Módulo 6 – Alquileres (`rent_`) – yordi

**Entrega:** rama `yordi` (`4b9b2a0`), PR #13 "YordiContreras-Rent" (descripción de 21 caracteres). 2 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 2 | C | `RentRepository.kt:137`: `"USR-001"` como `createdBy` de respaldo |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 2 | C | `RentCrudActivity.kt:312` y `RentRepository.kt:136`: el PUT envía el creador original; el API responde `CREATED_BY_MISMATCH` si edita otro usuario |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 0 | C | `RentRepository.kt:188-195` y `RentCrudActivity.kt:286`: bloquea la cédula repetida, que el Swagger permite; no comprueba el choque real de fechas |
| F6 | 3 | 2 | C | `RentCrudActivity.kt:324-328`: error de guardado genérico; lista silenciosa |
| F7 | 3 | 2 | C | `RentRepository.kt:87,98,208`: las propiedades salen de `cachedProperties` en memoria |
| F8 | 3 | 1 | C | `RentCrudActivity.kt:275`: sin formatos, sin fin > inicio y sin depósito ≥ 50 % |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `RentViewModel.kt:21`: crea el repositorio sin la factoría |
| B2 | 1 | 0 | C | `RentCrudActivity.kt` y `activity_rent_crud.xml`: textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `activity_rent_crud.xml`: `spnProperty` no lleva prefijo ni coincide con el nombre del README (`spnPropertyCode`) |

**Deducciones:**
- **F1 (−1):** `RentRepository.kt:137`: `"USR-001"` como `createdBy` de respaldo. *Corrección:* cancelar el guardado si no hay sesión.
- **F3 (−1):** `RentCrudActivity.kt:312` y `RentRepository.kt:136`: el PUT envía el creador original; el API responde `CREATED_BY_MISMATCH` si edita otro usuario. *Corrección:* enviar siempre el usuario de la sesión.
- **F5 (−2):** `RentRepository.kt:188-195` y `RentCrudActivity.kt:286`: bloquea la cédula repetida, que el Swagger permite; no comprueba el choque real de fechas. *Corrección:* comparar propiedad y rango de fechas.
- **F6 (−1):** `RentCrudActivity.kt:324-328`: error de guardado genérico; lista silenciosa. *Corrección:* mostrar el `message` del servidor.
- **F7 (−1):** `RentRepository.kt:87,98,208`: las propiedades salen de `cachedProperties` en memoria. *Corrección:* leerlas de Room.
- **F8 (−2):** `RentCrudActivity.kt:275`: sin formatos, sin fin > inicio y sin depósito ≥ 50 %. *Corrección:* agregar esas reglas.
- **B1 (−1):** `RentViewModel.kt:21`: crea el repositorio sin la factoría. *Corrección:* usar `RepositoryFactory`.
- **B2 (−1):** `RentCrudActivity.kt` y `activity_rent_crud.xml`: textos nuevos incrustados. *Corrección:* externalizarlos.
- **B4 (−1):** `activity_rent_crud.xml`: `spnProperty` no lleva prefijo ni coincide con el nombre del README (`spnPropertyCode`). *Corrección:* usar `rent_spnPropertyCode`.
- *Observación sin descuento:* cambió `RentEntity` sin subir la versión de `AppDatabase` (ver riesgos en §2).

**Confirmado:** 27 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- La regla de duplicado inventada y el fallback `USR-001` (que también aparece en Fli y Sin) indican una fuente común: plantilla compartida o asistente.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. Según el Swagger, ¿puede repetirse la cédula? Muestre la regla 409 real.
2. ¿De dónde salió `"USR-001"`?
3. *Práctica:* implemente la validación de solape de fechas para la misma propiedad.

---

### 4.7 Módulo 7 – Eventos (`eve_`) – isaac-events

**Entrega:** rama `isaac-events` (`748e348`), PR #4 "Isaac-events". 3 commits, uno de ellos "Primer commit" con 1437 inserciones; KDoc en casi todas las clases.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 2 | C | `EveRepository.kt:45,156`: la lista se sirve desde Room, no directamente del API |
| F3 | 3 | 2 | C | `EveRepository.kt:48`: carga el registro con el DAO aunque `getByRecordId` ya existe en el ApiService y no se usa |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 2 | C | `EveCrudActivity.kt:446-456`: comprueba asiento y persona por evento |
| F6 | 3 | 2 | C | `EveRepository.kt:159-163`: guarda el error en `lastErrorMessage`, pero `EveListActivity` no lo muestra |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room. Los tipos de evento vienen de un `string-array` porque el API no los expone (§2) |
| F8 | 3 | 3 | C | Campos obligatorios, formatos y reglas del escenario |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `EveViewModel.kt:26`: crea el repositorio sin la factoría |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** `EveRepository.kt:45,156`: la lista se sirve desde Room, no directamente del API. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `EveRepository.kt:48`: carga el registro con el DAO aunque `getByRecordId` ya existe en el ApiService y no se usa. *Corrección:* llamar a `getByRecordId`.
- **F6 (−1):** `EveRepository.kt:159-163`: guarda el error en `lastErrorMessage`, pero `EveListActivity` no lo muestra. *Corrección:* mostrarlo en la lista.
- **B1 (−1):** `EveViewModel.kt:26`: crea el repositorio sin la factoría. *Corrección:* usar `RepositoryFactory`.
- *Valor añadido:* incluye una prueba unitaria (`EveRegistrationTest`).

**Confirmado:** 34 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Commit inicial masivo (1437 líneas) con KDoc uniforme en todas las clases: indicio fuerte de generación asistida.
- *Rango orientativo:* 60–90 % (no verificable). *Declarado:* no disponible.

**Preguntas de verificación:**
1. Explique sin leer el KDoc cómo se detecta el conflicto de asiento.
2. ¿Por qué el getById consulta Room?
3. Ejecute la prueba unitaria y explique qué cubre.
4. *Práctica:* agregue un caso de prueba nuevo.

---

### 4.8 Módulo 8 – Farmacia (`pha_`) – Jeremy

**Entrega:** rama `Jeremy` (`af7c4de`), PR #23 "Jeremy-Pharmacy". Commits a las 20:55 y a las 23:54 (capturas).
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV. Hay capturas, pero sin trazabilidad de entorno o Logcat, por lo que no alcanzan para cambiar el NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 2 | C | `PhaRepository.kt:14,34-35`: la lista se sirve desde Room, no directamente del API |
| F3 | 3 | 2 | C | `PhaRepository.kt:15`: carga el registro con el DAO |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `PhaRepository.kt:79`: solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `PhaRepository.kt:26,37`: fallos de catálogo y lista silenciosos |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | Campos obligatorios, formatos y reglas del escenario |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `PhaViewModel.kt:28`: *cast* al repositorio concreto y DAOs en el ViewModel |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt`: archivo protegido modificado (versión 4) |

**Deducciones:**
- **F2 (−1):** `PhaRepository.kt:14,34-35`: la lista se sirve desde Room, no directamente del API. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `PhaRepository.kt:15`: carga el registro con el DAO. *Corrección:* usar GET `/{recordId}`.
- **F5 (−1):** `PhaRepository.kt:79`: solo muestra el mensaje del servidor. *Corrección:* comprobar la regla 409 del módulo o mapear su código.
- **F6 (−1):** `PhaRepository.kt:26,37`: fallos de catálogo y lista silenciosos. *Corrección:* avisar al usuario.
- **B1 (−1):** `PhaViewModel.kt:28`: *cast* al repositorio concreto y DAOs en el ViewModel. *Corrección:* factoría tipada.
- **B4 (−1):** `AppDatabase.kt`: archivo protegido modificado (versión 4). *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 32 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- `TypeConverters` y checkboxes dinámicos superan el nivel del base; trabajo extendido hasta las 23:54.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué pasa con los datos al subir la versión de `AppDatabase` a 4?
2. Explique `PhaConverters`.
3. *Práctica:* rehaga el catálogo usando `MasterCatalogEntity`.

---

### 4.9 Módulo 9 – Reclutamiento (`recru_`) – mario

**Entrega:** rama `mario` (`2820570`), PR #1 "MarioEspinoza-Recruitment". 1 commit (19:24).
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 2 | C | `RecruRepository.kt:72-77`: comprueba la postulación repetida |
| F6 | 3 | 3 | C | Rutas correctas; muestra el mensaje del servidor y avisa de los fallos de carga |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | Campos obligatorios, formatos y reglas del escenario |
| F9 | 2 | 1 | C | `RecruCrudActivity.kt:115-123,178`: provincia, cantón y distrito se unen con `", "` a la dirección y se separan al editar; una dirección creada fuera de la app se descompone mal |
| B1 | 2 | 2 | C | Responsabilidades separadas y repositorio obtenido por la factoría |
| B2 | 1 | 0 | C | `RecruRepository.kt:24,37,77,96`: mensajes incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F9 (−1):** `RecruCrudActivity.kt:115-123,178`: provincia, cantón y distrito se unen con `", "` a la dirección y se separan al editar; una dirección creada fuera de la app se descompone mal. *Corrección:* usar un solo campo de dirección, como pide el contrato.
- **B2 (−1):** `RecruRepository.kt:24,37,77,96`: mensajes incrustados. *Corrección:* externalizarlos.

**Confirmado:** 36 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Un solo commit con un diseño robusto (`getData(expectedCode)`).
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué `getData` recibe `expectedCode`?
2. ¿Cómo distingue `ALREADY_APPLIED` de otros 409?
3. *Práctica:* reemplace los EditText de territorio por spinners.

---

### 4.10 Módulo 10 – Subastas (`bid_`) – krystal

**Entrega:** rama `krystal` (`b2432ec`), PR #16 "KristalGarcia-Bidding". 1 commit ("Examen 2").
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 0 | C | `BidRepository.kt:95-100`: compara cédula + artículo + monto, regla que no está en el Swagger; `BidCrudActivity.kt:239` muestra los 409 como error genérico |
| F6 | 3 | 2 | C | `BidCrudActivity.kt:239`: se pierde el `message` del servidor |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `BidRepository.kt:105-108`: no comprueba el precio base en la primera puja; `BidCrudActivity.kt:154-161`: sin formato de cédula y con teléfono y correo opcionales |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `BidViewModel.kt:18-21`: crea el repositorio sin la factoría |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `values-en/strings.xml` y `values-en-rUS/strings.xml`: recursos protegidos modificados; id `lblMinIncrement` sin prefijo |

**Deducciones:**
- **F5 (−2):** `BidRepository.kt:95-100`: compara cédula + artículo + monto, regla que no está en el Swagger; `BidCrudActivity.kt:239` muestra los 409 como error genérico. *Corrección:* aplicar la regla 409 del módulo y mostrar el `message`.
- **F6 (−1):** `BidCrudActivity.kt:239`: se pierde el `message` del servidor. *Corrección:* propagarlo.
- **F8 (−2):** `BidRepository.kt:105-108`: no comprueba el precio base en la primera puja; `BidCrudActivity.kt:154-161`: sin formato de cédula y con teléfono y correo opcionales. *Corrección:* agregar esas validaciones.
- **B1 (−1):** `BidViewModel.kt:18-21`: crea el repositorio sin la factoría. *Corrección:* usar `RepositoryFactory`.
- **B4 (−1):** `values-en/strings.xml` y `values-en-rUS/strings.xml`: recursos protegidos modificados; id `lblMinIncrement` sin prefijo. *Corrección:* usar un archivo `bid_strings.xml` propio.

**Confirmado:** 31 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Una `sealed class` de resultado en un único commit; mensaje de commit genérico.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué ventaja da `BidAmountResult` frente a un `Boolean`?
2. ¿De dónde sale la regla id + artículo + monto?
3. *Práctica:* valide que la primera puja alcance el precio base.

---

### 4.11 Módulo 11 – SINPE (`sin_`) – esmeralda

**Entrega:** rama `esmeralda` (`543b20e`), PR #9 "Esmeralda-Sinpe". 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 0 | C | `SinCrudActivity.kt:88-97,130-143`: nunca lee correo ni dirección, obligatorios en el API, así que el POST se rechaza; `SinRepository.kt:42-48` informa éxito de todos modos; `SinCrudActivity.kt:128` usa `"USR-001"` |
| F2 | 3 | 1 | C | `SinRepository.kt`: la lista se sirve desde Room, no directamente del API, con registros locales que el servidor rechazó y que no se eliminan |
| F3 | 3 | 0 | C | `SinRepository.kt:44`: el PUT usa la cédula porque el modelo se arma sin `recordId` |
| F4 | 3 | 0 | C | `SinCrudActivity.kt:156` y `SinRepository.kt:50-53`: borra por cédula y siempre devuelve `true` |
| F5 | 2 | 0 | C | `SinRepository.kt:42-48`: el 409 se presenta como éxito |
| F6 | 3 | 1 | C | `SinRepository.kt:42-53`: no revisa el código de respuesta ni lee el `message` |
| F7 | 3 | 1 | C | `SinRepository.kt:22-23`: guarda bancos y límites, pero ninguna pantalla los usa |
| F8 | 3 | 1 | C | `SinCrudActivity.kt:88-97`: sin teléfono de origen, límite diario ni formatos |
| F9 | 2 | 0 | C | `SinCrudActivity.kt:130-143`: el formulario no completa el modelo que exige el contrato |
| B1 | 2 | 0 | C | `SinRepository.kt:42-53`: conserva sin corregir el guardado y borrado defectuosos del base; catálogos sin uso |
| B2 | 1 | 0 | C | `SinCrudActivity.kt:128` y layout: valores y textos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3); `BankEntity` y `SinpeLimitEntity` sin prefijo |

**Deducciones:**
- **F1 (−3):** `SinCrudActivity.kt:88-97,130-143`: nunca lee correo ni dirección, obligatorios en el API, así que el POST se rechaza; `SinRepository.kt:42-48` informa éxito de todos modos; `SinCrudActivity.kt:128` usa `"USR-001"`. *Corrección:* leer los campos, usar la sesión y devolver `response.isSuccessful`.
- **F2 (−2):** `SinRepository.kt`: la lista se sirve desde Room, no directamente del API, con registros locales que el servidor rechazó y que no se eliminan. *Corrección:* exponer la respuesta del API.
- **F3 (−3):** `SinRepository.kt:44`: el PUT usa la cédula porque el modelo se arma sin `recordId`. *Corrección:* enviar y conservar `recordId`.
- **F4 (−3):** `SinCrudActivity.kt:156` y `SinRepository.kt:50-53`: borra por cédula y siempre devuelve `true`. *Corrección:* borrar por `recordId` y comprobar la respuesta.
- **F5 (−2):** `SinRepository.kt:42-48`: el 409 se presenta como éxito. *Corrección:* comprobar la regla y mostrar el error.
- **F6 (−2):** `SinRepository.kt:42-53`: no revisa el código de respuesta ni lee el `message`. *Corrección:* procesar el sobre de respuesta.
- **F7 (−2):** `SinRepository.kt:22-23`: guarda bancos y límites, pero ninguna pantalla los usa. *Corrección:* leerlos de Room en el CRUD.
- **F8 (−2):** `SinCrudActivity.kt:88-97`: sin teléfono de origen, límite diario ni formatos. *Corrección:* agregar esas reglas.
- **F9 (−2):** `SinCrudActivity.kt:130-143`: el formulario no completa el modelo que exige el contrato. *Corrección:* alinear formulario, modelo y contrato.
- **B1 (−2):** `SinRepository.kt:42-53`: conserva sin corregir el guardado y borrado defectuosos del base; catálogos sin uso. *Corrección:* rehacer el repositorio.
- **B2 (−1):** `SinCrudActivity.kt:128` y layout: valores y textos incrustados. *Corrección:* externalizarlos.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3); `BankEntity` y `SinpeLimitEntity` sin prefijo. *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 13 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Implementación incompleta; se repite el fallback `USR-001`.
- *Rango orientativo:* no determinable. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué identificador usa el PUT y por qué falla?
2. ¿Dónde se usa `BankEntity`?
3. *Práctica:* agregue `recordId` al modelo y corrija el DELETE.

---

### 4.12 Módulo 12 – Planillas (`pay_`) – sharon

**Entrega:** rama `sharon` (`4223778`), PR #11 "SharonJacamo-Payroll". 2 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `PayRepository.kt`: sin regla de duplicado; solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `PayRepository.kt:86-91`: los fallos de lista y catálogo quedan en `lastMessage` y la lista no los muestra |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | Campos obligatorios, formatos y reglas del escenario |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `PayViewModel.kt:13`: *cast* al repositorio concreto; DAO sin uso y tipos de cambio que el escenario no pide |
| B2 | 1 | 0 | C | `PayCrudActivity.kt:94,114,135,149-156`, `PayViewModel.kt:27`, `PayRepository.kt:35` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3 y migración); `CurrencyRateEntity` sin prefijo |

**Deducciones:**
- **F5 (−1):** `PayRepository.kt`: sin regla de duplicado; solo muestra el mensaje del servidor. *Corrección:* comprobar la regla 409 del módulo o mapear su código.
- **F6 (−1):** `PayRepository.kt:86-91`: los fallos de lista y catálogo quedan en `lastMessage` y la lista no los muestra. *Corrección:* mostrarlos.
- **B1 (−1):** `PayViewModel.kt:13`: *cast* al repositorio concreto; DAO sin uso y tipos de cambio que el escenario no pide. *Corrección:* factoría tipada y quitar lo sobrante.
- **B2 (−1):** `PayCrudActivity.kt:94,114,135,149-156`, `PayViewModel.kt:27`, `PayRepository.kt:35`. *Corrección:* externalizar los textos.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3 y migración); `CurrencyRateEntity` sin prefijo. *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 33 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Escribir una migración formal de Room es poco habitual en el curso: indicio de asistencia o de conocimiento previo.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. Explique la `Migration(2,3)`: ¿qué SQL ejecuta?
2. ¿Cómo se calcula el neto?
3. *Práctica:* muestre un mensaje propio para `EMPLOYEE_ALREADY_IN_PAYROLL`.

---

### 4.13 Módulo 13 – Inventario (`inv_`) – bryan

**Entrega:** rama `bryan` (`d3f31dc`), PR #17 "BryanMatamoros-Inventory". 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 2 | C | `InvRepository.kt:20,53-54`: la lista se sirve desde Room, no directamente del API |
| F3 | 3 | 2 | C | `InvRepository.kt:22`: carga el registro con el DAO |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 0 | C | `InvRepository.kt:92-103` e `InvCrudActivity.kt:187`: impide una segunda entrada válida del mismo producto, que el Swagger permite |
| F6 | 3 | 2 | C | `InvRepository.kt:65`: el error de guardado solo va al log; lista silenciosa |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 2 | C | `InvCrudActivity.kt:121,131-133`: no valida teléfono, apellidos ni dirección |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `InvViewModel.kt:15-16`: *cast* `as InvRepository` |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `PhoneAsStringAdapter`: clase nueva sin el prefijo `Inv` |

**Deducciones:**
- **F2 (−1):** `InvRepository.kt:20,53-54`: la lista se sirve desde Room, no directamente del API. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `InvRepository.kt:22`: carga el registro con el DAO. *Corrección:* usar GET `/{recordId}`.
- **F5 (−2):** `InvRepository.kt:92-103` e `InvCrudActivity.kt:187`: impide una segunda entrada válida del mismo producto, que el Swagger permite. *Corrección:* aplicar `PRODUCT_CODE_CONFLICT` tal como está definida.
- **F6 (−1):** `InvRepository.kt:65`: el error de guardado solo va al log; lista silenciosa. *Corrección:* mostrar el `message` del servidor.
- **F8 (−1):** `InvCrudActivity.kt:121,131-133`: no valida teléfono, apellidos ni dirección. *Corrección:* exigirlos con su formato.
- **B1 (−1):** `InvViewModel.kt:15-16`: *cast* `as InvRepository`. *Corrección:* factoría tipada.
- **B4 (−1):** `PhoneAsStringAdapter`: clase nueva sin el prefijo `Inv`. *Corrección:* renombrarla a `InvPhoneAsStringAdapter`.

**Confirmado:** 30 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- `deleteNotIn` es una sincronización relativamente sofisticada, entregada en un único commit.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué hace `deleteNotIn` y por qué?
2. ¿Cuál es la regla exacta de `PRODUCT_CODE_CONFLICT`?
3. *Práctica:* muestre el mensaje del servidor en un Toast.

---

### 4.14 Módulo 14 – Envíos (`ship_`) – maria

**Entrega:** rama `maria` (`9a4101f`), PR #20 "MariaMurillo-Shipping" → **main**. 2 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 2 | C | `ShipRepository.kt:101-117`: comprueba el contenedor contra el API, excluyendo el registro actual |
| F6 | 3 | 2 | C | `ShipRepository.kt:137` y `ShipCrudActivity.kt:285-289`: se pierde el `message`; `ShipRepository.kt:58-59,78-79`: fallos de catálogo y lista silenciosos |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `ShipCrudActivity.kt:187-190`: teléfono solo > 0 y correo sin formato; `:213-221`: no compara temperatura, peso ni refrigeración con el catálogo; `:208` exige 6 dígitos cuando el Swagger admite `CONT-` + 4 a 8 |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `ShipViewModel.kt:15-23`: crea el repositorio sin la factoría |
| B2 | 1 | 0 | C | `ShipCrudActivity.kt:196,204,209,214,219,226,231,258` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Prefijos correctos y sin archivos protegidos modificados |

**Deducciones:**
- **F6 (−1):** `ShipRepository.kt:137` y `ShipCrudActivity.kt:285-289`: se pierde el `message`; `ShipRepository.kt:58-59,78-79`: fallos de catálogo y lista silenciosos. *Corrección:* propagar el `message` y avisar de los fallos.
- **F8 (−2):** `ShipCrudActivity.kt:187-190`: teléfono solo > 0 y correo sin formato; `:213-221`: no compara temperatura, peso ni refrigeración con el catálogo; `:208` exige 6 dígitos cuando el Swagger admite `CONT-` + 4 a 8. *Corrección:* aplicar los límites del contenedor y los formatos del Swagger.
- **B1 (−1):** `ShipViewModel.kt:15-23`: crea el repositorio sin la factoría. *Corrección:* usar `RepositoryFactory`.
- **B2 (−1):** `ShipCrudActivity.kt:196,204,209,214,219,226,231,258`. *Corrección:* externalizar los textos.
- *Observación sin descuento:* `getById` descarga toda la lista (`ShipRepository.kt:85`) en lugar de usar GET `/{recordId}`.

**Confirmado:** 33 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Validación de formato propia y repositorio bien separado, en solo 2 commits.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. El Swagger admite `CONT-` con 4 a 8 dígitos: ¿por qué la app exige 6?
2. *Práctica:* exija temperatura cuando el envío es refrigerado.

---

### 4.15 Módulo 15 – Biblioteca (`lib_`) – f-quiros

**Entrega:** rama `f-quiros` (`cbae564`), PR #21 "Francisco-Biblioteca" → **main**. 4 commits (hasta las 22:47).
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 1 | C | `LibRepository.kt:16`: la lista se sirve desde Room, no directamente del API; `:41` solo agrega o actualiza, nunca quita los registros borrados en el servidor |
| F3 | 3 | 1 | C | `LibRepository.kt:18`: carga con el DAO aunque `getById` ya existe en `LibApiService`; `LibViewModel.kt:39-41` y `LibCrudActivity.kt:120,224`: el PUT envía el creador original → `CREATED_BY_MISMATCH` si edita otro usuario |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 0 | C | `LibCrudActivity.kt:202-205`: compara lector + sede + fecha, que no es `BOOK_ALREADY_RESERVED` (mismo libro y sede con fechas solapadas); `:231` oculta el 409 real |
| F6 | 3 | 2 | C | `LibRepository.kt:59` y `LibCrudActivity.kt:231`: el `message` solo va al log; lista silenciosa (`:43-46`) |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room. Los libros vienen de un `string-array` porque el API no los expone (§2) |
| F8 | 3 | 1 | C | `LibCrudActivity.kt:157-160`: teléfono sin exigir 8 dígitos; `:188`: no comprueba `maxLoanDays`, aunque está guardado en `LibBranchEntity` |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `LibViewModel.kt:19,50-52`: el ViewModel usa `UserSessionDao` y restaura el token |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3) |

**Deducciones:**
- **F2 (−2):** `LibRepository.kt:16`: la lista se sirve desde Room, no directamente del API; `:41` solo agrega o actualiza, nunca quita los registros borrados en el servidor. *Corrección:* exponer la respuesta del API.
- **F3 (−2):** `LibRepository.kt:18`: carga con el DAO aunque `getById` ya existe en `LibApiService`; `LibViewModel.kt:39-41` y `LibCrudActivity.kt:120,224`: el PUT envía el creador original → `CREATED_BY_MISMATCH` si edita otro usuario. *Corrección:* usar GET `/{recordId}` y el usuario de la sesión.
- **F5 (−2):** `LibCrudActivity.kt:202-205`: compara lector + sede + fecha, que no es `BOOK_ALREADY_RESERVED` (mismo libro y sede con fechas solapadas); `:231` oculta el 409 real. *Corrección:* comparar libro, sede y rango de fechas.
- **F6 (−1):** `LibRepository.kt:59` y `LibCrudActivity.kt:231`: el `message` solo va al log; lista silenciosa (`:43-46`). *Corrección:* mostrar el `message` del servidor.
- **F8 (−2):** `LibCrudActivity.kt:157-160`: teléfono sin exigir 8 dígitos; `:188`: no comprueba `maxLoanDays`, aunque está guardado en `LibBranchEntity`. *Corrección:* agregar ambas reglas.
- **B1 (−1):** `LibViewModel.kt:19,50-52`: el ViewModel usa `UserSessionDao` y restaura el token. *Corrección:* moverlo al repositorio.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3). *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 27 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Desarrollo incremental en 4 commits: trazabilidad razonable.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué responde el API si edita un préstamo creado por otro usuario?
2. *Práctica:* valide que los días de préstamo no superen `maxLoanDays`.

---

### 4.16 Módulo 16 – Divisas (`exch_`) – yul-reyes

**Entrega:** rama `yul-reyes` (`5e9ba66`), PR #15 "YulReyes-Exchange". 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 1 | C | `ExchEntity.kt` (`@SerializedName("exchangeDateTime", alternate = ["dateTime"])`): `alternate` solo sirve para leer; el POST envía `exchangeDateTime` y el Swagger exige `dateTime`, por lo que responde 400 |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 1 | C | `ExchViewModel.kt:32`: la pantalla de edición crea otro ViewModel con `_remoteItems` vacío y recurre a un DAO que nadie llena; `ExchCrudActivity.kt:138` sale sin avisar y el formulario queda en blanco |
| F4 | 3 | 1 | C | `ExchListActivity.kt` (`onItemClick`) pasa la cédula y `ExchCrudActivity.kt:235-239` no llega a tener el `recordId`: muestra "No hay registro seleccionado" o borra por cédula |
| F5 | 2 | 1 | C | `ExchRepository.kt:89-90`: solo muestra la respuesta del servidor |
| F6 | 3 | 2 | C | `ExchRepository.kt:90`: enseña `HTTP 409: {json}` sin extraer el `message`; lista silenciosa (`:67-70`) |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `ExchCrudActivity.kt:183`: solo exige cédula y nombre, sin formatos; `:193-194` acepta fechas inválidas y no comprueba el límite diario ni la moneda CRC; la tasa es editable (`:66,175`) |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 0 | C | `ExchRepository.kt:82-124`: `save`/`saveWithDetails` y `delete`/`deleteWithDetails` duplicados; `:16-20`: el constructor que usa la factoría deja el DAO de catálogos en `null`; `ExchViewModel.kt:20-21`: dos repositorios públicos |
| B2 | 1 | 0 | C | `ExchCrudActivity.kt:184,189,195,202,229,238,248` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3) y `gradle/libs.versions.toml` (AGP 9.4.1 → 9.3.0) |

**Deducciones:**
- **F1 (−2):** `ExchEntity.kt` (`@SerializedName("exchangeDateTime", alternate = ["dateTime"])`): `alternate` solo sirve para leer; el POST envía `exchangeDateTime` y el Swagger exige `dateTime`, por lo que responde 400. *Corrección:* usar `dateTime` como nombre principal.
- **F3 (−2):** `ExchViewModel.kt:32`: la pantalla de edición crea otro ViewModel con `_remoteItems` vacío y recurre a un DAO que nadie llena; `ExchCrudActivity.kt:138` sale sin avisar y el formulario queda en blanco. *Corrección:* cargar con GET `/{recordId}`.
- **F4 (−2):** `ExchListActivity.kt` (`onItemClick`) pasa la cédula y `ExchCrudActivity.kt:235-239` no llega a tener el `recordId`: muestra "No hay registro seleccionado" o borra por cédula. *Corrección:* pasar `recordId` desde la lista.
- **F5 (−1):** `ExchRepository.kt:89-90`: solo muestra la respuesta del servidor. *Corrección:* mapear `EXCHANGE_ALREADY_REGISTERED`.
- **F6 (−1):** `ExchRepository.kt:90`: enseña `HTTP 409: {json}` sin extraer el `message`; lista silenciosa (`:67-70`). *Corrección:* leer el sobre de respuesta.
- **F8 (−2):** `ExchCrudActivity.kt:183`: solo exige cédula y nombre, sin formatos; `:193-194` acepta fechas inválidas y no comprueba el límite diario ni la moneda CRC; la tasa es editable (`:66,175`). *Corrección:* validar formatos, fecha, límite y moneda; tasa de solo lectura.
- **B1 (−2):** `ExchRepository.kt:82-124`: `save`/`saveWithDetails` y `delete`/`deleteWithDetails` duplicados; `:16-20`: el constructor que usa la factoría deja el DAO de catálogos en `null`; `ExchViewModel.kt:20-21`: dos repositorios públicos. *Corrección:* un solo método por operación y un solo constructor.
- **B2 (−1):** `ExchCrudActivity.kt:184,189,195,202,229,238,248`. *Corrección:* externalizar los textos.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3) y `gradle/libs.versions.toml` (AGP 9.4.1 → 9.3.0). *Corrección:* revertir ambos.
- *Sin doble descuento:* F1, F3 y F4 fallan por causas distintas (nombre de campo, carga del registro e identificador). Conservan 1 punto porque las rutas, el `createdBy` y el tratamiento del resultado son correctos.

**Confirmado:** 24 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Funciones duplicadas con sufijo `WithDetails` y un constructor alternativo sin uso: patrón típico de iteraciones con un asistente sin limpieza posterior.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué existen `save` y `saveWithDetails`?
2. ¿Por qué se bajó la versión de AGP?
3. ¿Qué nombre de campo de fecha envía el POST y cuál pide el Swagger?
4. *Práctica:* abra un registro desde la lista y corrija la carga del formulario.

---

### 4.17 Módulo 17 – Capacitaciones (`train_`) – jp-rios

**Entrega:** rama `jp-rios` (`9d975b1`), PR #22 "JoseRios-Training" (descripción de 73 caracteres). 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `TrainCrudActivity.kt:202`: solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `TrainRepository.kt:49-50,62-64`: los fallos de catálogo y lista no llegan al usuario |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | `TrainCrudActivity.kt:147-173,189`: campos, formatos, nota 0–100 y aprobado según la nota mínima |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 2 | C | Dependencias por constructor y `ViewModelProvider.Factory` |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 4); `CourseEntity` y `MinimumGradeEntity` sin prefijo |

**Deducciones:**
- **F5 (−1):** `TrainCrudActivity.kt:202`: solo muestra el mensaje del servidor. *Corrección:* mapear `COURSE_ALREADY_APPROVED`.
- **F6 (−1):** `TrainRepository.kt:49-50,62-64`: los fallos de catálogo y lista no llegan al usuario. *Corrección:* avisar al usuario.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 4); `CourseEntity` y `MinimumGradeEntity` sin prefijo. *Corrección:* usar `MasterCatalogDao` y el prefijo `Train`.

**Confirmado:** 35 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Inyección por constructor y factoría de ViewModel en un único commit: arquitectura superior a la del base.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué usar `ViewModelProvider.Factory`?
2. *Práctica:* muestre un mensaje propio para `COURSE_ALREADY_APPROVED`.

---

### 4.18 Módulo 18 – Notificaciones (`notif_`) – nailea

**Entrega:** rama `nailea` (`f21aa59`), PR #12 "Nailea" (título fuera de formato). 2 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV. **Riesgo:** `PriorityEntity` se agregó a `AppDatabase` sin subir la versión.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 0 | C | `NotifCrudActivity.kt:135-149`: no envía `createdBy`, obligatorio, así que el API rechaza el POST; `NotifRepository.kt:39-43` no revisa la respuesta, guarda en Room e informa éxito |
| F2 | 3 | 1 | C | `NotifRepository.kt:14,34`: la lista se sirve desde Room, no directamente del API; nunca quita registros borrados ni los que el servidor rechazó |
| F3 | 3 | 0 | C | `NotifCrudActivity.kt:135` arma el modelo sin `recordId`; `NotifListActivity.kt:87` pasa la cédula; el PUT va a una ruta sin registro válido |
| F4 | 3 | 0 | C | `NotifCrudActivity.kt:163,167` borra por cédula; `NotifRepository.kt:46-48` siempre devuelve `true` |
| F5 | 2 | 0 | C | `NotifRepository.kt:39-43`: el 409 se presenta como éxito |
| F6 | 3 | 1 | C | `NotifRepository.kt:35,39-46`: rutas anotadas, pero no revisa códigos ni lee el `message` |
| F7 | 3 | 1 | C | `NotifRepository.kt:24` devuelve las prioridades desde el API sin leerlas de Room; `NotifCrudActivity.kt:44` tiene la lista fija "Baja, Media, Alta" |
| F8 | 3 | 1 | C | `NotifCrudActivity.kt:130`: solo exige cédula, título y mensaje; sin formatos ni longitud de 10 a 500 caracteres |
| F9 | 2 | 0 | C | `activity_notif_crud.xml`: conserva CC, CCO, destinatarios y fecha de envío, que no existen en el contrato; `NotifCrudActivity.kt:145` fija `channel = "EMAIL"` |
| B1 | 2 | 0 | C | `NotifRepository.kt:12,22-29`: guarda las prioridades en dos tablas, con un DAO opcional y tres fuentes de respaldo; mantiene el guardado defectuoso del base |
| B2 | 1 | 0 | C | `NotifCrudActivity.kt:44,127,131,145` y "Prioridad:" en el layout |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado sin subir la versión; `PriorityEntity` y `PriorityDao` sin prefijo |

**Deducciones:**
- **F1 (−3):** `NotifCrudActivity.kt:135-149`: no envía `createdBy`, obligatorio, así que el API rechaza el POST; `NotifRepository.kt:39-43` no revisa la respuesta, guarda en Room e informa éxito. *Corrección:* tomar el usuario de `UserSessionDao` y comprobar `isSuccessful`.
- **F2 (−2):** `NotifRepository.kt:14,34`: la lista se sirve desde Room, no directamente del API; nunca quita registros borrados ni los que el servidor rechazó. *Corrección:* exponer la respuesta del API.
- **F3 (−3):** `NotifCrudActivity.kt:135` arma el modelo sin `recordId`; `NotifListActivity.kt:87` pasa la cédula; el PUT va a una ruta sin registro válido. *Corrección:* pasar y conservar `recordId`.
- **F4 (−3):** `NotifCrudActivity.kt:163,167` borra por cédula; `NotifRepository.kt:46-48` siempre devuelve `true`. *Corrección:* borrar por `recordId` y comprobar la respuesta.
- **F5 (−2):** `NotifRepository.kt:39-43`: el 409 se presenta como éxito. *Corrección:* mapear `NOTIFICATION_ALREADY_PENDING`.
- **F6 (−2):** `NotifRepository.kt:35,39-46`: rutas anotadas, pero no revisa códigos ni lee el `message`. *Corrección:* procesar el sobre de respuesta.
- **F7 (−2):** `NotifRepository.kt:24` devuelve las prioridades desde el API sin leerlas de Room; `NotifCrudActivity.kt:44` tiene la lista fija "Baja, Media, Alta". *Corrección:* leer siempre de Room y quitar la lista.
- **F8 (−2):** `NotifCrudActivity.kt:130`: solo exige cédula, título y mensaje; sin formatos ni longitud de 10 a 500 caracteres. *Corrección:* agregar esas reglas.
- **F9 (−2):** `activity_notif_crud.xml`: conserva CC, CCO, destinatarios y fecha de envío, que no existen en el contrato; `NotifCrudActivity.kt:145` fija `channel = "EMAIL"`. *Corrección:* ajustar layout y modelo al contrato.
- **B1 (−2):** `NotifRepository.kt:12,22-29`: guarda las prioridades en dos tablas, con un DAO opcional y tres fuentes de respaldo; mantiene el guardado defectuoso del base. *Corrección:* una sola tabla y dependencias obligatorias.
- **B2 (−1):** `NotifCrudActivity.kt:44,127,131,145` y "Prioridad:" en el layout. *Corrección:* externalizarlos.
- **B4 (−1):** `AppDatabase.kt` modificado sin subir la versión; `PriorityEntity` y `PriorityDao` sin prefijo. *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 13 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Cambios mínimos; no hay patrones de generación masiva.
- *Rango orientativo:* bajo (0–30 %). *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué pasa en Room si se agrega una entidad sin subir la versión?
2. *Práctica:* agregue `recordId` y `createdBy` al modelo.

---

### 4.19 Módulo 19 – Dashboard de aportes (`dash_`) – kristel

**Entrega:** rama `kristel` (`12e40ab`), PR #19 "kristel- Contribution dashboard". 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 2 | C | `DashRepository.kt:52-59`: si el API rechaza el registro, lo guarda en Room e informa éxito |
| F2 | 3 | 1 | C | `DashRepository.kt:9`: la lista se sirve desde Room, no directamente del API; `:42-45` solo inserta registros nuevos, así que no refleja cambios ni borrados |
| F3 | 3 | 2 | C | `DashRepository.kt:10`: carga con el DAO, posiblemente desactualizado |
| F4 | 3 | 2 | C | `DashRepository.kt:63-65`: borra en Room e informa éxito aunque el servidor falle |
| F5 | 2 | 2 | C | `DashCrudActivity.kt:150-153`: comprueba cédula + mes + año, excluyendo el registro actual |
| F6 | 3 | 2 | C | `DashRepository.kt:34,48,53`: nunca lee el `message`; lista y catálogo silenciosos |
| F7 | 3 | 2 | C | `DashRepository.kt:32`: el spinner recibe los tipos desde el API, no desde Room |
| F8 | 3 | 1 | C | `DashCrudActivity.kt:129-140`: solo exige cédula y nombre, sin formatos; `:121-124`: monto vacío pasa como 0 y mes vacío como 1 |
| F9 | 2 | 1 | C | `DashCrudActivity.kt:66-71,161-173`: el tipo de aporte elegido no se usa ni se guarda, y el usuario no lo sabe |
| B1 | 2 | 1 | C | `DashCrudActivity.kt:98-100,159`: la Activity accede a la base de datos |
| B2 | 1 | 0 | C | `DashCrudActivity.kt:127,130,132,136,138,142` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3) |

**Deducciones:**
- **F1 (−1):** `DashRepository.kt:52-59`: si el API rechaza el registro, lo guarda en Room e informa éxito. *Corrección:* devolver `response.isSuccessful`.
- **F2 (−2):** `DashRepository.kt:9`: la lista se sirve desde Room, no directamente del API; `:42-45` solo inserta registros nuevos, así que no refleja cambios ni borrados. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `DashRepository.kt:10`: carga con el DAO, posiblemente desactualizado. *Corrección:* usar GET `/{recordId}`.
- **F4 (−1):** `DashRepository.kt:63-65`: borra en Room e informa éxito aunque el servidor falle. *Corrección:* comprobar la respuesta.
- **F6 (−1):** `DashRepository.kt:34,48,53`: nunca lee el `message`; lista y catálogo silenciosos. *Corrección:* procesar el sobre de respuesta.
- **F7 (−1):** `DashRepository.kt:32`: el spinner recibe los tipos desde el API, no desde Room. *Corrección:* leer de Room siempre.
- **F8 (−2):** `DashCrudActivity.kt:129-140`: solo exige cédula y nombre, sin formatos; `:121-124`: monto vacío pasa como 0 y mes vacío como 1. *Corrección:* exigir monto > 0, mes y formatos.
- **F9 (−1):** `DashCrudActivity.kt:66-71,161-173`: el tipo de aporte elegido no se usa ni se guarda, y el usuario no lo sabe. *Corrección:* quitar el control o indicar que es informativo.
- **B1 (−1):** `DashCrudActivity.kt:98-100,159`: la Activity accede a la base de datos. *Corrección:* pasar por el ViewModel y el repositorio.
- **B2 (−1):** `DashCrudActivity.kt:127,130,132,136,138,142`. *Corrección:* externalizar los textos.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3). *Corrección:* revertirlo.

**Confirmado:** 25 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- La regla de duplicado es correcta, pero la integración es incompleta: perfil mixto.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué `save()` devuelve `true` si el API falla?
2. ¿Qué hace la app con el tipo de aporte seleccionado? ¿Existe ese campo en el contrato?
3. *Práctica:* haga que un rechazo del servidor se muestre como error.

---

### 4.20 Módulo 20 – Pólizas de seguro (`payen_`) – allen

**Entrega:** rama `allen` (`acc7247`), PR #3 "AllenVargas-Insurance". 4 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 1 | C | `PayenRepository.kt:16`: la lista se sirve desde Room, no directamente del API; `:42` nunca quita los registros borrados en el servidor |
| F3 | 3 | 2 | C | `PayenRepository.kt:17`: carga el registro con el DAO |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 2 | C | `PayenCrudActivity.kt:147-152,199-200`: comprueba la póliza y trata `POLICY_NUMBER_DUPLICATE` |
| F6 | 3 | 2 | C | `PayenRepository.kt:35,43`: fallos de catálogo y lista silenciosos |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 2 | C | `PayenCrudActivity.kt:109,117`: sin formato de cédula y teléfono sin exigir 8 dígitos |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `PayenCrudActivity.kt:78-83,142`: la Activity usa DAOs directamente |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados; los ids sin prefijo son los que nombra el README |

**Deducciones:**
- **F2 (−2):** `PayenRepository.kt:16`: la lista se sirve desde Room, no directamente del API; `:42` nunca quita los registros borrados en el servidor. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `PayenRepository.kt:17`: carga el registro con el DAO. *Corrección:* usar GET `/{recordId}`.
- **F6 (−1):** `PayenRepository.kt:35,43`: fallos de catálogo y lista silenciosos. *Corrección:* avisar al usuario.
- **F8 (−1):** `PayenCrudActivity.kt:109,117`: sin formato de cédula y teléfono sin exigir 8 dígitos. *Corrección:* validar ambos formatos.
- **B1 (−1):** `PayenCrudActivity.kt:78-83,142`: la Activity usa DAOs directamente. *Corrección:* pasar por el ViewModel y el repositorio.

**Confirmado:** 32 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- 4 commits graduales: trazabilidad razonable.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué pasa en la lista cuando se elimina una póliza desde otro dispositivo?
2. *Práctica:* use un `replaceAll` transaccional.

---

### 4.21 Módulo 21 – Marketing (`mark_`) – diana

**Entrega:** rama `diana` (`cbc444f`), PR #10 "DianaGomez-Marketing". 1 commit. Contiene comentarios como "Error 8 fix".
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 1 | C | `MarkCrudActivity.kt:119-120,149-151`: al editar, el código llega vacío porque el API no lo tiene, el campo queda bloqueado y la validación lo exige; ninguna campaña cargada del API se puede actualizar |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 0 | C | `MarkCrudActivity.kt:204-207`: bloquea por código **o** nombre; el Swagger exige mismo nombre, mismo canal y fechas solapadas; `:219` oculta el 409 real |
| F6 | 3 | 2 | C | `MarkRepository.kt:50` y `MarkCrudActivity.kt:219`: se pierde el `message`; lista y catálogo silenciosos (`:36,44`) |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `MarkCrudActivity.kt:149-155,182-187`: no valida nombre, apellidos, teléfono, correo ni dirección; `:175` acepta fecha final igual a la inicial |
| F9 | 2 | 1 | C | `activity_mark_crud.xml` no se modificó: faltan `txtActualExpense` y `chkActive` |
| B1 | 2 | 1 | C | `MarkCrudActivity.kt:90,95,99,213`: la Activity usa DAOs directamente |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `MedCrudActivity.kt` (módulo de otro estudiante) y `AppDatabase.kt` modificados |

**Deducciones:**
- **F3 (−2):** `MarkCrudActivity.kt:119-120,149-151`: al editar, el código llega vacío porque el API no lo tiene, el campo queda bloqueado y la validación lo exige; ninguna campaña cargada del API se puede actualizar. *Corrección:* quitar código, líder y provincia, que no están en el README ni en el Swagger.
- **F5 (−2):** `MarkCrudActivity.kt:204-207`: bloquea por código **o** nombre; el Swagger exige mismo nombre, mismo canal y fechas solapadas; `:219` oculta el 409 real. *Corrección:* aplicar `CAMPAIGN_ALREADY_EXISTS`.
- **F6 (−1):** `MarkRepository.kt:50` y `MarkCrudActivity.kt:219`: se pierde el `message`; lista y catálogo silenciosos (`:36,44`). *Corrección:* propagar el `message`.
- **F8 (−2):** `MarkCrudActivity.kt:149-155,182-187`: no valida nombre, apellidos, teléfono, correo ni dirección; `:175` acepta fecha final igual a la inicial. *Corrección:* exigirlos y pedir fin > inicio.
- **F9 (−1):** `activity_mark_crud.xml` no se modificó: faltan `txtActualExpense` y `chkActive`. *Corrección:* agregar ambos controles.
- **B1 (−1):** `MarkCrudActivity.kt:90,95,99,213`: la Activity usa DAOs directamente. *Corrección:* pasar por el ViewModel y el repositorio.
- **B4 (−1):** `MedCrudActivity.kt` (módulo de otro estudiante) y `AppDatabase.kt` modificados. *Corrección:* revertir ambos.
- *Sin doble descuento:* los campos ajenos al contrato se descuentan en F3 porque bloquean la edición; en F9 solo se descuentan los dos controles ausentes.

**Confirmado:** 28 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Comentarios numerados del tipo "Error 8 fix" reflejan una corrección iterativa guiada por una lista de errores (posible sesión con un asistente).
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué era el "Error 8"?
2. ¿Por qué cambió `MedCrudActivity`?
3. Edite una campaña existente: ¿por qué no se puede guardar?
4. *Práctica:* agregue `chkActive` y `txtActualExpense` al layout.

---

### 4.22 Módulo 22 – Seguros (`ens_`) – jimena

**Entrega:** rama `jimena` (`dfade6c`), PR #8 "JimenaAcosta-Insurance" (sin descripción). 3 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 1 | C | `EnsRepository.kt:17-18`: la lista se sirve desde Room, no directamente del API; `:73` nunca quita los registros borrados en el servidor |
| F3 | 3 | 2 | C | `EnsRepository.kt:20-21`: carga el registro con el DAO |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `EnsRepository.kt:128-135`: la rama `POLICY_NUMBER_DUPLICATE` muestra lo mismo que la general (`message`); no hay comprobación previa ni de `POLICY_ALREADY_ACTIVE` |
| F6 | 3 | 2 | C | `EnsRepository.kt:76-77,162`: fallos de lista silenciosos y borrado sin el `message` |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 1 | C | `EnsCrudActivity.kt:163`: solo exige cédula y póliza, sin formatos; `:152` no compara con `minPremium`; `:171` acepta fechas inválidas |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 0 | C | `EnsViewModel.kt:16-23`: crea el repositorio aunque la factoría también se modificó para ello; `EnsCrudActivity.kt:198-202`: DAO en la Activity; `EnsRepository.kt:90-105`: cuerpo `Map` sin tipo |
| B2 | 1 | 0 | C | `EnsCrudActivity.kt:155,164,174,207`; `EnsRepository.kt:131-146` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3 y migración) |

**Deducciones:**
- **F2 (−2):** `EnsRepository.kt:17-18`: la lista se sirve desde Room, no directamente del API; `:73` nunca quita los registros borrados en el servidor. *Corrección:* exponer la respuesta del API.
- **F3 (−1):** `EnsRepository.kt:20-21`: carga el registro con el DAO. *Corrección:* usar GET `/{recordId}`.
- **F5 (−1):** `EnsRepository.kt:128-135`: la rama `POLICY_NUMBER_DUPLICATE` muestra lo mismo que la general (`message`); no hay comprobación previa ni de `POLICY_ALREADY_ACTIVE`. *Corrección:* comprobar número de póliza y tipo con fechas solapadas.
- **F6 (−1):** `EnsRepository.kt:76-77,162`: fallos de lista silenciosos y borrado sin el `message`. *Corrección:* propagar el `message`.
- **F8 (−2):** `EnsCrudActivity.kt:163`: solo exige cédula y póliza, sin formatos; `:152` no compara con `minPremium`; `:171` acepta fechas inválidas. *Corrección:* agregar esas reglas.
- **B1 (−2):** `EnsViewModel.kt:16-23`: crea el repositorio aunque la factoría también se modificó para ello; `EnsCrudActivity.kt:198-202`: DAO en la Activity; `EnsRepository.kt:90-105`: cuerpo `Map` sin tipo. *Corrección:* factoría, sesión en el repositorio y DTO tipado.
- **B2 (−1):** `EnsCrudActivity.kt:155,164,174,207`; `EnsRepository.kt:131-146`. *Corrección:* externalizar los textos.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3 y migración). *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 27 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Patrones mixtos.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué riesgo tiene `Map<String, Any>` frente a un DTO?
2. *Práctica:* valide la prima mínima del catálogo.

---

### 4.23 Módulo 23 – Vehículos (`veh_`) – saray

**Entrega:** rama `saray` (`59d7a52`), PR #5 "SarayCastillo-Vehicles". 3 commits.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con validación previa y `createdBy` de la sesión; informa el resultado real |
| F2 | 3 | 3 | C | La lista se obtiene del API y se conserva en memoria, sin pasar por Room |
| F3 | 3 | 3 | C | Carga el registro desde el API por `recordId` y envía PUT `/{recordId}` con el usuario de la sesión |
| F4 | 3 | 3 | C | DELETE `/{recordId}` con confirmación y resultado real |
| F5 | 2 | 1 | C | `VehCrudActivity.kt:208-210`: solo muestra el mensaje del servidor |
| F6 | 3 | 2 | C | `VehRepository.kt:43-44,56-60`: los fallos de catálogo y lista no llegan al usuario |
| F7 | 3 | 3 | C | API → Room → spinner del CRUD leído desde Room |
| F8 | 3 | 3 | C | `VehCrudActivity.kt:145-180`: campos, formatos, baterías y fecha no futura |
| F9 | 2 | 2 | C | Modelo y layout coherentes con el contrato |
| B1 | 2 | 1 | C | `VehViewModel.kt:15-16`: crea el repositorio aunque la factoría también se modificó para ello; accede a `UserSessionDao` (`:56`) |
| B2 | 1 | 1 | C | Sin textos nuevos incrustados |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `AppDatabase.kt` modificado (versión 3) |

**Deducciones:**
- **F5 (−1):** `VehCrudActivity.kt:208-210`: solo muestra el mensaje del servidor. *Corrección:* mapear `CHARGE_ALREADY_REGISTERED` y `VEHICLE_OWNER_MISMATCH`.
- **F6 (−1):** `VehRepository.kt:43-44,56-60`: los fallos de catálogo y lista no llegan al usuario. *Corrección:* avisar al usuario.
- **B1 (−1):** `VehViewModel.kt:15-16`: crea el repositorio aunque la factoría también se modificó para ello; accede a `UserSessionDao` (`:56`). *Corrección:* usar `RepositoryFactory`.
- **B4 (−1):** `AppDatabase.kt` modificado (versión 3). *Corrección:* usar `MasterCatalogDao`.

**Confirmado:** 34 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- El uso de `Result` es consistente en todo el módulo.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Cómo se propaga el `Result` hasta la interfaz?
2. *Práctica:* muestre un mensaje propio para `CHARGE_ALREADY_REGISTERED`.

---

### 4.24 Módulo 24 – Productos (`prod_`) – Jordan

**Entrega:** rama `Jordan` (`6f000ca`), PR #24 "Jordan" → **main** (título y destino incorrectos). 1 commit.
**Ejecución:** E1 5 (A; compilación sin comprobar) · E2 3 (A) · E3 NV · E4 NV. **Riesgo transversal:** modificó `ApiClient.kt`.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 0 | C | `ProdApiService.kt`: sin anotaciones Retrofit; el registro solo se guarda en Room |
| F2 | 3 | 0 | C | `ProdApiService.kt`: sin GET anotado; la lista solo muestra datos locales |
| F3 | 3 | 0 | C | `ProdApiService.kt`: sin PUT; `ProdCrudActivity.kt:155` arma el modelo sin `recordId` |
| F4 | 3 | 0 | C | `ProdApiService.kt`: sin DELETE; `ProdCrudActivity.kt:176,180` borra por cédula en Room |
| F5 | 2 | 1 | C | `ProdCrudActivity.kt:143-144`: compara el número de orden solo contra Room y permite repetirlo dentro de la misma cédula |
| F6 | 3 | 0 | C | `ProdApiService.kt`: no hay integración REST |
| F7 | 3 | 0 | C | `ProdCrudActivity.kt:43`: empresas fijas; el catálogo nunca se descarga |
| F8 | 3 | 1 | C | `ProdCrudActivity.kt:121-139`: no valida datos personales ni formatos; `:158` guarda "Producto General" si no se elige ninguno |
| F9 | 2 | 0 | C | `ProdEntity.kt` y `ProdModel.kt`: se eliminaron nombre, apellidos, teléfono, correo, dirección y `createdBy`, obligatorios en el contrato |
| B1 | 2 | 0 | C | `ProdModel.kt`: deja de heredar de `Person`; `ProdViewModel.kt:14-19`: repositorio público mutable creado sin la factoría |
| B2 | 1 | 0 | C | `ProdCrudActivity.kt:43,122,127,132,137,146,151-158` |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 0 | C | `ApiClient.kt` y `AppDatabase.kt` (versión 3): archivos protegidos modificados |

**Deducciones:**
- **F1 (−3):** `ProdApiService.kt`: sin anotaciones Retrofit; el registro solo se guarda en Room. *Corrección:* anotar el servicio y restaurar los campos obligatorios.
- **F2 (−3):** `ProdApiService.kt`: sin GET anotado; la lista solo muestra datos locales. *Corrección:* anotar el GET y mostrar su respuesta.
- **F3 (−3):** `ProdApiService.kt`: sin PUT; `ProdCrudActivity.kt:155` arma el modelo sin `recordId`. *Corrección:* integrar PUT `/{recordId}`.
- **F4 (−3):** `ProdApiService.kt`: sin DELETE; `ProdCrudActivity.kt:176,180` borra por cédula en Room. *Corrección:* integrar DELETE `/{recordId}`.
- **F5 (−1):** `ProdCrudActivity.kt:143-144`: compara el número de orden solo contra Room y permite repetirlo dentro de la misma cédula. *Corrección:* comparar por `recordId` con datos del API.
- **F6 (−3):** `ProdApiService.kt`: no hay integración REST. *Corrección:* implementarla.
- **F7 (−3):** `ProdCrudActivity.kt:43`: empresas fijas; el catálogo nunca se descarga. *Corrección:* API → Room → spinner.
- **F8 (−2):** `ProdCrudActivity.kt:121-139`: no valida datos personales ni formatos; `:158` guarda "Producto General" si no se elige ninguno. *Corrección:* exigir al menos un producto y los datos personales.
- **F9 (−2):** `ProdEntity.kt` y `ProdModel.kt`: se eliminaron nombre, apellidos, teléfono, correo, dirección y `createdBy`, obligatorios en el contrato. *Corrección:* restaurarlos.
- **B1 (−2):** `ProdModel.kt`: deja de heredar de `Person`; `ProdViewModel.kt:14-19`: repositorio público mutable creado sin la factoría. *Corrección:* restaurar la jerarquía y usar `RepositoryFactory`.
- **B2 (−1):** `ProdCrudActivity.kt:43,122,127,132,137,146,151-158`. *Corrección:* externalizar los textos.
- **B4 (−1):** `ApiClient.kt` y `AppDatabase.kt` (versión 3): archivos protegidos modificados. *Corrección:* revertir ambos.

**Confirmado:** 11 / 40 · **Pendiente:** 10 (E3, E4).

**Análisis de uso de IA:**
- Cambios incoherentes con la consigna; no hay patrones de generación sistemática.
- *Rango orientativo:* no determinable. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué se modificó `ApiClient`?
2. ¿Cómo llega un producto al servidor?
3. *Práctica:* anote `ProdApiService` y haga el GET de la lista.

---

### 4.25 Módulo 25 – Licencias (`lic_`) – jose-andres

**Entrega:** **sin rama ni PR.** El código es el del base (S1, S2 y S3 sin corregir).
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV. Riesgo: cierre determinista en `LicViewModel.kt:15`.

- **F1–F9:** 0 / 25 (C, sin entrega).
- **B1–B4:** 0 / 5 (C). B3 es 0 porque no hay código propio que evaluar; los identificadores del base no son aporte del estudiante.

**Confirmado:** 8 / 40 · **Pendiente:** 10.
**IA:** no aplica (sin entrega).
**Acción:** verificar con el estudiante si entregó por otro medio.

---

### 4.26 Módulo 26 – Agua (`wat_`) – sin estudiante asignado

**Entrega:** el módulo no tiene rama asignada. El código es el del base, con cierre determinista en `WatViewModel.kt:15`.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

- **F1–F9:** 0 (C).
- **B1–B4:** 0 (C).

**Confirmado:** 8 / 40 · **Pendiente:** 10.

> **Nota:** las puntuaciones de E1 y E2 se asignan por instrucción del docente aunque no haya entrega. Se recomienda que el docente decida si mantenerlas.

---

## 5. Matriz consolidada (26 estudiantes)

**Leyenda:**
- **E1** = 5 y **E2** = 3, asignados por instrucción del docente.
- **E3/E4** = NV (pendientes, 10 pts).
- **Conf./40** = puntos confirmados (E1 + E2 + F + B).
- **Nota /50:** no calculable mientras E3 y E4 estén en NV.
- **Rango posible /50** = confirmado + 0 … confirmado + 10.

| # | Pref. | Estudiante | Rama / PR | E1 | E2 | E3 | E4 | F1 | F2 | F3 | F4 | F5 | F6 | F7 | F8 | F9 | F /25 | B1 | B2 | B3 | B4 | B /5 | Conf./40 | Rango /50 | Estado |
|---|---|---|---|---:|---:|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|---|
| 1 | app_ | pablo-aguero | #6 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 2 | 2 | 23 | 2 | 1 | 1 | 1 | 5 | **36** | 36–46 | Pendiente E3/E4 |
| 2 | vac_ | carlos | #2 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 2 | 1 | 21 | 1 | 0 | 1 | 1 | 3 | **32** | 32–42 | Pendiente E3/E4 |
| 3 | med_ | luism | #18 (→main) | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 1 | 2 | 21 | 0 | 0 | 1 | 1 | 2 | **31** | 31–41 | Pendiente E3/E4 |
| 4 | cli_ | c-bonilla | #14 | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 2 | 2 | 3 | 3 | 2 | 22 | 1 | 0 | 1 | 1 | 3 | **33** | 33–43 | Pendiente E3/E4 |
| 5 | fli_ | BrandonConejo | #7 | 5 | 3 | NV | NV | 2 | 1 | 1 | 3 | 1 | 2 | 1 | 2 | 0 | 13 | 0 | 0 | 1 | 1 | 2 | **23** | 23–33 | Pendiente E3/E4 |
| 6 | rent_ | yordi | #13 | 5 | 3 | NV | NV | 2 | 3 | 2 | 3 | 0 | 2 | 2 | 1 | 2 | 17 | 1 | 0 | 1 | 0 | 2 | **27** | 27–37 | Pendiente E3/E4 |
| 7 | eve_ | isaac | #4 | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 2 | 2 | 3 | 3 | 2 | 22 | 1 | 1 | 1 | 1 | 4 | **34** | 34–44 | Pendiente E3/E4 |
| 8 | pha_ | Jeremy | #23 | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 1 | 2 | 3 | 3 | 2 | 21 | 1 | 1 | 1 | 0 | 3 | **32** | 32–42 | Pendiente E3/E4 |
| 9 | recru_ | mario | #1 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 3 | 3 | 3 | 1 | 24 | 2 | 0 | 1 | 1 | 4 | **36** | 36–46 | Pendiente E3/E4 |
| 10 | bid_ | krystal | #16 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 0 | 2 | 3 | 1 | 2 | 20 | 1 | 1 | 1 | 0 | 3 | **31** | 31–41 | Pendiente E3/E4 |
| 11 | sin_ | esmeralda | #9 | 5 | 3 | NV | NV | 0 | 1 | 0 | 0 | 0 | 1 | 1 | 1 | 0 | 4 | 0 | 0 | 1 | 0 | 1 | **13** | 13–23 | Pendiente E3/E4 |
| 12 | pay_ | sharon | #11 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 23 | 1 | 0 | 1 | 0 | 2 | **33** | 33–43 | Pendiente E3/E4 |
| 13 | inv_ | bryan | #17 | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 0 | 2 | 3 | 2 | 2 | 19 | 1 | 1 | 1 | 0 | 3 | **30** | 30–40 | Pendiente E3/E4 |
| 14 | ship_ | maria | #20 (→main) | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 2 | 3 | 1 | 2 | 22 | 1 | 0 | 1 | 1 | 3 | **33** | 33–43 | Pendiente E3/E4 |
| 15 | lib_ | f-quiros | #21 (→main) | 5 | 3 | NV | NV | 3 | 1 | 1 | 3 | 0 | 2 | 3 | 1 | 2 | 16 | 1 | 1 | 1 | 0 | 3 | **27** | 27–37 | Pendiente E3/E4 |
| 16 | exch_ | yul-reyes | #15 | 5 | 3 | NV | NV | 1 | 3 | 1 | 1 | 1 | 2 | 3 | 1 | 2 | 15 | 0 | 0 | 1 | 0 | 1 | **24** | 24–34 | Pendiente E3/E4 |
| 17 | train_ | jp-rios | #22 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 23 | 2 | 1 | 1 | 0 | 4 | **35** | 35–45 | Pendiente E3/E4 |
| 18 | notif_ | nailea | #12 | 5 | 3 | NV | NV | 0 | 1 | 0 | 0 | 0 | 1 | 1 | 1 | 0 | 4 | 0 | 0 | 1 | 0 | 1 | **13** | 13–23 | Pendiente E3/E4 (riesgo de BD) |
| 19 | dash_ | kristel | #19 | 5 | 3 | NV | NV | 2 | 1 | 2 | 2 | 2 | 2 | 2 | 1 | 1 | 15 | 1 | 0 | 1 | 0 | 2 | **25** | 25–35 | Pendiente E3/E4 |
| 20 | payen_ | allen | #3 | 5 | 3 | NV | NV | 3 | 1 | 2 | 3 | 2 | 2 | 3 | 2 | 2 | 20 | 1 | 1 | 1 | 1 | 4 | **32** | 32–42 | Pendiente E3/E4 |
| 21 | mark_ | diana | #10 | 5 | 3 | NV | NV | 3 | 3 | 1 | 3 | 0 | 2 | 3 | 1 | 1 | 17 | 1 | 1 | 1 | 0 | 3 | **28** | 28–38 | Pendiente E3/E4 |
| 22 | ens_ | jimena | #8 | 5 | 3 | NV | NV | 3 | 1 | 2 | 3 | 1 | 2 | 3 | 1 | 2 | 18 | 0 | 0 | 1 | 0 | 1 | **27** | 27–37 | Pendiente E3/E4 |
| 23 | veh_ | saray | #5 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 23 | 1 | 1 | 1 | 0 | 3 | **34** | 34–44 | Pendiente E3/E4 |
| 24 | prod_ | Jordan | #24 (→main) | 5 | 3 | NV | NV | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 1 | 0 | 2 | 0 | 0 | 1 | 0 | 1 | **11** | 11–21 | Pendiente E3/E4 (riesgo en `ApiClient`) |
| 25 | lic_ | jose-andres | — | 5 | 3 | NV | NV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **8** | 8–18 | Sin entrega |
| 26 | wat_ | (sin asignar) | — | 5 | 3 | NV | NV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **8** | 8–18 | Sin entrega |

\* En la práctica, E3 y E4 serían 0 para Lic y Wat, porque el código del base falla de forma determinista (S2). Aun así se mantienen en NV hasta que se ejecuten.

### 5.1 Resumen estadístico (puntos confirmados /40, módulos con entrega, n = 24)

Con E2 = 3, el máximo alcanzable es 38.

- **Máximo:** 36 (pablo-aguero, mario).
- **Mínimo:** 11 (Jordan).
- **Promedio:** 28.3. **Mediana:** 31.
- **Módulos con descuento por indicador:** F6 22, B1 21, F5 18, F8 17, F3 15, B4 15, B2 14, F2 12, F9 8, F1 7, F7 6, F4 5.

### 5.2 Para cerrar la nota sobre 50

1. Comprobar la instalación para respaldar E2, que hoy está asignado por instrucción. El avance de la compilación está en §5.5.
2. Verificar **E3/E4** módulo por módulo: abrir la lista y el CRUD, crear, editar y eliminar, y revisar Logcat.
   - Saray (`evidencias/`), Diana (`entrega/evidencias/`), Jimena (`app/Modulo_polizas_con_imagenes/evidencias/`) y Jeremy aportaron capturas, que sirven de apoyo pero no reemplazan la ejecución controlada.
   - Atender especialmente a Exch (crear y editar), Mark (editar), Sin, Notif y Prod, donde el código indica que hay operaciones que no pueden completarse, y a los riesgos de Room de §2.
3. Sumar E3 + E4 a los puntos confirmados.

### 5.3 Uso de IA – consolidado (informativo, sin efecto en la nota)

Ningún estudiante declaró uso de IA en su documentación (búsqueda en los `.md` entregados sin coincidencias). El **porcentaje declarado no está disponible** en ningún caso. Los rangos de la tabla son estimaciones orientativas basadas en indicadores de trazabilidad, **no en evidencia concluyente**, y solo deben usarse para orientar la defensa oral.

| Indicio alto (60–90 %) | Indicio medio (30–70 %) | Indicio bajo o no determinable |
|---|---|---|
| eve (commit de 1437 líneas + KDoc uniforme) | app, med, recru, pay, exch, train, mark, fli, rent, pha, bid, inv, ship, veh | vac, cli, lib, payen, ens, dash, notif, sin, prod, lic, wat |

### 5.4 Cambios respecto a la versión anterior

| N.º | Módulo | Estudiante | Antes (/40) | Ahora (/40) | Cambio | Motivo principal |
|---:|---|---|---:|---:|---:|---|
| 1 | `app_` | pablo-aguero | 37 | 36 | −1 | Faltan formatos de cédula, teléfono y correo |
| 2 | `vac_` | carlos | 34 | 32 | −2 | Teléfono sin formato; fallos de carga silenciosos |
| 3 | `med_` | luism | 32 | 31 | −1 | Faltan formatos y sistólica > diastólica |
| 4 | `cli_` | c-bonilla | 34 | 33 | −1 | Registro por editar cargado con el DAO |
| 5 | `fli_` | BrandonConejo | 27 | 23 | −4 | Al editar se pierden aerolínea y pasajeros; B4 sube porque los ids son los del README |
| 6 | `rent_` | yordi | 27 | 27 | 0 | Sin cambio en el total |
| 7 | `eve_` | isaac | 36 | 34 | −2 | Registro cargado con el DAO; fallo de lista no mostrado |
| 8 | `pha_` | Jeremy | 33 | 32 | −1 | Registro cargado con el DAO |
| 9 | `recru_` | mario | 37 | 36 | −1 | Dirección combinada y separada de forma frágil |
| 10 | `bid_` | krystal | 33 | 31 | −2 | Regla de duplicado ajena al Swagger; faltan formatos |
| 11 | `sin_` | esmeralda | 16 | 13 | −3 | El POST no incluye correo ni dirección |
| 12 | `pay_` | sharon | 34 | 33 | −1 | Fallos de carga no mostrados |
| 13 | `inv_` | bryan | 34 | 30 | −4 | Bloquea entradas válidas; carga con el DAO; clase sin prefijo |
| 14 | `ship_` | maria | 34 | 33 | −1 | Faltan tres reglas del contenedor y formatos |
| 15 | `lib_` | f-quiros | 32 | 27 | −5 | Regla de duplicado ajena al Swagger, caché sin borrar, formato de teléfono |
| 16 | `exch_` | yul-reyes | 30 | 24 | −6 | El POST envía un nombre de fecha incorrecto; la edición no carga el registro |
| 17 | `train_` | jp-rios | 36 | 35 | −1 | Fallos de carga silenciosos |
| 18 | `notif_` | nailea | 16 | 13 | −3 | El POST no envía `createdBy`; prioridades sin leer de Room |
| 19 | `dash_` | kristel | 21 | 25 | +4 | La versión anterior descontaba dos veces el guardado con éxito falso |
| 20 | `payen_` | allen | 34 | 32 | −2 | Registro cargado con el DAO; faltan formatos |
| 21 | `mark_` | diana | 32 | 28 | −4 | No se puede editar ninguna campaña; regla de duplicado ajena al Swagger |
| 22 | `ens_` | jimena | 31 | 27 | −4 | Carga con el DAO; 409 sin tratamiento propio; más defectos de diseño |
| 23 | `veh_` | saray | 35 | 34 | −1 | Fallos de carga silenciosos |
| 24 | `prod_` | Jordan | 13 | 11 | −2 | La lista nunca consulta el API; más validaciones ausentes |

Lic y Wat no cambian (8).

### 5.5 Compilación comprobada

Se ejecutó `assembleDebug testDebugUnitTest` sobre copias temporales de las ramas, sin modificar el repositorio. El resultado no cambia E1, que está asignado por instrucción.

- **Correcta (2):** `app_`, `vac_`.
- **Con fallo (0):** ninguna.
- **Sin comprobar (22):** `med_`, `cli_`, `fli_`, `rent_`, `eve_`, `pha_`, `recru_`, `bid_`, `sin_`, `pay_`, `inv_`, `ship_`, `lib_`, `exch_`, `train_`, `notif_`, `dash_`, `payen_`, `mark_`, `ens_`, `veh_`, `prod_`.
- La rama base `development` también compila.

---

## 6. Tabla de calificaciones y uso de IA por estudiante

| N.º | Módulo | Estudiante | Ejecución E1+E2 (/10) | Funcional F (/25) | Buenas prácticas B (/5) | Puntos confirmados (/40) | Pendiente E3+E4 (/10) | Nota mínima posible (/50) | Nota máxima posible (/50) | ¿Se demuestra uso de IA? | % de uso de IA demostrado | % de uso de IA estimado (orientativo, no verificado) | Estado |
|---:|---|---|---:|---:|---:|---:|---|---:|---:|---|---|---|---|
| 1 | `app_` | pablo-aguero | 8 | 23 | 5 | **36** | NV | 36 | 46 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 2 | `vac_` | carlos | 8 | 21 | 3 | **32** | NV | 32 | 42 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 3 | `med_` | luism | 8 | 21 | 2 | **31** | NV | 31 | 41 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 4 | `cli_` | c-bonilla | 8 | 22 | 3 | **33** | NV | 33 | 43 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 5 | `fli_` | BrandonConejo | 8 | 13 | 2 | **23** | NV | 23 | 33 | No | No determinable | No determinable (30–60 %) | Pendiente E3/E4 |
| 6 | `rent_` | yordi | 8 | 17 | 2 | **27** | NV | 27 | 37 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 7 | `eve_` | isaac | 8 | 22 | 4 | **34** | NV | 34 | 44 | No | No determinable | 60–90 % | Pendiente E3/E4 |
| 8 | `pha_` | Jeremy | 8 | 21 | 3 | **32** | NV | 32 | 42 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 9 | `recru_` | mario | 8 | 24 | 4 | **36** | NV | 36 | 46 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 10 | `bid_` | krystal | 8 | 20 | 3 | **31** | NV | 31 | 41 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 11 | `sin_` | esmeralda | 8 | 4 | 1 | **13** | NV | 13 | 23 | No | No determinable | No determinable | Pendiente E3/E4 |
| 12 | `pay_` | sharon | 8 | 23 | 2 | **33** | NV | 33 | 43 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 13 | `inv_` | bryan | 8 | 19 | 3 | **30** | NV | 30 | 40 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 14 | `ship_` | maria | 8 | 22 | 3 | **33** | NV | 33 | 43 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 15 | `lib_` | f-quiros | 8 | 16 | 3 | **27** | NV | 27 | 37 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 16 | `exch_` | yul-reyes | 8 | 15 | 1 | **24** | NV | 24 | 34 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 17 | `train_` | jp-rios | 8 | 23 | 4 | **35** | NV | 35 | 45 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 18 | `notif_` | nailea | 8 | 4 | 1 | **13** | NV | 13 | 23 | No | No determinable | Bajo (0–30 %) | Pendiente E3/E4 |
| 19 | `dash_` | kristel | 8 | 15 | 2 | **25** | NV | 25 | 35 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 20 | `payen_` | allen | 8 | 20 | 4 | **32** | NV | 32 | 42 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 21 | `mark_` | diana | 8 | 17 | 3 | **28** | NV | 28 | 38 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 22 | `ens_` | jimena | 8 | 18 | 1 | **27** | NV | 27 | 37 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 23 | `veh_` | saray | 8 | 23 | 3 | **34** | NV | 34 | 44 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 24 | `prod_` | Jordan | 8 | 2 | 1 | **11** | NV | 11 | 21 | No | No determinable | No determinable | Pendiente E3/E4 |
| 25 | `lic_` | jose-andres | 8 | 0 | 0 | **8** | NV | 8 | 18 | No aplica | No aplica | No aplica | Sin entrega |
| 26 | `wat_` | (sin asignar) | 8 | 0 | 0 | **8** | NV | 8 | 18 | No aplica | No aplica | No aplica | Sin entrega |

**Notas:**
- **Nota sobre 50:** sigue pendiente. La mínima supone 0 puntos en E3 + E4 y la máxima, 10. NV significa "no verificado".
- **¿Se demuestra uso de IA?:** "No" significa que no hay prueba; no significa que el estudiante no la haya usado. No se encontraron declaraciones ni rastros explícitos de IA en commits, descripciones de PR, código ni documentos de texto entregados. No se revisó el texto contenido en las imágenes.
- **% estimado:** es una apreciación cualitativa basada en commits y estilo de código, no una medición. No debe usarse como prueba ni para descontar puntos; sirve para orientar la defensa oral.
- **No aplica:** módulos sin entrega. Sus 8 puntos provienen solo de E1 y E2, asignados por instrucción del docente.
