# Mario Espinoza - Recruitment

- Course: ITI-623 Mobile Device Programming I
- Exam II — Scenario 10
- Branch: `mario` (based on `development`)
- Pull request title: `MarioEspinoza-Recruitment`

## Implementation

- Recruitment CRUD uses the REST API directly through Retrofit. The server-generated `recordId` identifies each application.
- Request and response DTOs map the API JSON to the domain model.
- The repository obtains the session from Room and refreshes vacancy and academic degree catalogs. Both categories are stored in the existing `master_catalogs` table using the catalog DAO. The form reads the local catalogs.
- Province, canton and district are combined into the API address field.
- Input checks cover identification, name, phone, email, experience, degree and vacancy. The implementation includes a person/vacancy duplicate check; its runtime rejection is not independently evidenced here.
- Delete requires confirmation. API errors are reported instead of returning false success.

## Debugging findings and solutions

| Finding from source inspection | Solution |
| --- | --- |
| ViewModel used an uninitialized repository when exposing its flow. | Initialize the repository before exposing the flow. |
| API service lacked HTTP annotations. | Define the Retrofit operations. |
| Entity property names differed from the API JSON. | Map separate request and response DTOs. |
| Local writes could report success after an API error. | Use direct REST CRUD and check the response. |
| List used the person's ID to open records. | Use the server-generated recordId. |
| Catalog integration was incomplete. | Store vacancies and degrees and read them from Room. |
| Shared database schema is protected. | Reuse the existing catalog DAO and entity. |
| Factory constructed the old repository. | Change only getRecruRepository. |

The initial build attempt in a separate environment failed to download Gradle. The subsequent local Android Studio build succeeded and the application ran on the emulator. The following captures show the local build and breakpoints in `RecruRepository.fetchCatalog`, including catalog retrieval and persistence. These are runtime inspection evidence; the findings above are from source inspection, not invented runtime exceptions.

![Successful local build](docs/recruitment/build.png)

![Repository breakpoints](docs/recruitment/breakpoints.png)

![Catalog debugger](docs/recruitment/debug-catalog.png)

![Debugger at repository return](docs/recruitment/debug-return.png)

## Emulator evidence

Frames extracted from the submitted screen recording `20261212-0010-46.3131835.mp4`. Personal data is masked in the evidence images.

| Form (00:00) | Saved list (00:05) |
| --- | --- |
| ![Recruitment form](docs/recruitment/form.png) | ![Saved list and success message](docs/recruitment/saved-list.png) |

| Edit form (00:50) | Delete confirmation (01:00) |
| --- | --- |
| ![Edit form](docs/recruitment/edit-form.png) | ![Delete confirmation](docs/recruitment/delete-confirm.png) |

| List after deletion sequence (02:15) | List after reopening (03:05) |
| --- | --- |
| ![List](docs/recruitment/list-after.png) | ![Reopened list](docs/recruitment/list-reopened.png) |

## Room verification

Database Inspector was used to run the following query on `examen_database`:

```sql
SELECT *
FROM master_catalogs
WHERE code LIKE 'RECRU_%';
```

Result: 12 rows, including six `RECRU_DEGREES` and six `RECRU_VACANCIES` entries. The table contains code, category, description and numericValue.

![Room catalog query](docs/recruitment/room.png)

## REST API verification

Network Inspector recorded successful JSON responses from the catalog and recruitment endpoints.

![Network overview](docs/recruitment/network.png)

| Operation | Method | Endpoint | HTTP status | Observed time |
| --- | --- | --- | --- | --- |
| Read | GET | /api/recruitment | 200 | 170 ms |
| Create | POST | /api/recruitment | 201 | 127 ms |
| Update | PUT | /api/recruitment/RECRU-0003 | 200 | 112 ms |
| Delete | DELETE | /api/recruitment/RECRU-0003 | 200 | 114 ms |

### GET — Read

![GET response](docs/recruitment/get.png)

### POST — Create

![POST response](docs/recruitment/post.png)

### PUT — Update

The response showed experience updated to six years before personal data was masked.

![PUT response](docs/recruitment/put.png)

### DELETE — Remove

The server returned HTTP 200. The subsequent list request returned HTTP 200 with a smaller response. The student confirmed that the deleted candidate disappeared from the application list.

![DELETE response](docs/recruitment/delete.png)

## PDF versus README / Swagger

The exam PDF requires company, multiple role categories, salary expectation and a user-entered registration date. The documented REST contract instead accepts one position, academic degree, experience, status and address. The server generates createdAt. The implementation uses the documented person/position uniqueness rule instead of company uniqueness.

Company, multiple role categories, salary and company-based uniqueness are not implemented as persisted API fields. A backend change would be required to support those fields and rules. Registration time is assigned by the server, not entered by the user. No unsupported fields are presented as successfully persisted.

Swagger: https://examen2-api-movil-asa8hud6ghfddvfv.eastus-01.azurewebsites.net/swagger/

## Protected files and Git checks

The supplied `git status` and `git diff --name-only` show no changes to Manifest, MainActivity, login, strings.xml, menus, utilities, IBaseViewModel, IRepository, Person, Country, Identifier, AppDatabase, ApiClient, ApiResponse, AuthApiService, Territory or UserSession. New labels are isolated in `recru_labels.xml`.

The full factory diff shows that only `getRecruRepository` changed: it now receives the catalog DAO, session DAO and recruitment API service. `git diff --check` returned no output.

## Verification summary

| Check | Result |
| --- | --- |
| Local build and emulator execution | Passed |
| REST GET, POST, PUT, DELETE | Passed |
| Room catalog storage | Passed |
| Delete confirmation and list refresh | Observed / student confirmed |
| Duplicate rejection | No specific runtime evidence supplied |
| PDF-only fields unsupported by API | Documented limitation |
| Protected files and whitespace check | Passed based on supplied Git output |
| Commit, push and pull request | Pending |
