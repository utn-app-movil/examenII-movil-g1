# Evaluación exhaustiva – Examen II Desarrollo Móvil (26 módulos)

**Revisión:** análisis estático del código de cada rama (Kotlin, XML, Gradle) contra `README.md`, `swagger.yaml`, `Examen_2_Desarrollo_Movil.md`, `Rubrica_Evaluacion_IA_Android_Examen_II.md` y `analisis_uso_ia_proyecto_android.md`.
**Fecha de corte:** ramas remotas obtenidas con `git fetch --all`; base comparada: `origin/development` (`d395bf3`).
**Alcance:** Activities, ViewModels, repositorios, ApiServices, entidades/DAO, layouts, recursos, dependencias, archivos protegidos, Pull Requests y commits.

---

## 1. Metodología

### 1.1 Estructura de la rúbrica aplicada

La solicitud menciona "E1–E3, F1–F8 y B1–B5", pero la rúbrica oficial (`Rubrica_Evaluacion_IA_Android_Examen_II.md`, líneas 24–67) define **E1–E4 (20 pts), F1–F9 (25 pts) y B1–B4 (5 pts)**. Se usa la estructura oficial, porque es la que suma 50. Los aspectos de reutilización, duplicación de clases o funciones y SOLID se evalúan dentro de **B1 (Orientación a objetos y diseño)**.

| Bloque | Indicadores | Máx. | Política aplicada |
|---|---|---:|---|
| Ejecución | E1 Compilación | 5 | **5 a todos, por instrucción del docente** (no se ejecutó `assembleDebug`) |
| | E2 Instalación | 5 | **3 a todos ("problemas menores"), por instrucción del docente** |
| | E3 Apertura de pantalla | 5 | **NV**: no hay evidencia de ejecución (capturas o Logcat verificables) |
| | E4 Estabilidad | 5 | **NV**: ídem. Se anotan riesgos estáticos de cierre, pero no se descuentan |
| Funcional | F1 Crear | 3 | POST vía API, validaciones, `createdBy` desde `UserSessionDao` |
| | F2 Consultar | 3 | GET al entrar a la lista; **se descuenta si la lista o el getById leen de Room** |
| | F3 Actualizar | 3 | Carga previa por `recordId` desde API y PUT `/{recordId}` |
| | F4 Eliminar | 3 | DELETE `/{recordId}` y refresco de la lista |
| | F5 Duplicados | 2 | 2 = regla del Swagger verificada explícitamente o manejo explícito del código 409 del módulo; 1 = solo se propaga el mensaje genérico del servidor o la regla es arbitraria; 0 = errores ocultados o regla contradictoria |
| | F6 API REST | 3 | Anotaciones Retrofit, rutas, sobre `{data, responseCode, message}`, propagación del mensaje del servidor |
| | F7 BD local y catálogos | 3 | Catálogos desde REST al abrir la lista, guardado en Room, spinners del CRUD leídos de Room |
| | F8 Validaciones | 3 | Reglas del README/Swagger del escenario |
| | F9 Consistencia | 2 | Coherencia API ↔ modelo ↔ layout (layout ajustado a los campos del escenario) |
| Buenas prácticas | B1 POO y diseño | 2 | Responsabilidades, factoría, duplicación de lógica, SOLID |
| | B2 Hardcoding | 1 | Solo hardcoding **nuevo** (no se penalizan textos heredados del proyecto base) |
| | B3 Inglés | 1 | Identificadores en inglés |
| | B4 Prefijos y restricciones | 1 | Prefijo asignado y no modificar archivos protegidos (`AppDatabase`, `ApiClient`, `strings.xml` base, Gradle, código de otro estudiante) |

### 1.2 Reglas de calificación

1. **NV ≠ 0.** NV significa "no verificado" y queda **pendiente**; no resta puntos.
2. **Nota sobre 50:** solo se calcula si todos los indicadores están verificados. Como E3 y E4 están en NV para los 26 módulos, **no se publica nota final sobre 50**. Se reportan **puntos confirmados (máx. 40)** y **puntos pendientes (10)**.
3. **Sin doble penalización:** cada defecto se descuenta en un solo indicador:
   - Leer de Room en la lista o el getById → solo F2.
   - Perder el mensaje de error del servidor → solo F6.
   - Layout no ajustado al escenario → solo F9.
   - Defectos de `createdBy` → F1 (creación) o F3 (actualización), según dónde ocurran.
   - Modificaciones a archivos protegidos o prefijos faltantes → solo B4.
4. **Fallos compartidos:** los defectos del proyecto base (ver §2) se atribuyen al base. Solo se descuentan si el estudiante **debía corregirlos** según el enunciado y no lo hizo.
5. **IA:** el análisis de uso de IA (§ "Análisis de uso de IA" de cada módulo) es **informativo**. **No produce deducciones**.

### 1.3 Requisito técnico del escenario (recordatorio)

- **ListActivity:** al entrar, descarga los catálogos por REST, los guarda en Room (`MasterCatalogDao`/`MasterCatalogEntity` o tablas propias con prefijo) y obtiene la lista **desde la API**.
- **CrudActivity:** los spinners leen los catálogos **de Room**. Insertar, actualizar, consultar por id y eliminar se hacen **directamente por REST** (sin DAO para el CRUD).
- **`createdBy`** se toma del usuario autenticado mediante `UserSessionDao`.
- **Layout** ajustado a los campos del escenario.
- **Swagger:** `recordId` lo genera la API y es la clave de GET/PUT/DELETE `/{recordId}`. `id` es la cédula (9–12 dígitos) y **puede repetirse**. `createdBy` es obligatorio: 400 `VALIDATION_ERROR` / `CREATED_BY_MISMATCH` si no coincide con el usuario del token. Cada módulo tiene su regla 409 propia.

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
- **Notif (nailea):** agrega `PriorityEntity` a `AppDatabase` sin subir la versión → `IllegalStateException` (*identity hash*) en instalaciones existentes.
- **Prod (Jordan):** modifica `ApiClient.kt` (quita los adaptadores `LocalDate` de Gson). Es un riesgo transversal si se integra a `development`.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | `AppCrudActivity` valida y envía el POST por `AppRepository`. `createdBy` viene de `UserSessionDao` |
| F2 | 3 | 3 | C | `AppViewModel` expone un `StateFlow` alimentado por un GET al API; no lee de Room |
| F3 | 3 | 3 | C | getById y PUT `/{recordId}` desde el API |
| F4 | 3 | 3 | C | DELETE `/{recordId}` y recarga de la lista |
| F5 | 2 | 1 | C | No verifica la regla del Swagger del lado cliente; solo propaga el mensaje 409 del servidor |
| F6 | 3 | 3 | C | Extensión `appRequest` que desempaqueta el sobre y extrae `message` del error |
| F7 | 3 | 3 | C | Especialidades y médicos se guardan en `MasterCatalogEntity`; spinner de médicos en cascada desde Room |
| F8 | 3 | 3 | C | Campos obligatorios y relación especialidad → médico |
| F9 | 2 | 2 | C | Layout con ids `app_` coherente con el modelo |
| B1 | 2 | 2 | C | Repositorio solo-API y responsabilidades claras |
| B2 | 1 | 1 | C | Textos en `app_appointments.xml`; los *hints* del layout vienen del base |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados (`RepositoryFactory` no está restringido) |

**Deducciones:**
- **F5 (−1):** falta la verificación explícita de la regla de duplicado del escenario. *Recomendación:* consultar las citas del médico en la fecha y hora antes del POST, o mapear el código 409 específico a un mensaje propio.

**Confirmado:** 37 / 40 · **Pendiente:** 10 (E3, E4).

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST vía repositorio, `createdBy` desde la sesión |
| F2 | 3 | 3 | C | Lista desde el API |
| F3 | 3 | 3 | C | getById y PUT por `recordId` |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 1 | C | Sin verificación explícita de la regla 409 |
| F6 | 3 | 3 | C | `requireData` y `VacApiException` conservan el mensaje del servidor |
| F7 | 3 | 3 | C | Catálogos guardados y leídos de Room |
| F8 | 3 | 3 | C | Valida dosis y fechas |
| F9 | 2 | 1 | C | Layout **no modificado**: `txtLocation` se reutiliza como "dosis aplicadas" y `txtDateTime` como "próxima dosis", con `setLabel` en tiempo de ejecución |
| B1 | 2 | 1 | C | El ViewModel accede directamente a `catalogDao` y `sessionDao`, rompiendo la capa de repositorio |
| B2 | 1 | 0 | C | Textos nuevos en español incrustados en Kotlin ("Dosis aplicadas", "Campo requerido"…) |
| B3 | 1 | 1 | C | Identificadores en inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F5 (−1):** sin regla explícita.
- **F9 (−1):** reutilizar controles con otro significado. *Recomendación:* crear `vac_` ids propios en el layout.
- **B1 (−1):** mover el acceso a los DAO al repositorio.
- **B2 (−1):** pasar los textos a `strings.xml` del módulo.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | `createRecord` con `createdBy` de la sesión |
| F2 | 3 | 3 | C | `getRecords` desde el API |
| F3 | 3 | 3 | C | PUT por `recordId`; además verifica con un GET posterior |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 2 | C | **Rutas duplicadas** en `MedApiService`: legado (`getAll`, `create`, `update {id}`) junto a las nuevas (`getRecords`, `createRecord`) |
| F7 | 3 | 3 | C | Diálogo multiselección alimentado desde Room |
| F8 | 3 | 2 | C | No valida sistólica > diastólica |
| F9 | 2 | 2 | C | Layout ajustado |
| B1 | 2 | 0 | C | Se mantienen `save`/`delete` antiguos con fallback a Room (código muerto y peligroso). El ViewModel construye el repositorio sin la factoría. Hay funciones duplicadas con otro nombre |
| B2 | 1 | 0 | C | Textos incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F6 (−1):** eliminar los endpoints legados.
- **F8 (−1):** agregar la regla de presión arterial.
- **B1 (−2):** borrar `save`/`delete` con fallback y usar `RepositoryFactory`.
- **B2 (−1):** externalizar los textos.

**Confirmado:** 32 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` de la sesión |
| F2 | 3 | 2 | C | La lista se sincroniza a Room (`deleteAll` + `upsert`), pero **getById y la verificación de duplicados usan `CliDao`** |
| F3 | 3 | 3 | C | PUT por `recordId` |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 2 | C | Duplicado de `corporateId` verificado explícitamente + estado `lastErrorCode` |
| F6 | 3 | 2 | C | Pierde parte de los mensajes del servidor (solo muestra el código) |
| F7 | 3 | 3 | C | Cascada de territorios con `TerritoryDao` (solo lectura) y servicios en checkboxes desde Room |
| F8 | 3 | 3 | C | Reglas del escenario |
| F9 | 2 | 2 | C | Layout ajustado |
| B1 | 2 | 1 | C | El ViewModel construye el repositorio sin la factoría |
| B2 | 1 | 0 | C | Toasts en español incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** consultar por id contra el API.
- **F6 (−1):** mostrar el `message` del servidor.
- **B1 (−1):** usar `RepositoryFactory`.
- **B2 (−1):** externalizar los textos.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 2 | C | `createdBy` con fallback `"USR-001"` (`FliCrudActivity.kt:192`) → posible `CREATED_BY_MISMATCH` |
| F2 | 3 | 2 | C | La caché de Room nunca elimina registros; la lista se mezcla con datos obsoletos |
| F3 | 3 | 3 | C | PUT por `recordId` |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 2 | C | Mensajes de error genéricos |
| F7 | 3 | 2 | C | **Listas de aeropuertos y aerolíneas hardcodeadas** como respaldo (`FliCrudActivity.kt:42-58`) |
| F8 | 3 | 2 | C | Validaciones parciales del escenario |
| F9 | 2 | 1 | C | Inconsistencias entre la caché y el API |
| B1 | 2 | 0 | C | El ViewModel hace un *cast* `as? FliRepository`; `repository` es un `var` público |
| B2 | 1 | 0 | C | Valores incrustados (`USR-001`, listas) |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | ids nuevos sin prefijo en `activity_fli_crud.xml` (`spnAirline`, `spnDestCountry`, `txtFlightNum`, `txtPassengers`); sin archivos protegidos modificados |

**Deducciones:**
- **F1 (−1):** quitar el fallback de `createdBy`.
- **F2 (−1):** limpiar la caché o leer del API.
- **F5 (−1):** implementar la regla del escenario.
- **F6 (−1):** propagar el `message` del servidor.
- **F7 (−1):** eliminar las listas de respaldo.
- **F8 (−1):** completar las validaciones del README.
- **F9 (−1):** coherencia entre la caché y el API.
- **B1 (−2):** inyectar por factoría tipada.
- **B2 (−1):** quitar los valores incrustados.
- **B4 (−1):** aplicar el prefijo `fli_`.

**Confirmado:** 27 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 2 | C | Fallback `"USR-001"` en `createdBy` |
| F2 | 3 | 3 | C | Lista desde el API |
| F3 | 3 | 2 | C | El update envía `existingModel.createdBy` (creador original) → `CREATED_BY_MISMATCH` si edita otro usuario |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 0 | C | `existsDuplicate` bloquea la misma cédula, lo que **contradice el Swagger** (el id puede repetirse). La regla real (solape de la propiedad en las fechas) no se verifica |
| F6 | 3 | 2 | C | Mensajes genéricos |
| F7 | 3 | 2 | C | Propiedades desde una caché en memoria, no desde Room |
| F8 | 3 | 1 | C | Falta fin > inicio y depósito ≥ 50 % |
| F9 | 2 | 2 | C | Layout ajustado |
| B1 | 2 | 1 | C | Lógica de negocio en la Activity |
| B2 | 1 | 0 | C | Textos en inglés incrustados en XML y Kotlin |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | ids nuevos sin prefijo `rent_` en `activity_rent_crud.xml` (`spnProperty`, `txtDeposit`, `txtMonthlyRent`, `txtEndDate`…); sin archivos protegidos modificados |

**Deducciones:**
- **F1 (−1):** quitar el fallback.
- **F3 (−1):** `createdBy` del usuario de la sesión.
- **F5 (−2):** reemplazar la regla por el solape de fechas por propiedad.
- **F6 (−1):** propagar el mensaje.
- **F7 (−1):** usar Room.
- **F8 (−2):** agregar las reglas de fechas y depósito.
- **B1 (−1):** mover la lógica de negocio fuera de la Activity.
- **B2 (−1):** externalizar los textos.
- **B4 (−1):** prefijar los recursos.

**Confirmado:** 27 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` de la sesión |
| F2 | 3 | 2 | C | Caché de Room (`replaceAll`) y **getById desde el DAO** |
| F3 | 3 | 3 | C | PUT por `recordId` |
| F4 | 3 | 3 | C | DELETE por `recordId` |
| F5 | 2 | 2 | C | Verifica conflicto de asiento y persona/evento según el Swagger |
| F6 | 3 | 3 | C | Manejo completo de las respuestas |
| F7 | 3 | 3 | C | Catálogos en Room. Los tipos de evento vienen de un `string-array` porque el API no los expone (vacío del API, §2) |
| F8 | 3 | 3 | C | Reglas del escenario |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | El ViewModel no usa la factoría |
| B2 | 1 | 1 | C | `eve_strings.xml` |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Prefijos `eve_` y sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** getById contra el API.
- **B1 (−1):** usar la factoría.

**Confirmado:** 36 / 40 · **Pendiente:** 10. Agregó una prueba unitaria (valor añadido).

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV. Hay capturas, pero sin trazabilidad de entorno o Logcat, por lo que no alcanzan para cambiar el NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 2 | C | Caché de Room y getById desde Room |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 2 | C | Mensajes genéricos |
| F7 | 3 | 3 | C | Checkboxes dinámicos desde Room; `PhaConverters` |
| F8 | 3 | 3 | C | Validaciones |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | El ViewModel hace un *cast* `as? PhaRepository` |
| B2 | 1 | 1 | C | Textos externalizados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | **Modificó `AppDatabase`** (versión 4), archivo protegido |

**Deducciones:**
- **F2 (−1):** getById contra el API.
- **F5 (−1):** implementar la regla del escenario.
- **F6 (−1):** propagar el `message` del servidor.
- **B1 (−1):** quitar el *cast*.
- **B4 (−1):** revertir `AppDatabase` y usar `MasterCatalogDao`.

**Confirmado:** 33 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | Lista solo desde el API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 2 | C | Verificación explícita de `ALREADY_APPLIED` |
| F6 | 3 | 3 | C | `getData(expectedCode)` valida el código esperado |
| F7 | 3 | 3 | C | Catálogos en Room |
| F8 | 3 | 3 | C | Validación del nivel académico |
| F9 | 2 | 2 | C | Coherente. Riesgo menor: provincia, cantón y distrito se capturan como EditText y se concatenan en `address` (frágil), aunque el dato llega al API |
| B1 | 2 | 2 | C | Buen diseño |
| B2 | 1 | 0 | C | Errores en inglés incrustados en el repositorio |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **B2 (−1):** usar recursos o códigos de error.
- *Recomendación (sin descuento adicional):* usar spinners de territorio con `TerritoryDao`.

**Confirmado:** 37 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | API (en memoria) |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Regla de duplicado arbitraria (id + artículo + monto) |
| F6 | 3 | 2 | C | Errores genéricos |
| F7 | 3 | 3 | C | Catálogos en Room |
| F8 | 3 | 2 | C | No valida el precio base ni que la fecha sea futura |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | `BidAmountResult` (sealed class) bien usado; `BidConstants` mezcla responsabilidades |
| B2 | 1 | 1 | C | Constantes centralizadas |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | **Modificó `values-en/strings.xml` y `values-en-rUS/strings.xml`** (recursos protegidos) |

**Deducciones:**
- **F5 (−1):** implementar la regla 409 del Swagger.
- **F6 (−1):** propagar el `message` del servidor.
- **F8 (−1):** agregar las validaciones de precio base y fecha.
- **B1 (−1):** separar las responsabilidades de `BidConstants`.
- **B4 (−1):** mover los textos a un archivo `bid_` propio.

**Confirmado:** 33 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Una `sealed class` de resultado en un único commit; mensaje de commit genérico.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué ventaja da `BidAmountResult` frente a un `Boolean`?
2. ¿De dónde sale la regla id + artículo + monto?
3. *Práctica:* valide que la puja supere el precio base.

---

### 4.11 Módulo 11 – SINPE (`sin_`) – esmeralda

**Entrega:** rama `esmeralda` (`543b20e`), PR #9 "Esmeralda-Sinpe". 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 1 | C | Fallback `"USR-001"` en `createdBy`; `save()` del base sin corregir (siempre `true`, fallback a Room) |
| F2 | 3 | 2 | C | GET parcial |
| F3 | 3 | 0 | C | **El modelo no tiene `recordId`** → el PUT usa la cédula |
| F4 | 3 | 0 | C | DELETE con la cédula y `delete()` siempre `true` |
| F5 | 2 | 0 | C | Errores ocultados (base S3) |
| F6 | 3 | 1 | C | Anotaciones agregadas, pero las rutas `/{recordId}` reciben un valor incorrecto |
| F7 | 3 | 1 | C | `BankEntity` y `SinpeLimitEntity` se guardan, pero **no existe el spinner de bancos** |
| F8 | 3 | 2 | C | Validaciones básicas |
| F9 | 2 | 0 | C | El modelo no coincide con el API |
| B1 | 2 | 0 | C | Defectos del base sin refactorizar |
| B2 | 1 | 0 | C | *Hints* en inglés incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` modificado (versión 3) |

**Deducciones:**
- **F1 (−2):** corregir `save()` y `createdBy`.
- **F2 (−1):** obtener la lista completa desde el API.
- **F3 y F4 (−6):** agregar `recordId` al modelo.
- **F5 (−2):** no ocultar errores; implementar la regla del escenario.
- **F6 (−2):** pasar el `recordId` correcto a las rutas.
- **F7 (−2):** agregar el spinner de bancos.
- **F8 (−1):** completar las validaciones.
- **F9 (−2):** alinear el modelo con el API.
- **B1 (−2):** refactorizar los defectos del base.
- **B2 (−1):** externalizar los *hints*.
- **B4 (−1):** revertir `AppDatabase`.

**Confirmado:** 16 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 3 | C | `checked(response, expectedCode)` |
| F7 | 3 | 3 | C | Tablas tipadas en Room |
| F8 | 3 | 3 | C | Vista previa de deducciones y neto |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | El ViewModel hace un *cast* `as PayRepository` |
| B2 | 1 | 0 | C | Textos en español incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` versión 3 + `Migration(2,3)` |

**Deducciones:**
- **F5 (−1):** implementar la regla del escenario.
- **B1 (−1):** quitar el *cast*.
- **B2 (−1):** externalizar los textos.
- **B4 (−1):** revertir `AppDatabase` y usar `MasterCatalogEntity`.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Escribir una migración formal de Room es poco habitual en el curso: indicio de asistencia o de conocimiento previo.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. Explique la `Migration(2,3)`: ¿qué SQL ejecuta?
2. ¿Cómo se calcula el neto?
3. *Práctica:* agregue la validación de planilla duplicada por período.

---

### 4.13 Módulo 13 – Inventario (`inv_`) – bryan

**Entrega:** rama `bryan` (`d3f31dc`), PR #17 "BryanMatamoros-Inventory". 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 2 | C | Caché de Room (`deleteNotIn`) y getById desde el DAO |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | `isProductCodeTaken` es más restrictivo que la regla `PRODUCT_CODE_CONFLICT` |
| F6 | 3 | 2 | C | Los errores solo se registran en el log |
| F7 | 3 | 3 | C | Catálogos en Room |
| F8 | 3 | 3 | C | Validaciones |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | Lógica de la caché acoplada al repositorio del CRUD |
| B2 | 1 | 1 | C | `inv_strings` |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** getById contra el API.
- **F5 (−1):** ajustar la regla al Swagger.
- **F6 (−1):** mostrar el error al usuario.
- **B1 (−1):** separar la caché del repositorio del CRUD.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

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
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | Solo API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 2 | C | Duplicado de número de contenedor explícito |
| F6 | 3 | 2 | C | Mensajes parciales |
| F7 | 3 | 3 | C | Catálogos en Room |
| F8 | 3 | 2 | C | Falta validar temperatura, peso y refrigeración; la regex `CONT-\d{6}` es arbitraria |
| F9 | 2 | 2 | C | ids `ship_` |
| B1 | 2 | 1 | C | Lógica de validación en la Activity |
| B2 | 1 | 0 | C | Textos incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F6 (−1):** propagar el `message` del servidor.
- **F8 (−1):** reglas de refrigeración y peso.
- **B1 (−1):** mover las validaciones fuera de la Activity.
- **B2 (−1):** externalizar los textos.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- La regex de formato no aparece en el README: indicio de una regla "inventada" por un asistente.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿De dónde sale el formato `CONT-\d{6}`?
2. *Práctica:* exija temperatura cuando el envío es refrigerado.

---

### 4.15 Módulo 15 – Biblioteca (`lib_`) – f-quiros

**Entrega:** rama `f-quiros` (`cbae564`), PR #21 "Francisco-Biblioteca" → **main**. 4 commits (hasta las 22:47).
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 2 | C | Caché de Room y getById desde el DAO |
| F3 | 3 | 2 | C | El update conserva el `createdBy` original → `CREATED_BY_MISMATCH` |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Regla de duplicado arbitraria |
| F6 | 3 | 2 | C | Mensajes genéricos |
| F7 | 3 | 3 | C | Sedes vía Room; libros desde un `string-array` (vacío del API, §2) |
| F8 | 3 | 2 | C | No valida `maxLoanDays` |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 2 | C | Buen diseño |
| B2 | 1 | 1 | C | Recursos externalizados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` versión 3 (`tbl_sedes_biblioteca`) |

**Deducciones:**
- **F2 (−1):** getById contra el API.
- **F3 (−1):** `createdBy` del usuario de la sesión.
- **F5 (−1):** implementar la regla 409 del Swagger.
- **F6 (−1):** propagar el `message` del servidor.
- **F8 (−1):** validar `maxLoanDays`.
- **B4 (−1):** revertir `AppDatabase`.

**Confirmado:** 32 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Desarrollo incremental en 4 commits: trazabilidad razonable.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué responde el API si edita un préstamo creado por otro usuario?
2. *Práctica:* valide que los días de préstamo no superen `maxLoanDays`.

---

### 4.16 Módulo 16 – Divisas (`exch_`) – yul-reyes

**Entrega:** rama `yul-reyes` (`5e9ba66`), PR #15 "YulReyes-Exchange". 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 2 | C | Si el DELETE falla, reintenta con la cédula |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 2 | C | Muestra al usuario el texto crudo `"HTTP 409: {json}"` |
| F7 | 3 | 3 | C | Catálogos |
| F8 | 3 | 2 | C | El tipo de cambio es editable (debería venir del catálogo) |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 0 | C | Duplicación `save`/`saveWithDetails` y `delete`/`deleteWithDetails`. Constructor secundario muerto: cuando la factoría crea el repositorio, el DAO de catálogo queda `null` |
| B2 | 1 | 0 | C | Valores incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` versión 3 y **AGP bajado de 9.4.1 a 9.3.0** en `gradle/libs.versions.toml` |

**Deducciones:**
- **F4 (−1):** eliminar el reintento con la cédula.
- **F5 (−1):** implementar la regla del escenario.
- **F6 (−1):** parsear el `message` del servidor.
- **F8 (−1):** tipo de cambio de solo lectura.
- **B1 (−2):** unificar los métodos duplicados y eliminar el constructor muerto.
- **B2 (−1):** quitar los valores incrustados.
- **B4 (−1):** revertir `AppDatabase` y Gradle.

**Confirmado:** 30 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Funciones duplicadas con sufijo `WithDetails` y un constructor alternativo sin uso: patrón típico de iteraciones con un asistente sin limpieza posterior.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué existen `save` y `saveWithDetails`?
2. ¿Por qué se bajó la versión de AGP?
3. *Práctica:* elimine el método duplicado sin romper el flujo.

---

### 4.17 Módulo 17 – Capacitaciones (`train_`) – jp-rios

**Entrega:** rama `jp-rios` (`9d975b1`), PR #22 "JoseRios-Training" (descripción de 73 caracteres). 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | Solo API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 3 | C | Manejo completo |
| F7 | 3 | 3 | C | Catálogos en Room |
| F8 | 3 | 3 | C | Validaciones |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 2 | C | Inyección por constructor + `ViewModelProvider.Factory` |
| B2 | 1 | 1 | C | Externalizado |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` versión 4 |

**Deducciones:**
- **F5 (−1):** implementar la regla del escenario.
- **B4 (−1):** revertir `AppDatabase`.

**Confirmado:** 36 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Inyección por constructor y factoría de ViewModel en un único commit: arquitectura superior a la del base.
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué usar `ViewModelProvider.Factory`?
2. *Práctica:* implemente la regla de inscripción duplicada.

---

### 4.18 Módulo 18 – Notificaciones (`notif_`) – nailea

**Entrega:** rama `nailea` (`f21aa59`), PR #12 "Nailea" (título fuera de formato). 2 commits.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV. **Riesgo:** `PriorityEntity` se agregó a `AppDatabase` sin subir la versión.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 1 | C | Sin `createdBy`; `save()` del base sin corregir |
| F2 | 3 | 2 | C | GET anotado |
| F3 | 3 | 0 | C | Sin `recordId` |
| F4 | 3 | 0 | C | Sin `recordId`; `delete()` siempre `true` |
| F5 | 2 | 0 | C | Errores ocultados |
| F6 | 3 | 1 | C | Solo se agregaron anotaciones |
| F7 | 3 | 2 | C | Spinner de prioridad con fallback hardcodeado "Baja/Media/Alta" (por defecto "Alta") |
| F8 | 3 | 1 | C | Validaciones mínimas |
| F9 | 2 | 0 | C | El modelo no coincide con el API |
| B1 | 2 | 0 | C | Defectos del base sin refactorizar |
| B2 | 1 | 0 | C | Valores incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` modificado sin subir la versión |

**Deducciones:**
- **F1 (−2):** agregar `createdBy` y corregir `save()`.
- **F2 (−1):** completar la lista desde el API.
- **F3 y F4 (−6):** agregar `recordId`.
- **F5 (−2):** no ocultar errores; implementar la regla del escenario.
- **F6 (−2):** completar la integración más allá de las anotaciones.
- **F7 (−1):** eliminar el fallback hardcodeado.
- **F8 (−2):** completar las validaciones.
- **F9 (−2):** alinear el modelo con el API.
- **B1 (−2):** refactorizar los defectos del base.
- **B2 (−1):** quitar los valores incrustados.
- **B4 (−1):** usar `MasterCatalogEntity`.

**Confirmado:** 16 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Cambios mínimos; no hay patrones de generación masiva.
- *Rango orientativo:* bajo (0–30 %). *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué pasa en Room si se agrega una entidad sin subir la versión?
2. *Práctica:* agregue `recordId` y `createdBy` al modelo.

---

### 4.19 Módulo 19 – Dashboard de aportes (`dash_`) – kristel

**Entrega:** rama `kristel` (`12e40ab`), PR #19 "kristel- Contribution dashboard". 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 1 | C | `save()` del base sin corregir |
| F2 | 3 | 1 | C | `syncList` solo inserta los registros no vistos; la lista sale de Room |
| F3 | 3 | 1 | C | Flujo de actualización del base |
| F4 | 3 | 1 | C | `delete()` siempre `true` |
| F5 | 2 | 2 | C | Regla correcta (id + mes + año), verificada sobre la caché de Room |
| F6 | 3 | 2 | C | Anotaciones y rutas |
| F7 | 3 | 2 | C | El tipo de aporte se elige en el spinner pero no se persiste |
| F8 | 3 | 2 | C | El año se fuerza al año activo |
| F9 | 2 | 0 | C | Inconsistencia entre la interfaz y los datos guardados |
| B1 | 2 | 0 | C | La Activity accede directamente a la base de datos |
| B2 | 1 | 0 | C | Valores incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` versión 3 |

**Deducciones:**
- **F1, F3 y F4 (−6):** propagar los resultados reales del API.
- **F2 (−2):** lista desde el API.
- **F6 (−1):** propagar el `message` del servidor.
- **F7 (−1):** persistir el tipo de aporte.
- **F8 (−1):** permitir elegir el año.
- **F9 (−2):** alinear la interfaz con los datos guardados.
- **B1 (−2):** acceder a la base de datos mediante el repositorio.
- **B2 (−1):** quitar los valores incrustados.
- **B4 (−1):** revertir `AppDatabase`.

**Confirmado:** 21 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- La regla de duplicado es correcta, pero la integración es incompleta: perfil mixto.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Por qué `save()` devuelve `true` si el API falla?
2. *Práctica:* persista el tipo de aporte seleccionado.

---

### 4.20 Módulo 20 – Pólizas de seguro (`payen_`) – allen

**Entrega:** rama `allen` (`acc7247`), PR #3 "AllenVargas-Insurance". 4 commits.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 2 | C | Caché de Room que nunca elimina registros |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 2 | C | `POLICY_NUMBER_DUPLICATE` manejado explícitamente |
| F6 | 3 | 2 | C | Mensajes parciales |
| F7 | 3 | 3 | C | Catálogos |
| F8 | 3 | 3 | C | Prima < cobertura y mínimos |
| F9 | 2 | 1 | C | Datos obsoletos en la caché |
| B1 | 2 | 1 | C | La Activity lee `MasterCatalogDao` directamente |
| B2 | 1 | 1 | C | Externalizado |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 1 | C | Sin archivos protegidos modificados |

**Deducciones:**
- **F2 (−1):** lista desde el API o limpiar la caché.
- **F6 (−1):** propagar el `message` del servidor.
- **F9 (−1):** coherencia entre la caché y el API.
- **B1 (−1):** leer los catálogos mediante el repositorio.

**Confirmado:** 34 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- 4 commits graduales: trazabilidad razonable.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué pasa en la lista cuando se elimina una póliza desde otro dispositivo?
2. *Práctica:* use un `replaceAll` transaccional.

---

### 4.21 Módulo 21 – Marketing (`mark_`) – diana

**Entrega:** rama `diana` (`cbc444f`), PR #10 "DianaGomez-Marketing". 1 commit. Contiene comentarios como "Error 8 fix".
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | Solo API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Regla arbitraria (código **o** nombre) |
| F6 | 3 | 2 | C | Mensajes parciales |
| F7 | 3 | 3 | C | Catálogos |
| F8 | 3 | 2 | C | Validaciones parciales |
| F9 | 2 | 1 | C | El layout no tiene `txtActualExpense` ni `chkActive`, pero agrega código, líder y provincia |
| B1 | 2 | 1 | C | Responsabilidades mezcladas |
| B2 | 1 | 1 | C | Externalizado |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | **Modificó `MedCrudActivity` (de otro estudiante)** y `AppDatabase` |

**Deducciones:**
- **F5 (−1):** implementar la regla 409 del Swagger.
- **F6 (−1):** propagar el `message` del servidor.
- **F8 (−1):** completar las validaciones.
- **F9 (−1):** alinear el layout con el Swagger.
- **B1 (−1):** separar responsabilidades.
- **B4 (−1):** revertir los cambios ajenos.

**Confirmado:** 32 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Comentarios numerados del tipo "Error 8 fix" reflejan una corrección iterativa guiada por una lista de errores (posible sesión con un asistente).
- *Rango orientativo:* 40–70 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué era el "Error 8"?
2. ¿Por qué cambió `MedCrudActivity`?
3. *Práctica:* agregue `mark_chkActive` al layout y al modelo.

---

### 4.22 Módulo 22 – Seguros (`ens_`) – jimena

**Entrega:** rama `jimena` (`dfade6c`), PR #8 "JimenaAcosta-Insurance" (sin descripción). 3 commits.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 2 | C | Caché de Room desactualizada |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 2 | C | `POLICY_NUMBER_DUPLICATE` explícito |
| F6 | 3 | 2 | C | Cuerpo sin tipo (`Map<String, Any>`) |
| F7 | 3 | 3 | C | Catálogos |
| F8 | 3 | 2 | C | No valida `minPremium` |
| F9 | 2 | 1 | C | Datos obsoletos |
| B1 | 2 | 1 | C | `Map` en lugar de un DTO |
| B2 | 1 | 0 | C | Textos incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` modificado |

**Deducciones:**
- **F2 (−1):** lista desde el API o limpiar la caché.
- **F6 (−1):** usar un DTO tipado.
- **F8 (−1):** validar `minPremium`.
- **F9 (−1):** coherencia entre la caché y el API.
- **B1 (−1):** reemplazar el `Map` por un DTO.
- **B2 (−1):** externalizar los textos.
- **B4 (−1):** revertir `AppDatabase`.

**Confirmado:** 31 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- Patrones mixtos.
- *Rango orientativo:* 20–50 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Qué riesgo tiene `Map<String, Any>` frente a un DTO?
2. *Práctica:* valide la prima mínima del catálogo.

---

### 4.23 Módulo 23 – Vehículos (`veh_`) – saray

**Entrega:** rama `saray` (`59d7a52`), PR #5 "SarayCastillo-Vehicles". 3 commits.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 3 | C | POST con `createdBy` |
| F2 | 3 | 3 | C | Solo API |
| F3 | 3 | 3 | C | PUT |
| F4 | 3 | 3 | C | DELETE |
| F5 | 2 | 1 | C | Sin regla explícita |
| F6 | 3 | 3 | C | `save` basado en `Result` |
| F7 | 3 | 3 | C | Tablas `VehCatalog` |
| F8 | 3 | 3 | C | Validaciones sólidas |
| F9 | 2 | 2 | C | Coherente |
| B1 | 2 | 1 | C | Diseño correcto, pero con funciones repetidas |
| B2 | 1 | 1 | C | Externalizado |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | `AppDatabase` modificado |

**Deducciones:**
- **F5 (−1):** implementar la regla de placa duplicada.
- **B1 (−1):** eliminar las funciones repetidas.
- **B4 (−1):** usar `MasterCatalogEntity`.

**Confirmado:** 35 / 40 · **Pendiente:** 10.

**Análisis de uso de IA:**
- El uso de `Result` es consistente en todo el módulo.
- *Rango orientativo:* 30–60 %. *Declarado:* no disponible.

**Preguntas de verificación:**
1. ¿Cómo se propaga el `Result` hasta la interfaz?
2. *Práctica:* agregue la verificación de placa duplicada.

---

### 4.24 Módulo 24 – Productos (`prod_`) – Jordan

**Entrega:** rama `Jordan` (`6f000ca`), PR #24 "Jordan" → **main** (título y destino incorrectos). 1 commit.
**Ejecución:** E1 5 (A) · E2 3 (A) · E3 NV · E4 NV. **Riesgo transversal:** modificó `ApiClient.kt`.

| Ind. | Máx. | Obt. | Est. | Evidencia |
|---|---:|---:|---|---|
| F1 | 3 | 0 | C | `ProdApiService` sigue sin anotaciones → el CRUD solo funciona en Room local; `createdBy` eliminado |
| F2 | 3 | 1 | C | Lista desde Room |
| F3 | 3 | 0 | C | Sin REST |
| F4 | 3 | 0 | C | Sin REST |
| F5 | 2 | 1 | C | Compara `it.id` con `currentId` (regla incorrecta) |
| F6 | 3 | 0 | C | Sin integración REST |
| F7 | 3 | 0 | C | Productos hardcodeados |
| F8 | 3 | 2 | C | Validaciones de formulario |
| F9 | 2 | 0 | C | `ProdModel` pasó a `Identifier` y perdió los atributos de `Person` |
| B1 | 2 | 0 | C | Rompe la jerarquía del modelo |
| B2 | 1 | 0 | C | Valores incrustados |
| B3 | 1 | 1 | C | Inglés |
| B4 | 1 | 0 | C | **Modificó `ApiClient.kt`** (protegido) y `AppDatabase` versión 3 |

**Deducciones:**
- **F1 (−3):** anotar `ProdApiService` y restaurar `createdBy`.
- **F2 (−2):** lista desde el API.
- **F3, F4 y F6 (−9):** integrar el CRUD con REST.
- **F5 (−1):** implementar la regla del Swagger.
- **F7 (−3):** catálogos desde REST y Room.
- **F8 (−1):** completar las reglas del README.
- **F9 (−2):** restaurar el modelo.
- **B1 (−2):** restaurar la jerarquía del modelo.
- **B2 (−1):** quitar los valores incrustados.
- **B4 (−1):** revertir `ApiClient` y `AppDatabase`.

**Confirmado:** 13 / 40 · **Pendiente:** 10.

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
| 1 | app_ | pablo-aguero | #6 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 3 | 2 | 24 | 2 | 1 | 1 | 1 | 5 | **37** | 37–47 | Pendiente E3/E4 |
| 2 | vac_ | carlos | #2 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 3 | 1 | 23 | 1 | 0 | 1 | 1 | 3 | **34** | 34–44 | Pendiente E3/E4 |
| 3 | med_ | luism | #18 (→main) | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 2 | 2 | 22 | 0 | 0 | 1 | 1 | 2 | **32** | 32–42 | Pendiente E3/E4 |
| 4 | cli_ | c-bonilla | #14 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 2 | 2 | 3 | 3 | 2 | 23 | 1 | 0 | 1 | 1 | 3 | **34** | 34–44 | Pendiente E3/E4 |
| 5 | fli_ | BrandonConejo | #7 | 5 | 3 | NV | NV | 2 | 2 | 3 | 3 | 1 | 2 | 2 | 2 | 1 | 18 | 0 | 0 | 1 | 0 | 1 | **27** | 27–37 | Pendiente E3/E4 |
| 6 | rent_ | yordi | #13 | 5 | 3 | NV | NV | 2 | 3 | 2 | 3 | 0 | 2 | 2 | 1 | 2 | 17 | 1 | 0 | 1 | 0 | 2 | **27** | 27–37 | Pendiente E3/E4 |
| 7 | eve_ | isaac | #4 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 2 | 3 | 3 | 3 | 2 | 24 | 1 | 1 | 1 | 1 | 4 | **36** | 36–46 | Pendiente E3/E4 |
| 8 | pha_ | Jeremy | #23 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 22 | 1 | 1 | 1 | 0 | 3 | **33** | 33–43 | Pendiente E3/E4 |
| 9 | recru_ | mario | #1 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 3 | 3 | 3 | 2 | 25 | 2 | 0 | 1 | 1 | 4 | **37** | 37–47 | Pendiente E3/E4 |
| 10 | bid_ | krystal | #16 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 2 | 2 | 22 | 1 | 1 | 1 | 0 | 3 | **33** | 33–43 | Pendiente E3/E4 |
| 11 | sin_ | esmeralda | #9 | 5 | 3 | NV | NV | 1 | 2 | 0 | 0 | 0 | 1 | 1 | 2 | 0 | 7 | 0 | 0 | 1 | 0 | 1 | **16** | 16–26 | Pendiente E3/E4 |
| 12 | pay_ | sharon | #11 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 3 | 2 | 24 | 1 | 0 | 1 | 0 | 2 | **34** | 34–44 | Pendiente E3/E4 |
| 13 | inv_ | bryan | #17 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 22 | 1 | 1 | 1 | 1 | 4 | **34** | 34–44 | Pendiente E3/E4 |
| 14 | ship_ | maria | #20 (→main) | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 2 | 3 | 2 | 2 | 23 | 1 | 0 | 1 | 1 | 3 | **34** | 34–44 | Pendiente E3/E4 |
| 15 | lib_ | f-quiros | #21 (→main) | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 1 | 2 | 3 | 2 | 2 | 20 | 2 | 1 | 1 | 0 | 4 | **32** | 32–42 | Pendiente E3/E4 |
| 16 | exch_ | yul-reyes | #15 | 5 | 3 | NV | NV | 3 | 3 | 3 | 2 | 1 | 2 | 3 | 2 | 2 | 21 | 0 | 0 | 1 | 0 | 1 | **30** | 30–40 | Pendiente E3/E4 |
| 17 | train_ | jp-rios | #22 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 3 | 2 | 24 | 2 | 1 | 1 | 0 | 4 | **36** | 36–46 | Pendiente E3/E4 |
| 18 | notif_ | nailea | #12 | 5 | 3 | NV | NV | 1 | 2 | 0 | 0 | 0 | 1 | 2 | 1 | 0 | 7 | 0 | 0 | 1 | 0 | 1 | **16** | 16–26 | Pendiente E3/E4 (riesgo de BD) |
| 19 | dash_ | kristel | #19 | 5 | 3 | NV | NV | 1 | 1 | 1 | 1 | 2 | 2 | 2 | 2 | 0 | 12 | 0 | 0 | 1 | 0 | 1 | **21** | 21–31 | Pendiente E3/E4 |
| 20 | payen_ | allen | #3 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 2 | 2 | 3 | 3 | 1 | 22 | 1 | 1 | 1 | 1 | 4 | **34** | 34–44 | Pendiente E3/E4 |
| 21 | mark_ | diana | #10 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 2 | 3 | 2 | 1 | 21 | 1 | 1 | 1 | 0 | 3 | **32** | 32–42 | Pendiente E3/E4 |
| 22 | ens_ | jimena | #8 | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 2 | 2 | 3 | 2 | 1 | 21 | 1 | 0 | 1 | 0 | 2 | **31** | 31–41 | Pendiente E3/E4 |
| 23 | veh_ | saray | #5 | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 1 | 3 | 3 | 3 | 2 | 24 | 1 | 1 | 1 | 0 | 3 | **35** | 35–45 | Pendiente E3/E4 |
| 24 | prod_ | Jordan | #24 (→main) | 5 | 3 | NV | NV | 0 | 1 | 0 | 0 | 1 | 0 | 0 | 2 | 0 | 4 | 0 | 0 | 1 | 0 | 1 | **13** | 13–23 | Pendiente E3/E4 (riesgo en `ApiClient`) |
| 25 | lic_ | jose-andres | — | 5 | 3 | NV | NV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **8** | 8–18* | Sin entrega |
| 26 | wat_ | (sin asignar) | — | 5 | 3 | NV | NV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **8** | 8–18* | Sin entrega |

\* En la práctica, E3 y E4 serían 0 para Lic y Wat, porque el código del base falla de forma determinista (S2). Aun así se mantienen en NV hasta que se ejecuten.

### 5.1 Resumen estadístico (puntos confirmados /40, módulos con entrega, n = 24)

- **Máximo:** 37 (pablo-aguero, mario).
- **Mínimo:** 13 (Jordan).
- **Mediana:** 33.
- **Defectos más frecuentes:**
  - F5 sin la regla del Swagger: 17 módulos.
  - `AppDatabase` modificado (B4): 12 módulos.
  - Lista o getById desde Room, o GET incompleto (F2): 12 módulos.
  - Hardcoding nuevo (B2): 14 módulos.

### 5.2 Para cerrar la nota sobre 50

1. Ejecutar `assembleDebug` y la instalación para respaldar formalmente E1 y E2 (hoy están asignados por instrucción).
2. Verificar **E3/E4** módulo por módulo: abrir la lista y el CRUD, crear, editar y eliminar, y revisar Logcat.
   - Saray (`evidencias/`), Diana (`entrega/evidencias/`), Jimena (`app/Modulo_polizas_con_imagenes/evidencias/`) y Jeremy aportaron capturas, que sirven de apoyo pero no reemplazan la ejecución controlada.
   - Atender especialmente a Notif (riesgo de *identity hash* de Room), Prod (`ApiClient` modificado) y las ramas que modifican `AppDatabase` al integrarse juntas.
3. Sumar E3 + E4 a los puntos confirmados.

### 5.3 Uso de IA – consolidado (informativo, sin efecto en la nota)

Ningún estudiante declaró uso de IA en su documentación (búsqueda en los `.md` entregados sin coincidencias). El **porcentaje declarado no está disponible** en ningún caso. Los rangos de la tabla son estimaciones orientativas basadas en indicadores de trazabilidad, **no en evidencia concluyente**, y solo deben usarse para orientar la defensa oral.

| Indicio alto (60–90 %) | Indicio medio (30–70 %) | Indicio bajo o no determinable |
|---|---|---|
| eve (commit de 1437 líneas + KDoc uniforme) | app, med, recru, pay, exch, train, mark, fli, rent, pha, bid, inv, ship, veh | vac, cli, lib, payen, ens, dash, notif, sin, prod, lic, wat |

---

## 6. Tabla de calificaciones y uso de IA por estudiante

| N.º | Módulo | Estudiante | Ejecución E1+E2 (/10) | Funcional F (/25) | Buenas prácticas B (/5) | Puntos confirmados (/40) | Pendiente E3+E4 (/10) | Nota mínima posible (/50) | Nota máxima posible (/50) | ¿Se demuestra uso de IA? | % de uso de IA demostrado | % de uso de IA estimado (orientativo, no verificado) | Estado |
|---:|---|---|---:|---:|---:|---:|---|---:|---:|---|---|---|---|
| 1 | `app_` | pablo-aguero | 8 | 24 | 5 | **37** | NV | 37 | 47 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 2 | `vac_` | carlos | 8 | 23 | 3 | **34** | NV | 34 | 44 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 3 | `med_` | luism | 8 | 22 | 2 | **32** | NV | 32 | 42 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 4 | `cli_` | c-bonilla | 8 | 23 | 3 | **34** | NV | 34 | 44 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 5 | `fli_` | BrandonConejo | 8 | 18 | 1 | **27** | NV | 27 | 37 | No | No determinable | No determinable (30–60 %) | Pendiente E3/E4 |
| 6 | `rent_` | yordi | 8 | 17 | 2 | **27** | NV | 27 | 37 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 7 | `eve_` | isaac | 8 | 24 | 4 | **36** | NV | 36 | 46 | No | No determinable | 60–90 % | Pendiente E3/E4 |
| 8 | `pha_` | Jeremy | 8 | 22 | 3 | **33** | NV | 33 | 43 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 9 | `recru_` | mario | 8 | 25 | 4 | **37** | NV | 37 | 47 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 10 | `bid_` | krystal | 8 | 22 | 3 | **33** | NV | 33 | 43 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 11 | `sin_` | esmeralda | 8 | 7 | 1 | **16** | NV | 16 | 26 | No | No determinable | No determinable | Pendiente E3/E4 |
| 12 | `pay_` | sharon | 8 | 24 | 2 | **34** | NV | 34 | 44 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 13 | `inv_` | bryan | 8 | 22 | 4 | **34** | NV | 34 | 44 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 14 | `ship_` | maria | 8 | 23 | 3 | **34** | NV | 34 | 44 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 15 | `lib_` | f-quiros | 8 | 20 | 4 | **32** | NV | 32 | 42 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 16 | `exch_` | yul-reyes | 8 | 21 | 1 | **30** | NV | 30 | 40 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 17 | `train_` | jp-rios | 8 | 24 | 4 | **36** | NV | 36 | 46 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 18 | `notif_` | nailea | 8 | 7 | 1 | **16** | NV | 16 | 26 | No | No determinable | Bajo (0–30 %) | Pendiente E3/E4 |
| 19 | `dash_` | kristel | 8 | 12 | 1 | **21** | NV | 21 | 31 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 20 | `payen_` | allen | 8 | 22 | 4 | **34** | NV | 34 | 44 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 21 | `mark_` | diana | 8 | 21 | 3 | **32** | NV | 32 | 42 | No | No determinable | 40–70 % | Pendiente E3/E4 |
| 22 | `ens_` | jimena | 8 | 21 | 2 | **31** | NV | 31 | 41 | No | No determinable | 20–50 % | Pendiente E3/E4 |
| 23 | `veh_` | saray | 8 | 24 | 3 | **35** | NV | 35 | 45 | No | No determinable | 30–60 % | Pendiente E3/E4 |
| 24 | `prod_` | Jordan | 8 | 4 | 1 | **13** | NV | 13 | 23 | No | No determinable | No determinable | Pendiente E3/E4 |
| 25 | `lic_` | jose-andres | 8 | 0 | 0 | **8** | NV | 8 | 18 | No aplica | No aplica | No aplica | Sin entrega |
| 26 | `wat_` | (sin asignar) | 8 | 0 | 0 | **8** | NV | 8 | 18 | No aplica | No aplica | No aplica | Sin entrega |

**Notas:**
- **Nota sobre 50:** sigue pendiente. La mínima supone 0 puntos en E3 + E4 y la máxima, 10. NV significa "no verificado".
- **¿Se demuestra uso de IA?:** "No" significa que no hay prueba; no significa que el estudiante no la haya usado. No se encontraron declaraciones ni rastros explícitos de IA en commits, descripciones de PR, código ni documentos de texto entregados. No se revisó el texto contenido en las imágenes.
- **% estimado:** es una apreciación cualitativa basada en commits y estilo de código, no una medición. No debe usarse como prueba ni para descontar puntos; sirve para orientar la defensa oral.
- **No aplica:** módulos sin entrega. Sus 8 puntos provienen solo de E1 y E2, asignados por instrucción del docente.
