# Evidencias de Examen II

## 1. Datos guardados al iniciar sesión (`user_session`)

Al autenticarse en la aplicación, la sesión del usuario queda registrada en la base de datos local (`App Inspection -> Database Inspector`):

![Captura de tabla user_session en Database Inspector](ruta/a/imagen_user_session.png)

| id | token | userId | name | email | role |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `1` | `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.e...` | `USR-036` | `Isaac David Cruz Jimenez` | `isaac.cruz@utn.ac.cr` | `USER` |

---

## 2. Datos iniciales de prueba en `tbl_events`

Estado inicial de la tabla `tbl_events` en el *Database Inspector* antes de agregar el nuevo evento:

![Captura inicial de tabla tbl_events](ruta/a/imagen_tbl_events_inicial.png)

| recordId | id | name | firstName | lastName | phone | email | address | institution | venue | seatNumber | eventType | eventDateTime | province | canton | district | createdBy |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `EVE-0001` | `606660777` | `Andrea` | `Castro` | `Solís` | `81112233` | `andrea@gmail.com` | `San José, Montes de Oca` | `UTN` | `Auditorio Principal` | `A-12` | `Congreso Académico` | `2025-06-20 20:00` | `San José` | `San José Central` | `Carmen` | `SYSTEM` |
| `EVE-0002` | `111111111` | `isaac` | `cruz` | `jimenez` | `88888888` | `isaac@gmail.com` | `Puntarenas` | `utn` | `Centro Cultural Liberia` | `A-1` | `Conferencia` | `2026-12-13 00:00` | `Guanacaste` | `Liberia` | `Liberia` | `USR-036` |

---

## 3. Inserción de un nuevo evento (`EVE-0003`)

### Vista de listado y formulario en la aplicación

Se registra un nuevo asistente desde la interfaz móvil utilizando los catálogos en cascada de ubicación y sede:

![Listado de eventos con nuevo registro](ruta/a/imagen_lista_eventos.png)

![Formulario CRUD de creación de evento EVE-0003](ruta/a/imagen_crud_crear.png)

* **Record ID:** `EVE-0003`
* **Cédula / ID:** `666666669`
* **Nombre completo:** `Daniela Lopez Mendez`
* **Teléfono:** `99999999`
* **Correo:** `daniela@jmail.com`
* **Dirección:** `Roble`
* **Institución:** `UTN`
* **Ubicación (Catálogo):** `Puntarenas` / `Puntarenas` / `Puntarenas`
* **Sede (Catálogo):** `Salón Marina Puntarenas` *(Capacity: 200)*
* **Asiento:** `A-5`

### Verificación en base de datos tras la inserción

![Captura de tbl_events con el registro EVE-0003](ruta/a/imagen_tbl_events_insert.png)

| recordId | id | name | firstName | lastName | phone | email | address | institution | venue | seatNumber | eventType | eventDateTime | province | canton | district | createdBy |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `EVE-0001` | `606660777` | `Andrea` | `Castro` | `Solís` | `81112233` | `andrea@gmail.com` | `San José, Montes de Oca` | `UTN` | `Auditorio Principal` | `A-12` | `Congreso Académico` | `2025-06-20 20:00` | `San José` | `San José Central` | `Carmen` | `SYSTEM` |
| `EVE-0002` | `111111111` | `isaac` | `cruz` | `jimenez` | `88888888` | `isaac@gmail.com` | `Puntarenas` | `utn` | `Centro Cultural Liberia` | `A-1` | `Conferencia` | `2026-12-13 00:00` | `Guanacaste` | `Liberia` | `Liberia` | `USR-036` |
| `EVE-0003` | `666666669` | `Daniela` | `Lopez` | `Mendez` | `99999999` | `daniela@jmail.com` | `Roble` | `UTN` | `Salón Marina Puntarenas` | `A-5` | `Conferencia` | `2026-12-23 00:00` | `Puntarenas` | `Puntarenas` | `Puntarenas` | `USR-036` |

---

## 4. Modificación de registro existente (`Daniela`)

### Actualización de datos en el formulario CRUD

Se editan los datos del registro `EVE-0003` cambiando identificación, segundo apellido, teléfono, ubicación territorial, sede y número de asiento:

![Formulario CRUD con datos actualizados de Daniela](ruta/a/imagen_crud_editar.png)

* **Nuevo ID:** `555555555`
* **Nuevo segundo apellido:** `sandoval`
* **Nuevo teléfono:** `77777777`
* **Nueva ubicación (Catálogo):** `Guanacaste` / `Abangares` / `Colorado`
* **Nueva sede (Catálogo):** `Centro Cultural Liberia`
* **Nuevo asiento:** `A-99`

### Verificación en base de datos tras la actualización

![Captura de tbl_events tras modificar EVE-0003](ruta/a/imagen_tbl_events_update.png)

| recordId | id | name | firstName | lastName | phone | email | address | institution | venue | seatNumber | eventType | eventDateTime | province | canton | district | createdBy |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `EVE-0001` | `606660777` | `Andrea` | `Castro` | `Solís` | `81112233` | `andrea@gmail.com` | `San José, Montes de Oca` | `UTN` | `Auditorio Principal` | `A-12` | `Congreso Académico` | `2025-06-20 20:00` | `San José` | `San José Central` | `Carmen` | `SYSTEM` |
| `EVE-0002` | `111111111` | `isaac` | `cruz` | `jimenez` | `88888888` | `isaac@gmail.com` | `Puntarenas` | `utn` | `Centro Cultural Liberia` | `A-1` | `Conferencia` | `2026-12-13 00:00` | `Guanacaste` | `Liberia` | `Liberia` | `USR-036` |
| `EVE-0003` | `555555555` | `Daniela` | `Lopez` | `sandoval` | `77777777` | `daniela@jmail.com` | `Roble` | `UTN` | `Centro Cultural Liberia` | `A-99` | `Conferencia` | `2026-12-23 00:00` | `Guanacaste` | `Liberia` | `Liberia` | `USR-036` |