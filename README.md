# Especificación del Proyecto: Examen II - Arquitectura REST API + Room DB

Este documento especifica los requerimientos de arquitectura, login, sincronización de catálogos locales y la guía detallada de requerimientos funcionales, reglas de negocio y estructuras JSON para los 27 módulos del **Examen II**.

---

## 🏛️ 1. Arquitectura y Funcionamiento General

El proyecto utiliza el **Patrón Repository (Single Source of Truth / Offline-First)** para combinar la persistencia local con una API REST remota.

```mermaid
graph TD
    UI[Activity / ListActivity & CrudActivity] <--> VM[ViewModel]
    VM <--> Repo[Repository]
    Repo <--> DB[(Room Database / DAO)]
    Repo <--> API[Retrofit REST API Services]
```

### Principios de Operación:
1. **Inicio de Sesión y Sesión de Usuario**: Al autenticarse el usuario en la pantalla de Logueo (`LoginActivity`), la API REST retorna el token de autenticación y los datos del perfil de usuario, los cuales **se almacenan en la base de datos local de Room (`user_session`)**.
2. **Carga Automática de Catálogos por Actividad (On-Demand)**: 
   > ⚠️ **REQUERIMIENTO OBLIGATORIO**: **Al iniciar la pantalla de cada actividad** (ya sea `ListActivity` o `CrudActivity`), la aplicación **DEBE realizar una llamada a la API REST** para obtener la información actualizada del catálogo maestro correspondiente a dicha actividad (tomando como referencia la matriz de la **Sección 3**). 
   > 
   > Los datos de catálogo recibidos de la API REST se guardan/actualizan en las tablas de **Room** (`@Upsert`), y la interfaz de usuario (Spinners/DropdownLists, CheckBoxes, AutoComplete) lee y utiliza esta información exclusivamente para el despliegue de datos en el layout.
3. **Listado de Registros (`ListActivity`)**:
   - La funcionalidad de listado opera **directamente con la API REST** consumiendo su respectivo endpoint (`GET /api/{modulo}`) para obtener y mostrar los datos en la interfaz.
4. **Mantenimiento CRUD (`CrudActivity`)**:
   - Las operaciones de creación (`POST`), edición (`PUT`) y eliminación (`DELETE`) se ejecutan **directamente contra los endpoints de la API REST**.
5. **Uso de la Base de Datos Local (Room)**:
   - El uso de la base de datos de Room está destinado **únicamente** a:
     - Guardar la sesión del usuario logueado (`user_session`).
     - Guardar los catálogos de cada actividad para que la activity los utilice en el despliegue de datos en su layout.
6. **Auditoría de Sesión**:
   - En **todas las actividades**, cuando se ejecute un registro (`POST`) o una actualización (`PUT`), la aplicación **DEBE incluir en el cuerpo del JSON enviado a los endpoints el identificador del usuario logueado** (`createdBy`), obtenido de la sesión activa almacenada en Room (`user_session`).

---

## 🔑 2. Especificación de la Pantalla de Logueo (`LoginActivity`)

### Requerimientos Funcionales:
- Formulario de entrada con campos de **Usuario / Correo** y **Contraseña**.
- Validación de campos requeridos antes de enviar la petición.
- Consumo del servicio de autenticación REST API (`POST /api/auth/login`).
- Guardado exclusivo del perfil del usuario logueado en la tabla `user_session` de Room.

### Endpoint API REST:
- **POST** `/api/auth/login`

### Datos Esperados (Petición - Request):
```json
{
  "username": "estudiante@utn.ac.cr",
  "password": "Password123!"
}
```

### Datos Esperados (Respuesta Exitosa - Response 200 OK):
> 📌 *Nota: El login no devuelve ningún catálogo. La descarga de catálogos se realiza individualmente al ingresar a la pantalla de cada actividad.*

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "USR-001",
    "name": "Juan Pérez",
    "email": "estudiante@utn.ac.cr",
    "role": "ADMIN"
  }
}
```

### Persistencia Local en Room al Iniciar Sesión:
- **Tabla `user_session`**: Almacena `token`, `userId`, `name`, `email` y `role`.

---

## 💵 2.1. Especificación del Catálogo de Tipo de Cambio / Monedas

Para módulos que realizan conversiones financieras o cobros en diferentes monedas (ej: Cambio de Divisas `Exch`, Productos `Prod`, Alquileres `Rent`, Envíos `Ship`, Planilla `Pay`), la actividad solicita las tasas de cambio oficial al ingresar a su pantalla.

### Endpoint API REST dedicado (sincronización periódica):
- **GET** `/api/currencies/rates`

### Estructura de Tabla en Room:
```kotlin
@Entity(tableName = "tbl_tasas_cambio")
data class CurrencyRateEntity(
    @PrimaryKey val code: String, // ej: "CRC", "USD", "EUR"
    val name: String,             // ej: "Dólar Estadounidense"
    val rate: Double              // Tasa oficial de cambio respecto a la moneda base (CRC)
)
```

---

## 🗺️ 2.2. Especificación del Catálogo Territorial (Provincias, Cantones y Distritos)

Para las actividades que gestionen direcciones y ubicaciones geográficas en su layout (`Cli`, `Rent`, `Eve`, `Wat`), la actividad solicita su catálogo territorial al ingresar a su pantalla.

### Endpoint API REST dedicado:
- **GET** `/api/territory/hierarchy`

### Estructura de Tablas en Room:
```kotlin
@Entity(tableName = "tbl_provincias")
data class ProvinceEntity(
    @PrimaryKey val id: String,
    val name: String
)

@Entity(
    tableName = "tbl_cantones",
    foreignKeys = [
        ForeignKey(
            entity = ProvinceEntity::class,
            parentColumns = ["id"],
            childColumns = ["provinceId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CantonEntity(
    @PrimaryKey val id: String,
    val provinceId: String,
    val name: String
)

@Entity(
    tableName = "tbl_distritos",
    foreignKeys = [
        ForeignKey(
            entity = CantonEntity::class,
            parentColumns = ["id"],
            childColumns = ["cantonId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DistrictEntity(
    @PrimaryKey val id: String,
    val cantonId: String,
    val name: String
)
```

### ⚠️ REQUERIMIENTO DE INTERFAZ: Selección Territorial mediante DropdownLists / Spinners en Cascadas
En las actividades con ubicación territorial (`Cli`, `Rent`, `Eve`, `Wat`), la provincia, el cantón y el distrito **SE SELECCIONAN MEDIANTE 3 DROPDOWNLISTS / SPINNERS EN CASCADA**:

1. **DropdownList / Spinner Provincias (`spnProvince`)**: Carga provincias desde Room (`tbl_provincias`).
2. **DropdownList / Spinner Cantones (`spnCanton`)**: Al cambiar provincia, filtra cantones en Room (`tbl_cantones`).
3. **DropdownList / Spinner Distritos (`spnDistrict`)**: Al cambiar cantón, filtra distritos en Room (`tbl_distritos`).

---

## 📊 3. Cuadro de Catálogos Maestros a Guardar en Room por Activity

> 📌 **Flujo de Ejecución por Activity**: 
> Al abrir cualquier Activity (`onCreate` / `onResume`), se ejecuta la petición HTTP `GET` al endpoint del catálogo específico del módulo. El Repository guarda la respuesta en Room (`@Upsert`) y los DropdownLists/Spinners/CheckBoxes de la UI leen la información desde la base de datos local de Room.

| # | Módulo / Activity | Catálogos Maestros en Room (`@Entity`) | Endpoint REST API del Catálogo | Uso Práctico en la Activity |
|---|---|---|---|---|
| 1 | **`App`** (Citas) | `tbl_especialidades`, `tbl_doctores` | `GET /api/appointments/catalog` | Llenar DropdownList de especialidades y seleccionar médico. |
| 2 | **`Bid`** (Subastas) | `tbl_articulos`, `tbl_incremento_minimo` | `GET /api/bids/catalog` | Cargar DropdownList de artículos y validar monto de oferta. |
| 3 | **`Cli`** (Clientes) | `tbl_provincias`, `tbl_cantones`, `tbl_distritos`, `tbl_servicios` | `GET /api/clients/catalog` | **DropdownLists en cascada (`spnProvince`, `spnCanton`, `spnDistrict`)** y CheckBoxes de servicios. |
| 4 | **`Dash`** (Dashboard) | `tbl_tipos_aporte`, `tbl_ano_fiscal` | `GET /api/dashboard/catalog` | Cargar DropdownList de tipo de aporte y validar año fiscal activo. |
| 5 | **`Ens`** (Pólizas / Seguros) | `tbl_empresas_aseguradoras`, `tbl_tipos_seguro` | `GET /api/lab-tests/catalog` | Seleccionar empresa aseguradora y tipo de seguro en DropdownLists. |
| 6 | **`Eve`** (Eventos) | `tbl_provincias`, `tbl_cantones`, `tbl_distritos`, `tbl_sedes_eventos` | `GET /api/events/catalog` | **DropdownLists en cascada (`spnProvince`, `spnCanton`, `spnDistrict`)** y tipo de evento. |
| 7 | **`Exch`** (Cambio Divisas) | `tbl_tasas_cambio`, `tbl_monedas`, `tbl_bancos` | `GET /api/exchanges/catalog` | DropdownLists de moneda y banco; calcula monto usando la tasa oficial de Room. |
| 8 | **`Fli`** (Vuelos) | `tbl_aeropuertos`, `tbl_aerolineas` | `GET /api/flights/catalog` | DropdownLists de origen/destino y aerolínea. |
| 9 | **`Inv`** (Inventario Bodega) | `tbl_proveedores` | `GET /api/inventory/catalog` | Llenar DropdownList de proveedores. |
| 10 | **`Lib`** (Reserva Libros) | `tbl_sedes_biblioteca` | `GET /api/books/catalog` | DropdownList o campo de sede/sucursal de biblioteca. |
| 11 | **`Lic`** (Licencias) | `tbl_tipos_licencia`, `tbl_vigencia_anos` | `GET /api/licenses/catalog` | **Múltiples tipos de licencias seleccionables (`licenseTypes`: ["A1", "B1", "C2"])**. |
| 12 | **`Mark`** (Marketing) | `tbl_canales_difusion`, `tbl_limites_presupuesto` | `GET /api/campaigns/catalog` | DropdownList de canales y validar límite presupuestario. |
| 13 | **`Med`** (Medicamentos) | `tbl_farmacos` | `GET /api/prescriptions/catalog` | **Múltiples medicamentos seleccionables por paciente (`medications`: ["Amoxicilina", "Ibuprofeno"])**. |
| 14 | **`Notif`** (Notificaciones) | `tbl_prioridades` | `GET /api/notifications/catalog` | DropdownList de nivel de prioridad (Baja/Media/Alta). |
| 15 | **`Pay`** (Planilla) | `tbl_puestos`, `tbl_porcentajes_ley` | `GET /api/payroll/catalog` | DropdownList de puesto y calcular deducciones de ley. |
| 16 | **`Payen`** (Seguros) | `tbl_aseguradoras`, `tbl_coberturas_base` | `GET /api/insurance-payments/catalog` | DropdownList de aseguradoras y validar prima contra la cobertura base. |
| 17 | **`Pha`** (Venta Farmacia) | `tbl_catalogos_medicamentos` | `GET /api/pharmacy-stock/catalog` | CheckBoxes/Lista de tipos de medicamento (Crema, Pastillas, Jarabe). |
| 18 | **`Prod`** (Orden Productos) | `tbl_empresas_destino` | `GET /api/products/catalog` | DropdownList de empresas destino y selección de productos (A, B, C). |
| 19 | **`Recru`** (Reclutamiento) | `tbl_vacantes`, `tbl_grados_academicos` | `GET /api/recruitment/catalog` | DropdownLists de puestos vacantes y grado académico exigido. |
| 20 | **`Recy`** (Reciclaje) | `tbl_materiales_reciclables`, `tbl_puntos_kg` | `GET /api/recycling/catalog` | DropdownList de material y cálculo de puntos por Kilogramo. |
| 21 | **`Rent`** (Alquileres) | `tbl_provincias`, `tbl_cantones`, `tbl_distritos`, `tbl_propiedades` | `GET /api/rentals/catalog` | **DropdownLists en cascada (`spnProvince`, `spnCanton`, `spnDistrict`)** e inmuebles. |
| 22 | **`Ship`** (Envíos Contenedor) | `tbl_tipos_contenedor`, `tbl_productos_transporte` | `GET /api/shipments/catalog` | DropdownLists de tipo de contenedor y producto de transporte. |
| 23 | **`Sin`** (Sinpe Móvil) | `tbl_bancos`, `tbl_limites_sinpe` | `GET /api/sinpe-transactions/catalog` | DropdownList de entidad bancaria y validación de límite diario. |
| 24 | **`Train`** (Capacitaciones)| `tbl_cursos`, `tbl_nota_minima` | `GET /api/trainings/catalog` | DropdownList de cursos y validación de nota mínima de aprobación. |
| 25 | **`Vac`** (Vacunas) | `tbl_catalogo_vacunas`, `tbl_intervalo_refuerzo` | `GET /api/vaccinations/catalog` | DropdownList de dosis requeridas y fecha de próximo refuerzo. |
| 26 | **`Veh`** (Carga Vehicular) | `tbl_marcas`, `tbl_tipos_vehiculo` | `GET /api/vehicles/catalog` | DropdownLists de marcas de autos y tipo de vehículo eléctrico. |
| 27 | **`Wat`** (Lecturas Agua) | `tbl_provincias`, `tbl_cantones`, `tbl_distritos`, `tbl_tarifa_m3` | `GET /api/water-readings/catalog` | **DropdownLists en cascada (`spnProvince`, `spnCanton`, `spnDistrict`)** y cálculo de $m^3$. |

---

## 📋 4. Requerimientos, Reglas de Negocio y Estructura Detallada de Atributos por Módulo

---

### 1. Módulo: Citas Médicas (`AppCrudActivity` / `AppListActivity`)
* **Layout Referencia**: `activity_app_crud.xml`
* **Dominio**: Registro de Cita Médica de un Paciente.
* **Atributos de la Persona (Paciente)**:
  - `id` (String): Cédula / Identificación del paciente (`txtId`).
  - `name` (String): Nombre del paciente (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección del paciente (`txtAddress`).
* **Atributos Específicos de la Cita**:
  - `doctorName` (String): Nombre del médico asignado (`txtDoctor`).
  - `specialty` (String): Especialidad médica seleccionada en DropdownList (`spnSpecialty`).
  - `appointmentDateTime` (String): Fecha y hora en formato `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): ID del usuario logueado.
* **Reglas de Negocio**:
  - Consulta `GET /api/appointments/catalog` para poblar `spnSpecialty` desde Room.
  - `appointmentDateTime` debe ser posterior a la fecha y hora actual (`isAfter(now)`).
* **Endpoints REST API**:
  - `GET /api/appointments/catalog`
  - `GET /api/appointments` | `POST /api/appointments` | `PUT /api/appointments/{id}` | `DELETE /api/appointments/{id}`
* **JSON Esperado**:
```json
{
  "id": "101110222",
  "name": "Carlos",
  "firstName": "Ruiz",
  "lastName": "Mora",
  "phone": "88881122",
  "email": "carlos@gmail.com",
  "address": "San José, Central",
  "doctorName": "Dra. Ana López",
  "specialty": "Pediatría",
  "appointmentDateTime": "2025-04-15 10:30",
  "createdBy": "USR-001"
}
```

---

### 2. Módulo: Subastas / Ofertas (`BidCrudActivity` / `BidListActivity`)
* **Layout Referencia**: `activity_bid_crud.xml`
* **Dominio**: Oferta Económica presentada por un Oferente.
* **Atributos de la Persona (Oferente)**:
  - `id` (String): Cédula / Identificación del oferente (`txtId`).
  - `name` (String): Nombre del oferente (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos Específicos de la Oferta**:
  - `articleCode` (String): Código del artículo seleccionado en DropdownList (`spnArticleCode`).
  - `description` (String): Descripción u observaciones (`txtDescription`).
  - `bidAmount` (Double): Monto económico ofertado (`txtBidAmount`).
  - `awarded` (Boolean): Estado de adjudicación (`chkAwarded`).
  - `bidDateTime` (String): Fecha y hora de la oferta `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - Consulta `GET /api/bids/catalog` para poblar `spnArticleCode` desde Room.
  - `bidAmount` debe ser mayor que la oferta previa máxima registrada para ese artículo.
* **Endpoints REST API**:
  - `GET /api/bids/catalog`
  - `GET /api/bids` | `POST /api/bids` | `PUT /api/bids/{id}` | `DELETE /api/bids/{id}`
* **JSON Esperado**:
```json
{
  "id": "202220333",
  "name": "María",
  "firstName": "Fernández",
  "lastName": "Soto",
  "phone": "87654321",
  "email": "maria@gmail.com",
  "address": "Cartago, Paraíso",
  "articleCode": "ART-002",
  "description": "Oferta por consola retro",
  "bidAmount": 150000.00,
  "awarded": false,
  "bidDateTime": "2025-03-20 14:00",
  "createdBy": "USR-001"
}
```

---

### 3. Módulo: Clientes Empresa (`CliCrudActivity` / `CliListActivity`)
* **Layout Referencia**: `activity_cli_crud.xml`
* **Dominio**: Ficha de Cliente Corporativo y Persona Contacto.
* **Atributos de la Persona (Contacto Corporativo)**:
  - `id` (String): Cédula / ID de la persona contacto (`txtId`).
  - `name` (String): Nombre del contacto (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección detallada (`txtAddress`).
* **Atributos de la Empresa / Servicio**:
  - `companyName` (String): Razón social (`txtCompanyName`).
  - `corporateId` (String): Cédula jurídica de 10 dígitos (`txtCorporateId`).
  - `province` (String): Provincia en DropdownList (`spnProvince`).
  - `canton` (String): Cantón en DropdownList (`spnCanton`).
  - `district` (String): Distrito en DropdownList (`spnDistrict`).
  - `services` (List<String>): Servicios contratados (`chkConsulting`, `chkSupport`, `chkDev`, `chkMaint`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - Provincias, cantones y distritos en 3 DropdownLists en cascada desde Room.
  - Debe seleccionar al menos un servicio.
* **Endpoints REST API**:
  - `GET /api/clients/catalog`
  - `GET /api/clients` | `POST /api/clients` | `PUT /api/clients/{id}` | `DELETE /api/clients/{id}`
* **JSON Esperado**:
```json
{
  "id": "303330444",
  "name": "Juan",
  "firstName": "Pérez",
  "lastName": "Gómez",
  "phone": "22334455",
  "email": "contacto@techcr.com",
  "address": "De la iglesia 100m norte",
  "companyName": "Tech Solutions CR",
  "corporateId": "3101123456",
  "province": "San José",
  "canton": "Escazú",
  "district": "San Rafael",
  "services": ["Desarrollo", "Soporte"],
  "createdBy": "USR-001"
}
```

---

### 4. Módulo: Dashboard de Contribuciones (`DashCrudActivity` / `DashListActivity`)
* **Layout Referencia**: `activity_dash_crud.xml`
* **Dominio**: Aportes Financieros de un Contribuyente.
* **Atributos de la Persona (Contribuyente)**:
  - `id` (String): Cédula / ID (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Aporte**:
  - `contributionsTotal` (Double): Monto acumulado de contribuciones (`txtContributionsTotal`).
  - `month` (Int): Mes del aporte (1-12) (`txtMonth`).
  - `year` (Int): Año fiscal (`txtYear`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `month` entre 1 y 12. `year` debe coincidir con el año fiscal activo en Room.
* **Endpoints REST API**:
  - `GET /api/dashboard/catalog`
  - `GET /api/dashboard` | `POST /api/dashboard` | `PUT /api/dashboard/{id}` | `DELETE /api/dashboard/{id}`
* **JSON Esperado**:
```json
{
  "id": "404440555",
  "name": "Laura",
  "firstName": "Gómez",
  "lastName": "Araya",
  "phone": "88776655",
  "email": "laura@gmail.com",
  "address": "Heredia, Belén",
  "contributionsTotal": 450000.00,
  "month": 3,
  "year": 2025,
  "createdBy": "USR-001"
}
```

---

### 5. Módulo: Pólizas y Seguros (`EnsCrudActivity` / `EnsListActivity`)
* **Layout Referencia**: `activity_ens_crud.xml`
* **Dominio**: Contrato de Póliza de Seguro de un Titular.
* **Atributos de la Persona (Asegurado Titular)**:
  - `id` (String): Cédula del asegurado (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Póliza**:
  - `policyNum` (String): Número único de póliza (`txtPolicyNum`).
  - `company` (String): Empresa aseguradora seleccionada en DropdownList (`spnCompany`).
  - `insuranceType` (String): Tipo de seguro seleccionado en DropdownList (`spnInsuranceType`).
  - `premium` (Double): Monto de prima (`txtPremium`).
  - `startDate` (String): Fecha inicio `yyyy-MM-dd` (`txtStartDate`).
  - `expirationDate` (String): Fecha vencimiento (`txtExpirationDate`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `expirationDate` debe ser posterior a `startDate`.
* **Endpoints REST API**:
  - `GET /api/lab-tests/catalog`
  - `GET /api/lab-tests` | `POST /api/lab-tests` | `PUT /api/lab-tests/{id}` | `DELETE /api/lab-tests/{id}`
* **JSON Esperado**:
```json
{
  "id": "505550666",
  "name": "Pedro",
  "firstName": "Sánchez",
  "lastName": "Vargas",
  "phone": "83332211",
  "email": "pedro@gmail.com",
  "address": "Alajuela, Central",
  "policyNum": "POL-99283",
  "company": "INS",
  "insuranceType": "Salud y Vida",
  "premium": 35000.00,
  "startDate": "2025-01-01",
  "expirationDate": "2026-01-01",
  "createdBy": "USR-001"
}
```

---

### 6. Módulo: Gestión de Eventos (`EveCrudActivity` / `EveListActivity`)
* **Layout Referencia**: `activity_eve_crud.xml`
* **Dominio**: Inscripción de Asistente a Evento.
* **Atributos de la Persona (Asistente)**:
  - `id` (String): Cédula del asistente (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Reserva del Evento**:
  - `institution` (String): Institución (`txtInstitution`).
  - `venue` (String): Sede o lugar (`txtVenue`).
  - `seatNum` (String): Asiento asignado (`txtSeatNum`).
  - `eventType` (String): Tipo de evento en DropdownList (`spnEventType`).
  - `dateTime` (String): Fecha/Hora del evento `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - La fecha `dateTime` debe ser posterior a la actual.
* **Endpoints REST API**:
  - `GET /api/events/catalog`
  - `GET /api/events` | `POST /api/events` | `PUT /api/events/{id}` | `DELETE /api/events/{id}`
* **JSON Esperado**:
```json
{
  "id": "606660777",
  "name": "Andrea",
  "firstName": "Castro",
  "lastName": "Solís",
  "phone": "81112233",
  "email": "andrea@gmail.com",
  "address": "San José, Montes de Oca",
  "institution": "UTN",
  "venue": "Auditorio Principal",
  "seatNum": "A-12",
  "eventType": "Congreso Académico",
  "dateTime": "2025-06-20 20:00",
  "createdBy": "USR-001"
}
```

---

### 7. Módulo: Cambio de Divisas (`ExchCrudActivity` / `ExchListActivity`)
* **Layout Referencia**: `activity_exch_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Módulo Transaccional de Venta/Compra de Divisas.
* **Atributos del Cliente / Tramitador**:
  - `id` (String): Cédula del cliente (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Transacción Monetaria**:
  - `exchangeRate` (Double): Tasa de cambio oficial de Room (`txtExchangeRate`).
  - `amountToExchange` (Double): Monto a cambiar (`txtAmountToExchange`).
  - `currencyType` (String): Moneda seleccionada en DropdownList (`spnCurrencyType`).
  - `bank` (String): Banco en DropdownList (`spnBank`).
  - `totalAmountToPay` (Double): Total calculado en moneda local (`txtTotalAmountToPay`).
  - `dateTime` (String): Fecha/Hora de la operación (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `totalAmountToPay` se calcula multiplicando/dividiendo `amountToExchange * exchangeRate`.
* **Endpoints REST API**:
  - `GET /api/exchanges/catalog`
  - `GET /api/exchanges` | `POST /api/exchanges` | `PUT /api/exchanges/{id}` | `DELETE /api/exchanges/{id}`
* **JSON Esperado**:
```json
{
  "id": "707770888",
  "name": "Mario",
  "firstName": "Jiménez",
  "lastName": "Rojas",
  "phone": "89998877",
  "email": "mario@gmail.com",
  "address": "San José, Moravia",
  "exchangeRate": 515.50,
  "amountToExchange": 100.00,
  "currencyType": "USD",
  "bank": "BAC Credomatic",
  "totalAmountToPay": 51550.00,
  "dateTime": "2025-03-15 10:00",
  "createdBy": "USR-001"
}
```

---

### 8. Módulo: Gestión de Vuelos (`FliCrudActivity` / `FliListActivity`)
* **Layout Referencia**: `activity_fli_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Reserva de Vuelo Comercial.
* **Atributos del Pasajero / Solicitante**:
  - `id` (String): Cédula del pasajero (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Vuelo Comercial**:
  - `flightNumber` (String): Código de vuelo (`txtFlightNum`).
  - `origin` (String): Aeropuerto origen en DropdownList (`spnOrigin`).
  - `destination` (String): Aeropuerto destino en DropdownList (`spnDestination`).
  - `airline` (String): Aerolínea en DropdownList (`spnAirline`).
  - `passengers` (Int): Tiquetes reservados (`txtPassengers`).
  - `dateTime` (String): Fecha y hora del vuelo (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `origin != destination`.
* **Endpoints REST API**:
  - `GET /api/flights/catalog`
  - `GET /api/flights` | `POST /api/flights` | `PUT /api/flights/{id}` | `DELETE /api/flights/{id}`
* **JSON Esperado**:
```json
{
  "id": "808880999",
  "name": "Esteban",
  "firstName": "Quesada",
  "lastName": "Calvo",
  "phone": "82223344",
  "email": "esteban@gmail.com",
  "address": "Alajuela, San Rafael",
  "flightNumber": "AV-640",
  "origin": "San José (SJO)",
  "destination": "Bogotá (BOG)",
  "airline": "Avianca",
  "passengers": 2,
  "dateTime": "2025-05-10 06:00",
  "createdBy": "USR-001"
}
```

---

### 9. Módulo: Control de Inventario Bodega (`InvCrudActivity` / `InvListActivity`)
* **Layout Referencia**: `activity_inv_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Entradas/Ajustes de Inventario en Bodega.
* **Atributos del Encargado de Bodega**:
  - `id` (String): Cédula del bodeguero/registrador (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Item de Inventario**:
  - `productCode` (String): Código único del producto (`txtProductCode`).
  - `productName` (String): Nombre del producto (`txtProductName`).
  - `quantity` (Int): Cantidad ingresada (`txtQuantity`).
  - `supplier` (String): Proveedor seleccionado en DropdownList (`spnSupplier`).
  - `unitCost` (Double): Costo unitario (`txtUnitCost`).
  - `dateTime` (String): Fecha/Hora de ingreso (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `quantity > 0` y `unitCost > 0`.
* **Endpoints REST API**:
  - `GET /api/inventory/catalog`
  - `GET /api/inventory` | `POST /api/inventory` | `PUT /api/inventory/{id}` | `DELETE /api/inventory/{id}`
* **JSON Esperado**:
```json
{
  "id": "909990111",
  "name": "Lucía",
  "firstName": "Mora",
  "lastName": "Salazar",
  "phone": "85554433",
  "email": "lucia@gmail.com",
  "address": "Cartago, La Unión",
  "productCode": "PROD-102",
  "productName": "Teclado Mecánico RGB",
  "quantity": 50,
  "supplier": "Logitech CR",
  "unitCost": 25000.00,
  "dateTime": "2025-03-29 09:00",
  "createdBy": "USR-001"
}
```

---

### 10. Módulo: Reserva de Libros (`LibCrudActivity` / `LibListActivity`)
* **Layout Referencia**: `activity_lib_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Reserva de Libros de Biblioteca.
* **Atributos del Lector / Solicitante**:
  - `id` (String): Cédula del usuario lector (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Reserva de Libros**:
  - `reservedBooks` (List<String>): Libros seleccionados (`chkBook1`, `chkBook2`, `chkBook3`).
  - `branch` (String): Sucursal de biblioteca (`txtBranch`).
  - `resDate` (String): Fecha de reserva (`txtResDate`).
  - `retDate` (String): Fecha máxima de devolución (`txtRetDate`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - `retDate > resDate`.
* **Endpoints REST API**:
  - `GET /api/books/catalog`
  - `GET /api/books` | `POST /api/books` | `PUT /api/books/{id}` | `DELETE /api/books/{id}`
* **JSON Esperado**:
```json
{
  "id": "110001122",
  "name": "Gabriel",
  "firstName": "Mora",
  "lastName": "Soto",
  "phone": "86665544",
  "email": "gabriel@gmail.com",
  "address": "San José, Tibás",
  "reservedBooks": ["Don Quijote", "Cien Años de Soledad"],
  "branch": "Sede Central Alajuela",
  "resDate": "2025-01-10 10:00",
  "retDate": "2025-01-17 10:00",
  "createdBy": "USR-001"
}
```

---

### 11. Módulo: Licencias de Conducir (`LicCrudActivity` / `LicListActivity`)
* **Layout Referencia**: `activity_lic_crud.xml`
* **Dominio**: Emisión de Licencias de Conducir a un Conductor.
* **Atributos del Conductor**:
  - `id` (String): Cédula del conductor (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Expediente de Licencias**:
  - `licenseTypes` (List<String>): **Lista de tipos de licencias seleccionables que posee la persona** (ej: A1, A2, B1, B2, C1, etc.) desde DropdownList / CheckBoxes (`spnLicenseType`).
  - `medicalCode` (String): Código de dictamen médico (`txtMedicalCode`).
  - `score` (Int): Puntaje del examen teórico/práctico (debe ser `> 65`) (`txtScore`).
  - `dateTime` (String): Fecha y hora del trámite `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - Consulta `GET /api/licenses/catalog` para obtener la lista de tipos de licencias disponibles en Room.
  - La persona puede tener **una o múltiples licencias seleccionables** asignadas a su perfil.
  - `score` debe ser mayor a 65 para emitir/renovar la licencia.
* **Endpoints REST API**:
  - `GET /api/licenses/catalog`
  - `GET /api/licenses` | `POST /api/licenses` | `PUT /api/licenses/{id}` | `DELETE /api/licenses/{id}`
* **JSON Esperado**:
```json
{
  "id": "112340567",
  "name": "Daniel",
  "firstName": "Ramírez",
  "lastName": "Pérez",
  "phone": "87776655",
  "email": "daniel@gmail.com",
  "address": "Cartago, Central",
  "licenseTypes": ["A1", "B1", "C2"],
  "medicalCode": "MED-9928",
  "score": 85,
  "dateTime": "2025-01-10 10:00",
  "createdBy": "USR-001"
}
```

---

### 12. Módulo: Marketing y Campañas (`MarkCrudActivity` / `MarkListActivity`)
* **Layout Referencia**: `activity_mark_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Registro de Campaña de Marketing por Gestor.
* **Atributos del Gestor de Marketing**:
  - `id` (String): Cédula del gestor (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Campaña**:
  - `campaignName` (String): Nombre campaña (`txtCampaignName`).
  - `channel` (String): Canal en DropdownList (`spnChannel`).
  - `budget` (Double): Presupuesto (`txtBudget`).
  - `actualExpense` (Double): Gasto real (`txtActualExpense`).
  - `active` (Boolean): Estado (`chkActive`).
  - `startDate` (String): Fecha inicio (`txtStartDate`).
  - `endDate` (String): Fecha fin (`txtEndDate`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/campaigns/catalog`
  - `GET /api/campaigns` | `POST /api/campaigns` | `PUT /api/campaigns/{id}` | `DELETE /api/campaigns/{id}`
* **JSON Esperado**:
```json
{
  "id": "221110022",
  "name": "Valeria",
  "firstName": "Gómez",
  "lastName": "Navarro",
  "phone": "84443322",
  "email": "valeria@gmail.com",
  "address": "San José, Curridabat",
  "campaignName": "Verano 2025",
  "channel": "Redes Sociales",
  "budget": 2000000.00,
  "actualExpense": 1450000.00,
  "active": true,
  "startDate": "2025-01-01",
  "endDate": "2025-03-31",
  "createdBy": "USR-001"
}
```

---

### 13. Módulo: Medicamentos y Prescripciones (`MedCrudActivity` / `MedListActivity`)
* **Layout Referencia**: `activity_med_crud.xml`
* **Dominio**: Expediente Médico y Receta de Paciente.
* **Atributos del Paciente**:
  - `id` (String): Cédula del paciente (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Consulta y Medicamentos**:
  - `medications` (List<String>): **Lista de varios medicamentos seleccionables prescritos al paciente** (ej: Amoxicilina 500mg, Ibuprofeno 400mg, Omeprazol 20mg) cargados del catálogo en Room.
  - `bloodPressure` (String): Presión arterial registrada (ej: `120/80`) (`txtBP`).
  - `weight` (Double): Peso en Kg (`txtWeight`).
  - `height` (Double): Estatura en metros (`txtHeight`).
  - `oxygen` (Double): Porcentaje de oxigenación (`txtOxygen`).
  - `dateTime` (String): Fecha y hora de la consulta `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Reglas de Negocio**:
  - Consulta `GET /api/prescriptions/catalog` al ingresar a la pantalla para cargar los medicamentos a Room.
  - La persona puede tener **varios medicamentos seleccionables** en su tratamiento prescrito.
* **Endpoints REST API**:
  - `GET /api/prescriptions/catalog`
  - `GET /api/prescriptions` | `POST /api/prescriptions` | `PUT /api/prescriptions/{id}` | `DELETE /api/prescriptions/{id}`
* **JSON Esperado**:
```json
{
  "id": "332220111",
  "name": "Roberto",
  "firstName": "Solís",
  "lastName": "Cordero",
  "phone": "83334455",
  "email": "roberto@gmail.com",
  "address": "Heredia, San Francisco",
  "medications": ["Amoxicilina 500mg", "Ibuprofeno 400mg"],
  "bloodPressure": "120/80",
  "weight": 70.5,
  "height": 1.75,
  "oxygen": 98.0,
  "dateTime": "2025-03-29 10:00",
  "createdBy": "USR-001"
}
```

---

### 14. Módulo: Notificaciones del Sistema (`NotifCrudActivity` / `NotifListActivity`)
* **Layout Referencia**: `activity_notif_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Envío de Notificación del Sistema.
* **Atributos del Emisor / Administrador**:
  - `id` (String): Cédula del emisor (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Mensaje de Notificación**:
  - `title` (String): Título (`txtTitle`).
  - `message` (String): Contenido del mensaje (`txtMessage`).
  - `priority` (String): Prioridad en DropdownList (`spnPriority`).
  - `read` (Boolean): Leída (`chkRead`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/notifications/catalog`
  - `GET /api/notifications` | `POST /api/notifications` | `PUT /api/notifications/{id}` | `DELETE /api/notifications/{id}`
* **JSON Esperado**:
```json
{
  "id": "443330222",
  "name": "Admin",
  "firstName": "Sistemas",
  "lastName": "UTN",
  "phone": "24355000",
  "email": "soporte@utn.ac.cr",
  "address": "Alajuela, Villa Bonita",
  "title": "Mantenimiento Programado",
  "message": "El servidor estará fuera de línea de 2am a 4am para actualización.",
  "priority": "Alta",
  "read": false,
  "createdBy": "USR-001"
}
```

---

### 15. Módulo: Planilla y Salarios (`PayCrudActivity` / `PayListActivity`)
* **Layout Referencia**: `activity_pay_crud.xml`
* **Dominio**: Cálculo y Pago de Salario de Empleado.
* **Atributos del Empleado**:
  - `id` (String): Cédula del empleado (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos Salariales**:
  - `position` (String): Puesto de trabajo (`spnPosition` / `txtPosition`).
  - `grossSalary` (Double): Salario bruto (`txtGrossSalary`).
  - `extraHours` (Double): Horas extra (`txtExtraHours`).
  - `deductions` (Double): Deducciones ley (`txtDeductions`).
  - `netSalary` (Double): Salario neto (`txtNetSalary`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/payroll/catalog`
  - `GET /api/payroll` | `POST /api/payroll` | `PUT /api/payroll/{id}` | `DELETE /api/payroll/{id}`
* **JSON Esperado**:
```json
{
  "id": "554440333",
  "name": "Esteban",
  "firstName": "Vargas",
  "lastName": "Solano",
  "phone": "88889900",
  "email": "esteban.vargas@empresa.com",
  "address": "Cartago, Tres Ríos",
  "position": "Desarrollador Senior",
  "grossSalary": 1200000.00,
  "extraHours": 5.0,
  "deductions": 128040.00,
  "netSalary": 1121960.00,
  "createdBy": "USR-001"
}
```

---

### 16. Módulo: Pagos de Pólizas de Seguro (`PayenCrudActivity` / `PayenListActivity`)
* **Layout Referencia**: `activity_payen_crud.xml`
* **Dominio**: Póliza de Seguro de un Asegurado.
* **Atributos del Asegurado**:
  - `id` (String): Cédula del asegurado (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Seguro**:
  - `policyNumber` (String): Número de póliza (`txtPolicyNum`).
  - `insurer` (String): Aseguradora en DropdownList (`spnInsurer`).
  - `premium` (Double): Prima (`txtPremium`).
  - `coverage` (Double): Cobertura (`txtCoverage`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/insurance-payments/catalog`
  - `GET /api/insurance-payments` | `POST /api/insurance-payments` | `PUT /api/insurance-payments/{id}` | `DELETE /api/insurance-payments/{id}`
* **JSON Esperado**:
```json
{
  "id": "665550444",
  "name": "Beatriz",
  "firstName": "Castro",
  "lastName": "Campos",
  "phone": "87771122",
  "email": "beatriz@gmail.com",
  "address": "San José, Desamparados",
  "policyNumber": "POL-99283",
  "insurer": "INS",
  "premium": 35000.00,
  "coverage": 15000000.00,
  "createdBy": "USR-001"
}
```

---

### 17. Módulo: Venta / Despacho Farmacia (`PhaCrudActivity` / `PhaListActivity`)
* **Layout Referencia**: `activity_pha_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Venta o Despacho de Medicamentos a Cliente.
* **Atributos del Cliente / Comprador**:
  - `id` (String): Cédula del cliente (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Despacho de Medicamentos**:
  - `medicationTypes` (List<String>): Tipos de medicamento elegidos (`chkCrema`, `chkPastillas`, `chkJarabe`).
  - `totalAmount` (Double): Monto total facturado (`txtTotalAmount`).
  - `dateTime` (String): Fecha/Hora del despacho (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/pharmacy-stock/catalog`
  - `GET /api/pharmacy-stock` | `POST /api/pharmacy-stock` | `PUT /api/pharmacy-stock/{id}` | `DELETE /api/pharmacy-stock/{id}`
* **JSON Esperado**:
```json
{
  "id": "776660555",
  "name": "Esteban",
  "firstName": "Solis",
  "lastName": "Rojas",
  "phone": "89991100",
  "email": "esteban.solis@farmacia.com",
  "address": "Alajuela, San Antonio",
  "medicationTypes": ["Pastillas", "Jarabe"],
  "totalAmount": 15000.00,
  "dateTime": "2025-03-29 10:00",
  "createdBy": "USR-001"
}
```

---

### 18. Módulo: Órdenes de Productos (`ProdCrudActivity` / `ProdListActivity`)
* **Layout Referencia**: `activity_prod_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Pedido / Orden de Compra de Productos.
* **Atributos del Solicitante / Encargado**:
  - `id` (String): Cédula del cliente/encargado (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección de entrega (`txtAddress`).
* **Atributos de la Orden de Pedido**:
  - `orderNum` (String): Número único de orden (`txtOrderNum`).
  - `selectedProducts` (List<String>): Productos seleccionados (`chkProdA`, `chkProdB`, `chkProdC`).
  - `quantity` (Int): Cantidad total (`txtQuantity`).
  - `targetCompany` (String): Empresa destino en DropdownList (`spnTargetCompany`).
  - `startDate` (String): Fecha emisión pedido (`txtStartDate`).
  - `deliveryDate` (String): Fecha de entrega programada (`txtDeliveryDate`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/products/catalog`
  - `GET /api/products` | `POST /api/products` | `PUT /api/products/{id}` | `DELETE /api/products/{id}`
* **JSON Esperado**:
```json
{
  "id": "887770666",
  "name": "Laura",
  "firstName": "Morales",
  "lastName": "Campos",
  "phone": "82221100",
  "email": "laura@tienda.com",
  "address": "San José, Chepe Centro",
  "orderNum": "ORD-5011",
  "selectedProducts": ["Producto A", "Producto C"],
  "quantity": 20,
  "targetCompany": "Distribuidora Central",
  "startDate": "2025-01-10 08:00",
  "deliveryDate": "2025-01-20 17:00",
  "createdBy": "USR-001"
}
```

---

### 19. Módulo: Reclutamiento y Selección (`RecruCrudActivity` / `RecruListActivity`)
* **Layout Referencia**: `activity_recru_crud.xml`
* **Dominio**: Postulación de Candidato a Vacante.
* **Atributos del Postulante**:
  - `id` (String): Cédula del postulante (`txtId`).
  - `applicantName` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Expediente Reclutamiento**:
  - `position` (String): Puesto vacante en DropdownList (`spnPosition`).
  - `academicDegree` (String): Grado académico en DropdownList (`spnAcademicDegree`).
  - `expYears` (Int): Años de experiencia (`txtExpYears`).
  - `status` (String): Estado proceso (`txtStatus`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/recruitment/catalog`
  - `GET /api/recruitment` | `POST /api/recruitment` | `PUT /api/recruitment/{id}` | `DELETE /api/recruitment/{id}`
* **JSON Esperado**:
```json
{
  "id": "998880777",
  "applicantName": "Kevin",
  "firstName": "Morales",
  "lastName": "Araya",
  "phone": "81119988",
  "email": "kevin@gmail.com",
  "address": "Cartago, Paraíso",
  "position": "Analista de Datos",
  "academicDegree": "Licenciatura",
  "expYears": 4,
  "status": "Entrevistado",
  "createdBy": "USR-001"
}
```

---

### 20. Módulo: Centro de Reciclaje (`RecyCrudActivity` / `RecyListActivity`)
* **Layout Referencia**: `activity_recy_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Pesaje de Reciclaje por Usuario.
* **Atributos del Reciclador**:
  - `id` (String): Cédula del usuario (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Entrega**:
  - `centerName` (String): Nombre del centro acopio (`txtCenterName`).
  - `materialType` (String): Material en DropdownList (`spnMaterialType`).
  - `weightKg` (Double): Peso entregado (`txtWeightKg`).
  - `pointsEarned` (Double): Puntos otorgados (`txtPointsEarned`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/recycling/catalog`
  - `GET /api/recycling` | `POST /api/recycling` | `PUT /api/recycling/{id}` | `DELETE /api/recycling/{id}`
* **JSON Esperado**:
```json
{
  "id": "109990888",
  "name": "Elena",
  "firstName": "Gómez",
  "lastName": "Salas",
  "phone": "83335577",
  "email": "elena@gmail.com",
  "address": "Cartago, Centro",
  "centerName": "Centro Verde Cartago",
  "materialType": "Plástico",
  "weightKg": 12.5,
  "pointsEarned": 125.0,
  "createdBy": "USR-001"
}
```

---

### 21. Módulo: Gestión de Alquileres (`RentCrudActivity` / `RentListActivity`)
* **Layout Referencia**: `activity_rent_crud.xml`
* **Dominio**: Contrato de Arrendamiento con Inquilino.
* **Atributos del Inquilino**:
  - `id` (String): Cédula del inquilino (`txtId`).
  - `tenantName` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Alquiler**:
  - `province` (String): Provincia en DropdownList (`spnProvince`).
  - `canton` (String): Cantón en DropdownList (`spnCanton`).
  - `district` (String): Distrito en DropdownList (`spnDistrict`).
  - `propertyCode` (String): Código inmueble en DropdownList (`spnPropertyCode`).
  - `monthlyRent` (Double): Renta mensual (`txtMonthlyRent`).
  - `deposit` (Double): Depósito de garantía (`txtDeposit`).
  - `startDate` (String): Fecha inicio (`txtStartDate`).
  - `endDate` (String): Fecha fin (`txtEndDate`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/rentals/catalog`
  - `GET /api/rentals` | `POST /api/rentals` | `PUT /api/rentals/{id}` | `DELETE /api/rentals/{id}`
* **JSON Esperado**:
```json
{
  "id": "210001999",
  "tenantName": "Sofía",
  "firstName": "Rojas",
  "lastName": "Monge",
  "phone": "87779900",
  "email": "sofia@gmail.com",
  "address": "Condominio La Laja, Apto 12",
  "province": "San José",
  "canton": "San José Central",
  "district": "Merced",
  "propertyCode": "DEP-202",
  "monthlyRent": 350000.00,
  "deposit": 175000.00,
  "startDate": "2025-02-01",
  "endDate": "2026-02-01",
  "createdBy": "USR-001"
}
```

---

### 22. Módulo: Envíos de Contenedores (`ShipCrudActivity` / `ShipListActivity`)
* **Layout Referencia**: `activity_ship_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Embarque de Contenedor de Carga.
* **Atributos del Registrador / Solicitante**:
  - `id` (String): Cédula del registrador (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección origen (`txtAddress`).
* **Atributos del Contenedor de Embarque**:
  - `containerNum` (String): Número único contenedor (`txtContainerNum`).
  - `containerType` (String): Tipo contenedor en DropdownList (`spnContainerType`).
  - `temp` (Double): Temperatura C° (`txtTemp`).
  - `weight` (Double): Peso Kg (`txtWeight`).
  - `product` (String): Producto transportado en DropdownList (`spnProduct`).
  - `dateTime` (String): Fecha/Hora de despacho (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/shipments/catalog`
  - `GET /api/shipments` | `POST /api/shipments` | `PUT /api/shipments/{id}` | `DELETE /api/shipments/{id}`
* **JSON Esperado**:
```json
{
  "id": "321110222",
  "name": "Gabriel",
  "firstName": "Solano",
  "lastName": "Pérez",
  "phone": "85551122",
  "email": "gabriel@gmail.com",
  "address": "Puntarenas, Chacarita",
  "containerNum": "CONT-884920",
  "containerType": "Refrigerado 40ft",
  "temp": 2.5,
  "weight": 1500.0,
  "product": "Mariscos Frescos",
  "dateTime": "2025-03-29 10:00",
  "createdBy": "USR-001"
}
```

---

### 23. Módulo: Sinpe Móvil (`SinCrudActivity` / `SinListActivity`)
* **Layout Referencia**: `activity_sin_crud.xml`
* **Dominio**: Transferencia Sinpe entre Remitente y Destinatario.
* **Atributos del Remitente**:
  - `id` (String): Cédula del remitente (`txtId`).
  - `name` (String): Nombre del remitente (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `originPhone` (String): Teléfono origen (`txtOriginPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Transferencia Sinpe**:
  - `recipientPhone` (String): Teléfono destinatario (`txtRecipientPhone`).
  - `recipientName` (String): Nombre destinatario (`txtRecipientName`).
  - `amount` (Double): Monto transferido (`txtAmount`).
  - `description` (String): Motivo / Pase (`txtDescription`).
  - `dateTime` (String): Fecha/Hora `yyyy-MM-dd HH:mm` (`txtDateTime`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/sinpe-transactions/catalog`
  - `GET /api/sinpe-transactions` | `POST /api/sinpe-transactions` | `PUT /api/sinpe-transactions/{id}` | `DELETE /api/sinpe-transactions/{id}`
* **JSON Esperado**:
```json
{
  "id": "432220333",
  "name": "Mariana",
  "firstName": "Mora",
  "lastName": "Calvo",
  "originPhone": "88881111",
  "email": "mariana@gmail.com",
  "address": "San José, Zapote",
  "recipientPhone": "87654321",
  "recipientName": "Carlos López",
  "amount": 15000.00,
  "description": "Pago almuerzo",
  "dateTime": "2025-03-29 11:20",
  "createdBy": "USR-001"
}
```

---

### 24. Módulo: Capacitaciones y Cursos (`TrainCrudActivity` / `TrainListActivity`)
* **Layout Referencia**: `activity_train_crud.xml`
* **Dominio**: Inscripción y Calificación de Estudiante en Curso.
* **Atributos del Estudiante**:
  - `id` (String): Cédula del estudiante (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos de la Capacitación**:
  - `courseName` (String): Curso en DropdownList (`spnCourseName`).
  - `instructor` (String): Nombre del instructor (`txtInstructor`).
  - `hours` (Int): Horas duración (`txtHours`).
  - `grade` (Double): Nota obtenida (`txtGrade`).
  - `approved` (Boolean): Aprobado/Reprobado (`chkApproved`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/trainings/catalog`
  - `GET /api/trainings` | `POST /api/trainings` | `PUT /api/trainings/{id}` | `DELETE /api/trainings/{id}`
* **JSON Esperado**:
```json
{
  "id": "543330444",
  "name": "Ricardo",
  "firstName": "Calvo",
  "lastName": "Mendoza",
  "phone": "82223311",
  "email": "ricardo@gmail.com",
  "address": "Alajuela, El Coyol",
  "courseName": "Android Kotlin Avanzado",
  "instructor": "Ing. Esteban Vega",
  "hours": 40,
  "grade": 85.0,
  "approved": true,
  "createdBy": "USR-001"
}
```

---

### 25. Módulo: Vacunación (`VacCrudActivity` / `VacListActivity`)
* **Layout Referencia**: `activity_vac_crud.xml`
* **Dominio**: Carné de Vacunación de Paciente.
* **Atributos del Paciente**:
  - `id` (String): Cédula del paciente (`txtId`).
  - `patientName` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Esquema de Vacunación**:
  - `vaccineName` (String): Vacuna en DropdownList (`spnVaccineName`).
  - `appliedDoses` (Int): Dosis aplicadas (`txtAppliedDoses`).
  - `totalDoses` (Int): Dosis totales (`txtTotalDoses`).
  - `nextDoseDate` (String): Próximo refuerzo `yyyy-MM-dd` (`txtNextDoseDate`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/vaccinations/catalog`
  - `GET /api/vaccinations` | `POST /api/vaccinations` | `PUT /api/vaccinations/{id}` | `DELETE /api/vaccinations/{id}`
* **JSON Esperado**:
```json
{
  "id": "654440555",
  "patientName": "Elena",
  "firstName": "Monge",
  "lastName": "Salas",
  "phone": "87778899",
  "email": "elena.monge@gmail.com",
  "address": "San José, Moravia",
  "vaccineName": "Tetánica",
  "appliedDoses": 1,
  "totalDoses": 3,
  "nextDoseDate": "2025-09-29",
  "createdBy": "USR-001"
}
```

---

### 26. Módulo: Flotilla de Vehículos Eléctricos (`VehCrudActivity` / `VehListActivity`)
* **Layout Referencia**: `activity_veh_crud.xml`
* **REPLANTEAMIENTO DEL DOMINIO**: Registro de Carga de Vehículo Eléctrico por Chofer.
* **Atributos del Conductor / Chofer**:
  - `id` (String): Cédula del conductor (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección (`txtAddress`).
* **Atributos del Evento de Carga del Vehículo**:
  - `vehicleId` (String): ID del vehículo (`txtVehicleId`).
  - `rangeKm` (Double): Autonomía estimada Km (`txtRangeKm`).
  - `initialBattery` (Double): Batería inicial % (`txtInitialBattery`).
  - `finalBattery` (Double): Batería final % (`txtFinalBattery`).
  - `brand` (String): Marca en DropdownList (`spnBrand`).
  - `vehicleType` (String): Tipo vehículo en DropdownList (`spnVehicleType`).
  - `chargeDate` (String): Fecha/Hora de carga (`txtChargeDate`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/vehicles/catalog`
  - `GET /api/vehicles` | `POST /api/vehicles` | `PUT /api/vehicles/{id}` | `DELETE /api/vehicles/{id}`
* **JSON Esperado**:
```json
{
  "id": "765550666",
  "name": "Carlos",
  "firstName": "Jiménez",
  "lastName": "Pérez",
  "phone": "83332200",
  "email": "carlos.j@gmail.com",
  "address": "Heredia, Barva",
  "vehicleId": "VEH-2024-A",
  "rangeKm": 350.0,
  "initialBattery": 15.0,
  "finalBattery": 100.0,
  "brand": "BYD",
  "vehicleType": "SUV Eléctrico",
  "chargeDate": "2025-01-10 10:00",
  "createdBy": "USR-001"
}
```

---

### 27. Módulo: Lecturas de Agua (`WatCrudActivity` / `WatListActivity`)
* **Layout Referencia**: `activity_wat_crud.xml`
* **Dominio**: Registro de Lectura de Medidor de Agua para Abonado.
* **Atributos del Abonado**:
  - `id` (String): Cédula del abonado (`txtId`).
  - `name` (String): Nombre (`txtName`).
  - `firstName` (String): Primer apellido (`txtFirstName`).
  - `lastName` (String): Segundo apellido (`txtLastName`).
  - `phone` (String): Teléfono (`txtPhone`).
  - `email` (String): Correo electrónico (`txtEmail`).
  - `address` (String): Dirección del abonado (`txtAddress`).
* **Atributos de la Lectura de Agua**:
  - `province` (String): Provincia en DropdownList (`spnProvince`).
  - `canton` (String): Cantón en DropdownList (`spnCanton`).
  - `district` (String): Distrito en DropdownList (`spnDistrict`).
  - `meterNumber` (String): Número de medidor (`txtMeterNumber`).
  - `sector` (String): Sector en DropdownList (`spnSector`).
  - `previousReading` (Int): Lectura anterior (`txtPreviousReading`).
  - `currentReading` (Int): Lectura actual (`txtCurrentReading`).
  - `consumptionM3` (Int): Consumo $m^3$ calculado (`txtConsumptionM3`).
  - `estimatedCost` (Double): Monto estimado calculado (`txtEstimatedCost`).
  - `createdBy` (String): Usuario logueado.
* **Endpoints REST API**:
  - `GET /api/water-readings/catalog`
  - `GET /api/water-readings` | `POST /api/water-readings` | `PUT /api/water-readings/{id}` | `DELETE /api/water-readings/{id}`
* **JSON Esperado**:
```json
{
  "id": "876660777",
  "name": "Alonso",
  "firstName": "Navarro",
  "lastName": "Vargas",
  "phone": "81110022",
  "email": "alonso@gmail.com",
  "address": "Alajuela, San Antonio",
  "province": "Alajuela",
  "canton": "Alajuela Central",
  "district": "Alajuela",
  "sector": "Sector Norte - Alajuela",
  "meterNumber": "MED-00948",
  "previousReading": 1250,
  "currentReading": 1285,
  "consumptionM3": 35,
  "estimatedCost": 17500.00,
  "createdBy": "USR-001"
}
```
