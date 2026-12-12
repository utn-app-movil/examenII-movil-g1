# Exam II — Vaccination Control

**Student:** Carlos Aguirre Trejos  
**University:** Universidad Técnica Nacional (UTN)  
**Course:** ITI-623 — Programación Dispositivos Móviles I  
**Scenario:** Vaccination Control (Vac)  
**Branch:** `carlos`  
**Target branch:** `development`

## 1. Implementation

The vaccination module was adapted to consume the Exam II REST API while preserving the existing Android project architecture. The implementation uses Kotlin, MVVM, Repository, Retrofit, Gson and Room.

- List and retrieve vaccination records directly from the REST API.
- Create, update and delete records using the corresponding HTTP operations.
- Use the API-generated `recordId` for individual record operations.
- Synchronize vaccine names, total doses and booster intervals with Room when entering the list and CRUD screens.
- Load the vaccination form catalog from Room and validate applied doses against the selected vaccine's total doses.
- Suggest the next booster date using the interval received from the API.
- Validate required fields, identification, email, phone, applied doses and next booster date.
- Handle duplicate patient/vaccine combinations using the server response and display its message to the user.
- Obtain `createdBy` from the authenticated user session for POST and PUT operations.
- Confirm deletion and refresh the remote list after successful operations.

### Data flow

```text
VacListActivity / VacCrudActivity
              |
         VacViewModel
              |
         VacRepository
          /         \\
   Retrofit        Room
   REST API       master_catalogs
```

Room is used for the session and catalog data. Vaccination record operations are performed directly against the REST API, following the written project specification.

## 2. Modified source files

All six modified Kotlin files belong to the assigned vaccination module.

| File | Responsibility |
| --- | --- |
| `VacCrudActivity.kt` | Form, validation, error handling and CRUD actions. |
| `VacListActivity.kt` | Remote listing, search and record selection. |
| `data/local/VacEntity.kt` | JSON mapping for `patientName` and `appliedDoses`. |
| `data/remote/VacApiService.kt` | Retrofit HTTP endpoints and request DTO. |
| `data/repository/VacRepository.kt` | Remote operations, response validation and catalog synchronization. |
| `viewmodel/VacViewModel.kt` | Repository integration, catalog access and session-based audit data. |

No shared classes, XML layouts, manifest, menus, string resources or Gradle dependencies were modified in the reviewed source changes.

## 3. REST API endpoints

Swagger: <https://examen2-api-movil-asa8hud6ghfddvfv.eastus-01.azurewebsites.net/swagger/>

| Method | Endpoint | Expected success |
| --- | --- | --- |
| GET | `/api/vaccinations/catalog` | 200 — `CATALOG_FOUND` |
| GET | `/api/vaccinations` | 200 — `RECORDS_FOUND` |
| GET | `/api/vaccinations/{recordId}` | 200 — `RECORD_FOUND` |
| POST | `/api/vaccinations` | 201 — `RECORD_CREATED` |
| PUT | `/api/vaccinations/{recordId}` | 200 — `RECORD_UPDATED` |
| DELETE | `/api/vaccinations/{recordId}` | 200 — `RECORD_DELETED` |

A duplicate patient/vaccine combination is rejected with HTTP 409 and `VACCINE_ALREADY_REGISTERED`. A patient may have records for different vaccines.

## 4. Debugging and corrections

| Problem | Cause and correction |
| --- | --- |
| Missing HTTP annotations | Added the Retrofit annotations for the vaccination endpoints. |
| HTTP 404 on the vaccination list | Logcat identified the misspelled route `api/vacinnations`. Corrected it to `api/vaccinations` and verified HTTP 200. |
| Repository constructor compilation error | A constructor change was incompatible with `RepositoryFactory`. Restored its original three-argument signature without modifying the shared factory. |
| Uninitialized repository in the ViewModel | Initialized it using the existing `RepositoryFactory`. |
| Incorrect JSON mapping | The API uses `patientName` and `appliedDoses`. Added Gson `@SerializedName` annotations to `VacEntity`, preserving its existing Room schema. |
| False successful write results | Replaced unconditional success returns with checks of the HTTP status, expected `responseCode` and response data. |
| Hardcoded vaccination data | Replaced fixed vaccine options, doses and booster values with data loaded from the API and Room. Removed the fixed manufacturer and batch values from the form submission. |
| Incorrect identifier for updates and deletes | Used the API-generated `recordId` instead of the patient's identification number. |

### Sanitized Logcat results

The following summarizes observed HTTP results without authentication tokens, cookies or patient information.

```text
GET    /api/vaccinations/catalog   200 OK
GET    /api/vaccinations           200 OK
POST   /api/vaccinations           201 Created
GET    /api/vaccinations/VAC-0002  200 OK
PUT    /api/vaccinations/VAC-0002  200 OK
DELETE /api/vaccinations/VAC-0002  200 OK
GET    /api/vaccinations           200 OK
POST   /api/vaccinations           409 Conflict
VacRepository: Request failed: 409 VACCINE_ALREADY_REGISTERED
```

The create, read, update and delete requests succeeded. The duplicate validation was also confirmed through the API response and the message displayed in the application.

## 5. Room verification

The existing `master_catalogs` table stores vaccination catalog entries under the categories `VAC_CATALOG` and `VAC_BOOSTER_INTERVAL` using the existing DAO and `@Upsert` operation.

The following read-only query was executed using Android Studio Database Inspector:

```sql
SELECT code, category, description, numericValue
FROM master_catalogs
WHERE category IN ('VAC_CATALOG', 'VAC_BOOSTER_INTERVAL');
```

The query returned 12 rows: six vaccine catalog entries and six booster interval entries. The dose totals and interval values matched the Swagger catalog.

## 6. Functional test results

| Test | Observed result |
| --- | --- |
| Build and emulator installation | Successful. |
| Remote list and individual record retrieval | HTTP 200. |
| Record creation | HTTP 201; test record displayed in the list. |
| Record update | HTTP 200; record retrieved again. |
| Deletion confirmation and deletion | Confirmation dialog displayed; HTTP 200; test record removed from the list. |
| Duplicate patient/vaccine combination | HTTP 409; server message displayed in the form. |
| Required fields | Empty required fields rejected in the form. |
| Applied doses above the catalog limit | Rejected in the form. |
| Past next booster date for a new incomplete scheme | Rejected in the form. |
| Catalog persistence | 12 rows verified in Room. |
| Audit data | Authenticated `createdBy` included in accepted write requests. |

## 7. Evidence

The screenshots below document the emulator execution, debugging, validations and local catalog storage. Personal information and authentication secrets must be redacted before publishing.

### Retrofit route debugging

![Retrofit debugging](evidence/01-retrofit-debugging.webp)

### Remote list and successful record creation

![Remote vaccination list](evidence/02-record-created.webp)

### Required field validation

![Required field validation](evidence/03-required-field.webp)

### Dose limit validation

![Dose limit validation](evidence/04-dose-limit.webp)

### Duplicate record validation

![Duplicate record rejected](evidence/05-duplicate.webp)

### Next booster date validation

![Past booster date rejected](evidence/06-invalid-date.webp)

### Deletion confirmation and result

![Deletion confirmation](evidence/07-delete-confirmation.webp)

![Successful deletion](evidence/08-delete-success.webp)

### Room catalog persistence

![Room Database Inspector](evidence/09-room-catalogs.webp)

## 8. Observations and limitations

- **Specification discrepancy:** the exam PDF requests a vaccination location and a non-future application date/time. The REST contract instead documents applied doses and a next booster date that must be in the future when required and newly set or changed. The implemented form follows the REST contract; the API does not document location or application date/time fields. Those original PDF requirements are not fully implemented.
- **Room structure:** the two catalog categories reuse the existing `master_catalogs` table instead of separate physical tables named `tbl_catalogo_vacunas` and `tbl_intervalo_refuerzo`. This avoids modifying the restricted `AppDatabase` and shared schema. The general Swagger description also mentions local record caching, whereas the written specification limits Room to catalogs and session data; the implementation follows the latter.
- **Layout identifiers and strings:** the original XML layouts were preserved by choice. Existing identifiers therefore do not fully comply with the requested `vac_` prefix, and new field labels and validation messages are defined in Kotlin rather than new string resources. The assigned layouts are permitted to be modified under the exam rules, but were intentionally kept unchanged.
- **Sensitive HTTP logging:** the original shared network configuration exposes authorization headers and personal information in Logcat. It was not modified because `ApiClient` is restricted. A recommended production fix is to redact authorization headers and avoid logging sensitive bodies in release builds.
- **Shared Room warnings:** the base build reports missing indexes on territorial foreign keys and a deprecated destructive migration configuration. These belong to restricted components and were not changed. A future correction should add appropriate foreign-key indexes and use explicit, non-destructive migrations.

## 9. Build verification

From the repository root on Windows:

```powershell
.\gradlew.bat assembleDebug
```

Result observed: `BUILD SUCCESSFUL`.

The final source review on branch `carlos` reported six modified Kotlin files, all within the vaccination module, and `git diff --check` reported no whitespace errors.
