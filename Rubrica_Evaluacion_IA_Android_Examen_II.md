# Rúbrica de evaluación de los 26 módulos Android mediante inteligencia artificial

## 1. Objetivo

Evaluar individualmente los **26 módulos** del proyecto Android compartido, contrastando su implementación con los requerimientos del `README.md` y generando una **calificación máxima de 50 puntos por módulo**.

- **Repositorio:** https://github.com/utn-app-movil/examenII-movil-g1
- **Documentación API:** https://examen2-api-movil-asa8hud6ghfddvfv.eastus-01.azurewebsites.net/swagger/

La evaluación combina:

1. **Análisis estático:** Kotlin, XML, arquitectura y configuración.
2. **Análisis funcional:** compilación, instalación, navegación, API y persistencia.
3. **Análisis de calidad:** orientación a objetos, convenciones y restricciones del examen.

> **Regla fundamental:** no otorgar puntos únicamente porque exista una clase o método. Cada puntuación debe tener evidencia verificable. Un criterio no comprobado debe marcarse **No verificable**, no asumirse automáticamente como incumplido.

## 2. Rúbrica detallada (50 puntos)

### 2.1. Ejecución e instalación (20 puntos)

| ID | Subcriterio | Máximo | Evidencia requerida |
|---|---|---:|---|
| E1 | Compila correctamente con Gradle | 5 | Salida de `assembleDebug` |
| E2 | APK instalable en emulador o dispositivo | 5 | Resultado de ADB |
| E3 | Se abre la pantalla del módulo y se visualizan sus componentes | 5 | Navegación y captura |
| E4 | Pantalla estable durante las interacciones | 5 | Pruebas y Logcat |
| **Total** | | **20** | |

**Escala para E3 y E4:** 5 = comprobado; 3 = problemas menores; 1 = fallos importantes; 0 = incumplimiento comprobado. Para E1 y E2 se recomienda 5 o 0 según resultado verificable.

**Equidad:** en un proyecto compartido, un fallo global de compilación no debe atribuirse automáticamente a todos. Comparar `development`, el branch individual y los cambios introducidos por cada estudiante.

### 2.2. Funcionalidad (25 puntos)

| ID | Subcriterio | Máximo | Qué verificar |
|---|---|---:|---|
| F1 | Crear registros | 3 | Formulario, validaciones, POST y respuesta |
| F2 | Consultar registros | 3 | GET, listado y visualización |
| F3 | Actualizar registros | 3 | Carga previa, PUT/PATCH y persistencia |
| F4 | Eliminar registros | 3 | DELETE y actualización del listado |
| F5 | Verificación de duplicados | 2 | Regla de unicidad específica del escenario |
| F6 | Integración con API REST | 3 | Endpoints, métodos HTTP, parámetros y manejo de respuestas |
| F7 | Base de datos local y catálogos | 3 | Consulta al ingresar a la lista, almacenamiento local y uso en formulario |
| F8 | Validaciones e integración | 3 | Reglas del README, campos obligatorios y relaciones |
| F9 | Consistencia de datos | 2 | Coherencia entre API, BD e interfaz |
| **Total** | | **25** | |

**Escala de 3 puntos:** 3 = correcto y comprobado; 2 = funcional con defectos menores; 1 = parcial con fallos importantes; 0 = no implementado o incorrecto, comprobado.

**Escala de 2 puntos:** 2 = completo; 1 = parcial; 0 = incumplimiento comprobado.

**Comprobaciones especiales:**

- **F5:** validar duplicados conforme a la regla de negocio, no mediante comparaciones arbitrarias.
- **F6:** contrastar el código con Swagger y verificar respuestas y errores; una llamada declarada no demuestra ejecución exitosa.
- **F7:** comprobar cuatro pasos: obtener catálogos desde API al entrar a la lista, guardarlos en BD, recuperarlos de BD y utilizarlos en el layout CRUD. Cargarlos directamente en un `Spinner` desde API no cumple por sí solo.
- **F9:** después de editar o eliminar, verificar persistencia y coherencia, no solo cambios visuales temporales.

### 2.3. Buenas prácticas (5 puntos)

| ID | Subcriterio | Máximo | Qué verificar |
|---|---|---:|---|
| B1 | Orientación a objetos y diseño | 2 | Encapsulamiento, responsabilidades, reutilización y herencia o composición apropiada |
| B2 | Evitar hardcoding nuevo | 1 | Textos, URLs, valores y configuraciones incrustados |
| B3 | Nombres en inglés | 1 | Clases, métodos, variables, propiedades y objetos |
| B4 | Prefijos y restricciones | 1 | Prefijo asignado y archivos protegidos |
| **Total** | | **5** | |

**Revisión técnica:** `Activity`, `Fragment`, `ViewModel`, `Repository`, `DAO`, Room, Retrofit, coroutines, manejo de errores, duplicación de código y separación de responsabilidades, según aplique.

No penalizar la ausencia de herencia cuando composición u otras abstracciones sean más apropiadas.

**Restricciones originales del examen:** no modificar Manifest, MainActivity, login, String, menú, utilidades, `IBaseViewModel`, `IRepository`, `Country`, `Identifier`, `Person`, `AppDatabase`, `ApiClient`, `ApiResponse`, `AuthApiService`, `Territory` ni `UserSession` o sus componentes relacionados. Si una mejora exige modificar un archivo restringido, documentar el problema y la solución propuesta sin realizar el cambio.

## 3. Procedimiento de evaluación por módulo

### Paso 1. Identificar alcance y autoría

Recopilar escenario, branch, prefijo, README y cambios Git. Ejemplo:

```yaml
student: pablo-aguero
module: Citas
prefix: app_
branch: pablo-aguero
base_branch: development
max_score: 50
```

Analizar `git diff` y también las dependencias compartidas utilizadas por el módulo. No confundir código preexistente con cambios del estudiante.

### Paso 2. Análisis estático

Localizar Activities, layouts, ViewModels, servicios API, modelos, repositorios, DAOs, validaciones y manejo de errores. Registrar **archivo, método y líneas** para cada hallazgo.

### Paso 3. Pruebas ejecutables

| Herramienta | Propósito |
|---|---|
| Android Gradle | Compilar con `assembleDebug` |
| ADB | Instalar y abrir la aplicación |
| Logcat | Detectar excepciones y cierres |
| JUnit | Pruebas unitarias |
| Espresso | Interacción con pantallas |
| MockWebServer | Integración HTTP controlada |
| IA | Analizar código, evidencias y justificaciones |

Para validar persistencia real, probar los endpoints del examen con datos de prueba seguros. Evitar acciones destructivas sobre información real.

### Paso 4. Calificar cada criterio

Estados permitidos:

- **Cumple:** evidencia suficiente.
- **Cumple parcialmente:** implementación incompleta comprobada.
- **No cumple:** ausencia o funcionamiento incorrecto comprobado.
- **No verificable:** faltan pruebas o acceso; dejar pendiente y reportar calificación provisional.

Registrar puntos, evidencia, problema, impacto y recomendación por criterio.

## 4. Plantilla de informe individual

**Módulo:** [escenario]  
**Estudiante / branch:** [nombre]  
**Prefijo:** [prefijo]  
**Commit evaluado:** [hash]  
**Fecha:** [fecha]

| ID | Criterio | Máximo | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | | | |
| E2 | Instalación | 5 | | | |
| E3 | Apertura de pantalla | 5 | | | |
| E4 | Estabilidad | 5 | | | |
| F1 | Crear | 3 | | | |
| F2 | Consultar | 3 | | | |
| F3 | Actualizar | 3 | | | |
| F4 | Eliminar | 3 | | | |
| F5 | Duplicados | 2 | | | |
| F6 | API REST | 3 | | | |
| F7 | BD y catálogos | 3 | | | |
| F8 | Validaciones | 3 | | | |
| F9 | Consistencia | 2 | | | |
| B1 | Orientación a objetos | 2 | | | |
| B2 | Hardcoding | 1 | | | |
| B3 | Inglés | 1 | | | |
| B4 | Prefijos y restricciones | 1 | | | |
| **Total** | | **50** | | | |

**Hallazgos:**

- **ID:** [criterio]
- **Problema:** [descripción]
- **Evidencia:** [archivo, líneas, prueba, Logcat o captura]
- **Impacto:** [efecto funcional o técnico]
- **Puntuación:** [obtenido/máximo]
- **Recomendación:** [acción concreta]

**Puntuación confirmada:** [suma de criterios verificados] / [suma de máximos verificados]  
**Puntos pendientes de verificación:** [suma de máximos no verificables]  
**Calificación final /50:** [completar solo cuando se verifiquen los criterios pendientes o el profesor resuelva su tratamiento]

## 5. Ejemplo ilustrativo (datos ficticios, no evaluación real)

**Módulo:** Citas  
**Branch:** `pablo-aguero`  
**Prefijo:** `app_`

| ID | Máximo | Obtenido |
|---|---:|---:|
| E1 | 5 | 5 |
| E2 | 5 | 5 |
| E3 | 5 | 5 |
| E4 | 5 | 3 |
| F1 | 3 | 3 |
| F2 | 3 | 3 |
| F3 | 3 | 2 |
| F4 | 3 | 0 |
| F5 | 2 | 1 |
| F6 | 3 | 2 |
| F7 | 3 | 2 |
| F8 | 3 | 2 |
| F9 | 2 | 1 |
| B1 | 2 | 2 |
| B2 | 1 | 0 |
| B3 | 1 | 1 |
| B4 | 1 | 1 |
| **Total** | **50** | **38** |

**Calificación ficticia:** **38/50 (76 %)**.

**Ejemplo de hallazgo F4:** la eliminación solo modifica la lista local y no persiste mediante DELETE. Evidencia requerida: método, llamada HTTP y prueba. **0/3**.

**Ejemplo de hallazgo B2:** textos nuevos incrustados en Kotlin. Evidencia requerida: archivo y líneas. **0/1**. Proponer solución sin incumplir las restricciones sobre archivos del proyecto base.

## 6. Informe consolidado de 26 módulos

Generar un Excel con una hoja de resumen y otra de hallazgos detallados.

**Resumen:** módulo, branch, prefijo, ejecución `/20`, funcionalidad `/25`, calidad `/5`, total `/50`, criterios pendientes y estado de revisión.

**Detalle:** ID de criterio, máximo, obtenido, estado, archivo, línea, evidencia, error, recomendación y observaciones del profesor.

Para los 26 escenarios y prefijos, utilizar la tabla de asignación del enunciado original. La rama del módulo 26 (Monitoreo de calidad del agua, `wat_`) no fue especificada y debe confirmarse.

## 7. Prompt para la IA evaluadora

> **Rol:** Actúa como evaluador técnico de un examen universitario de desarrollo Android.
>
> **Objetivo:** Analizar individualmente los 26 módulos de un proyecto compartido y asignar hasta 50 puntos por módulo, según la rúbrica E1-E4, F1-F9 y B1-B4.
>
> **Instrucciones:**
>
> 1. Lee los requerimientos específicos del escenario en el README.
> 2. Identifica el branch, prefijo y archivos del estudiante.
> 3. Examina Kotlin, XML y dependencias relevantes.
> 4. Evalúa los 17 subcriterios con sus máximos exactos.
> 5. Contrasta operaciones CRUD con los endpoints documentados en Swagger.
> 6. Comprueba uso de API, BD local y catálogos.
> 7. Revisa validaciones y reglas de negocio específicas.
> 8. Analiza orientación a objetos, hardcoding y nombres en inglés.
> 9. Verifica prefijos y archivos restringidos mediante Git diff.
> 10. Utiliza resultados reales de compilación, instalación y pruebas si están disponibles.
> 11. No inventes pruebas ni afirmes que una función opera por la sola presencia de código.
> 12. No atribuyas fallos compartidos a un estudiante sin evidencia de autoría.
> 13. Para cada criterio indica puntos, estado, justificación y evidencia concreta.
> 14. Marca como No verificable cualquier criterio sin pruebas suficientes y deja sus puntos pendientes.
> 15. Genera un informe individual y uno consolidado de los 26 módulos.
>
> **Salida:** tabla de 17 criterios por módulo, hallazgos con archivos y líneas, puntuación confirmada, puntos pendientes, recomendaciones y resumen consolidado.

## 8. Recomendación de implementación

Utilizar una **evaluación híbrida**:

| Evaluación | Responsable recomendado |
|---|---|
| Compilación e instalación | Gradle + ADB |
| CRUD y pantallas | Espresso + pruebas automatizadas + IA |
| API y persistencia | Pruebas de integración + IA |
| Arquitectura y convenciones | IA respaldada por código fuente |
| Calificación definitiva | Profesor, con evidencias verificadas |

### Entregables

1. Rúbrica detallada y uniforme de 50 puntos.
2. Evaluador automatizado que recorra los módulos.
3. Reporte Markdown individual por estudiante.
4. Reporte Excel consolidado con 26 calificaciones.
5. Reporte separado de problemas compartidos del proyecto base o de endpoints.

**Conclusión:** el análisis estático es útil para detectar defectos y evaluar buenas prácticas, pero no demuestra por sí solo que una aplicación se instala, que una pantalla funciona o que la API persiste los datos. Mantener pendientes las verificaciones que no se hayan ejecutado permite una evaluación más justa y auditable.
