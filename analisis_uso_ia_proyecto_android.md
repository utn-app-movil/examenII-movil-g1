# Análisis del posible uso de inteligencia artificial en proyectos Android

## 1. ¿Puede una IA determinar qué porcentaje de un proyecto Android fue generado con IA?

**No de manera confiable.** Una herramienta de IA puede identificar características del código compatibles con asistencia automatizada, pero no puede determinar con precisión qué porcentaje fue generado por ChatGPT, GitHub Copilot, Gemini u otra herramienta solo mediante el análisis del código fuente.

Por ejemplo, una afirmación como «Este proyecto tiene un 75 % de código generado por IA» sería una estimación sin fundamento verificable si no existe trazabilidad adicional. **No debe emplearse como prueba de autoría ni como motivo automático para descontar puntos.**

## 2. Indicadores que pueden analizarse

| Indicador | ¿Puede analizarse? | ¿Demuestra uso de IA? |
|---|---|---|
| Estilo de programación inconsistente | Sí | No |
| Comentarios excesivamente genéricos | Sí | No |
| Código innecesariamente complejo | Sí | No |
| Patrones arquitectónicos diferentes del proyecto base | Sí | No |
| Métodos o clases sin utilizar | Sí | No |
| Nombres inconsistentes | Sí | No |
| Uso de tecnologías no estudiadas | Sí | No |
| Muchos archivos incorporados en un único commit | Sí | No |
| Historial documentado de asistencia con IA | Sí, si está disponible | Puede acreditar uso declarado |
| Porcentaje exacto de código generado por IA | No, a partir del código solamente | No |

**Advertencia:** Ninguno de estos indicadores, individualmente o en conjunto, demuestra que un estudiante haya utilizado IA.

## 3. Recomendación para los 26 módulos Android

En lugar de intentar inferir un porcentaje de uso de IA, realizar una **evaluación complementaria de autoría y comprensión**, separada de la rúbrica original de 50 puntos.

### A. Análisis del código

Revisar si el estudiante puede explicar:

1. La arquitectura MVVM del módulo.
2. El uso de `MemoryManager` desde el `ViewModel`.
3. La herencia de las entidades respecto a `Identifier`.
4. Las validaciones particulares del escenario.
5. La finalidad de las clases y métodos implementados.
6. Las decisiones de diseño y posibles inconsistencias arquitectónicas.

### B. Historial Git y Pull Request

Examinar:

- Secuencia y contenido de los commits.
- Evolución de las funcionalidades.
- Cambios introducidos para corregir errores.
- Evidencias de debugging.
- Descripción del Pull Request.

**Ejemplo:** incorporar 15 archivos en un único commit puede justificar una revisión de la evolución del trabajo, pero no demuestra que se haya utilizado IA.

### C. Defensa técnica

Solicitar al estudiante que:

1. Explique el funcionamiento de su `ViewModel`.
2. Muestre dónde se almacenan y recuperan los datos.
3. Justifique una validación específica del escenario.
4. Realice una modificación pequeña en tiempo real.
5. Depure un error durante la evaluación.

**Ejemplo para citas médicas (`app_`):**

> Modifique la validación para impedir registrar dos citas con el mismo médico, fecha y hora. Explique qué clases debe modificar y por qué.

La defensa permite observar comprensión y autonomía, **no medir directamente el uso de IA**.

## 4. Índice propuesto de comprensión del proyecto (100 puntos)

| Criterio | Puntos |
|---|---:|
| Explica correctamente la arquitectura del módulo | 20 |
| Comprende el funcionamiento del CRUD | 25 |
| Explica las validaciones implementadas | 20 |
| Puede modificar su código sin asistencia | 25 |
| Demuestra técnicas de debugging | 10 |
| **Total** | **100** |

### Interpretación orientativa

| Puntaje | Nivel de dominio |
|---|---|
| 90–100 | Excelente |
| 75–89 | Bueno |
| 60–74 | Parcial |
| Menos de 60 | Requiere reforzar conocimientos |

Estos rangos son una **propuesta pedagógica**, no una escala validada de detección de IA. Un estudiante puede usar IA y comprender plenamente su solución, o no usarla y presentar dificultades de comprensión.

## 5. ¿Qué porcentaje sí puede calcularse?

Si existe una declaración verificable de las partes asistidas por IA, puede calcularse un **porcentaje declarado de código asistido**:

\[
\text{Porcentaje declarado} = \frac{\text{Líneas declaradas como asistidas por IA}}{\text{Total de líneas evaluadas}} \times 100
\]

**Ejemplo:** si el estudiante declara asistencia de IA en 120 de 600 líneas evaluadas, el porcentaje declarado sería **20 %**.

Este resultado **no representa una detección automática**. Es necesario definir previamente cómo contar líneas modificadas, código parcialmente asistido, archivos compartidos y código generado pero posteriormente reescrito.

## 6. Relación con la rúbrica original de Android

Mantener la calificación académica de **50 puntos**:

| Criterio | Puntos |
|---|---:|
| Ejecución del proyecto | 15 |
| Funcionalidad CRUD y requerimientos | 25 |
| Buenas prácticas de programación | 10 |
| **Total** | **50** |

Añadir al informe una sección **independiente**, sin deducciones automáticas por presunto uso de IA:

### Análisis de autoría y comprensión

- **Inconsistencias detectadas:** archivo, línea y explicación.
- **Evolución del código:** historial Git disponible.
- **Evidencias de desarrollo:** commits, debugging y Pull Request.
- **Preguntas de defensa:** entre 3 y 5 preguntas específicas sobre el código del estudiante.
- **Ejercicio práctico:** una modificación pequeña de la funcionalidad.
- **Resultado de comprensión:** basado en respuestas y ejecución del ejercicio.

## 7. Formato recomendado para el informe individual

**Estudiante:**  
**Módulo y prefijo:**  
**Branch / commit:**  
**Fecha de revisión:**

### 7.1. Observaciones técnicas

| Hallazgo | Archivo / línea | Evidencia | Explicación alternativa | Pregunta para defensa |
|---|---|---|---|---|
| | | | | |

### 7.2. Evidencia de proceso

- Commits revisados:
- Evidencias de debugging:
- Descripción del PR:
- Declaración voluntaria o exigida institucionalmente sobre herramientas de IA, si aplica:

### 7.3. Defensa técnica

| Criterio | Máximo | Obtenido | Evidencia |
|---|---:|---:|---|
| Arquitectura | 20 | | |
| CRUD | 25 | | |
| Validaciones | 20 | | |
| Modificación autónoma | 25 | | |
| Debugging | 10 | | |
| **Total comprensión** | **100** | | |

### 7.4. Conclusión

- **Porcentaje de uso de IA detectado:** No determinable de forma confiable a partir del código.
- **Porcentaje declarado:** Indicar únicamente si existe información suficiente.
- **Nivel de comprensión demostrado:** Según defensa técnica.
- **Calificación original del proyecto:** Según rúbrica independiente de 50 puntos.
- **Acciones de seguimiento:** Preguntas, revisión de commits o ejercicio práctico, según hallazgos.

## 8. Prompt para utilizar con una IA revisora

> Analiza el módulo Android asignado a este estudiante y revisa su código, arquitectura MVVM, uso de `MemoryManager`, herencia de `Identifier`, validaciones, historial Git y evidencias del Pull Request. Identifica inconsistencias técnicas con referencias concretas a archivos y líneas, pero **no afirmes que tales patrones demuestran generación por IA ni estimes un porcentaje de uso de IA sin trazabilidad verificable**. Distingue observaciones, hechos comprobados y explicaciones alternativas. Genera entre 3 y 5 preguntas de defensa específicas del módulo y una modificación práctica de alcance reducido. Evalúa la comprensión con la rúbrica complementaria de 100 puntos únicamente después de disponer de respuestas o evidencias de la defensa. Mantén separada la calificación original de 50 puntos y no apliques deducciones automáticas por sospechas de asistencia de IA.

## 9. Recomendación final

**No utilizar detectores de código generado por IA para descontar puntos por sí solos.** Utilizar la IA para encontrar defectos verificables, formular preguntas individuales y diseñar pruebas que permitan comprobar la comprensión y la capacidad de programación del estudiante.

Este enfoque produce evidencia académica más sólida y evita confundir un estilo de código con una prueba de autoría.
