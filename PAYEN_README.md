# Payen - Insurance Policy Payments (Allen Vargas)

## Scenario
Module Payen (prefix payen_). Implemented following the README (module 16) and the API contract (/api/insurance-payments), as confirmed by the professor. The PDF scenario (medical reimbursements) differs from the README/API (insurance policies).

## Implementation
- PayenApiService: added the missing Retrofit annotations (GET catalog, GET list, POST, PUT, DELETE).
- PayenRequestDto: request body with the 12 fields the API requires (without recordId).
- PayenEntity / PayenModel: aligned with the API fields (policyNumber, insurer, premium, coverage, createdBy).
- PayenRepository: catalog (insurers, minimum coverage and premium) is saved in Room (master_catalogs, prefixed codes). Save and delete go directly to the endpoints and no longer report success when the API fails.
- PayenCrudActivity / activity_payen_crud.xml: README ids, insurer spinner loaded from the catalog, createdBy taken from user_session, validations (required fields, email, premium < coverage, insurer minimums, duplicate policy number).
- payen_strings.xml: new strings file, since strings.xml cannot be modified.

## Errors found and fixed
- App crashed opening the module: lateinit property repository not initialized in PayenViewModel.
- The list was empty and no API calls were made: PayenApiService had no Retrofit annotations.
- The list showed $0.0: the entity and model did not match the API fields.
- Repository save/delete swallowed exceptions and wrote to Room even when the API failed, always returning true.
- The list opened records by ID number, which can repeat; it now uses recordId.

## Findings in forbidden files (not modified)
- ApiClient: HTTP logging at Level.BODY prints the password and token in Logcat. Recommended: use BASIC/NONE outside debug builds.
- AppDatabase: entity changed but the database version was not increased, so the app must be uninstalled to avoid a Room integrity error. Recommended: increase the version.
- strings.xml: payen_title still says "Reembolso Seguro" while the module is about policies.

## Evidence
Verified in the emulator against the API (Logcat filtered by insurance-payments):
- POST /api/insurance-payments -> 201 Created
- PUT /api/insurance-payments/PAYEN-0002 -> 200 OK
- DELETE /api/insurance-payments/PAYEN-0003 -> 200 OK
- GET /api/insurance-payments/catalog -> 200 OK (called every time the list screen opens; catalog stored in Room)

Validations verified in the app:
- Duplicate policy number -> "This policy number already exists."
- Premium greater than coverage -> "Premium must be lower than coverage."

Screenshots are attached in the pull request description.
<img width="672" height="1437" alt="1-list-with-policy-created" src="https://github.com/user-attachments/assets/dce8f531-9567-4f84-bf09-95de6c9b048c" />
<img width="672" height="1461" alt="2-validation-premium-lower-than-coverage" src="https://github.com/user-attachments/assets/42f0efa8-ac02-4951-8c79-c43a5bed5a7e" />
<img width="660" height="1422" alt="3-list-after-delete" src="https://github.com/user-attachments/assets/cd360478-e303-4512-924d-efd25a03e18c" />



