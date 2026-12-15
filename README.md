## Backend API

El backend está en `backend/` y requiere Java 21 y MySQL. Crea la base de datos `autotaller_db` ejecutando `scripts/bd.sql`; la aplicación crea/actualiza las tablas mediante JPA (`spring.jpa.hibernate.ddl-auto=update`).

Configura las credenciales de MySQL en el entorno antes de iniciar la aplicación (la URL y el usuario tienen valores locales predeterminados):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/autotaller_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<tu-clave-de-MySQL>"
```

Para iniciar:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Los roles Administrador, Recepcionista y Mecánico se crean al arrancar. Para crear el primer administrador, configura `AUTOTALLER_ADMIN_EMAIL` y `AUTOTALLER_ADMIN_PASSWORD` en el entorno antes de iniciar la aplicación; opcionalmente puedes configurar `AUTOTALLER_ADMIN_NAME`. No se crea una contraseña predeterminada. El login entrega un token Bearer válido durante 12 horas.

En PowerShell, define las credenciales antes del arranque:

```powershell
$env:AUTOTALLER_ADMIN_EMAIL = "admin@taller.local"
$env:AUTOTALLER_ADMIN_PASSWORD = "<elige-una-clave-segura>"
```

En el entorno local, `POST /api/usuarios` recibe `rolId` (los roles iniciales se crean en este orden: Administrador, Recepcionista y Mecánico).

## Enlaces proyecto

### JIRA
```text
https://wfcapaza.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?atlOrigin=eyJpIjoiYmY2ZTU0MmJiNGZkNDliODhhM2RiMjMyNDBhMjY5YmUiLCJwIjoiaiJ9
```

### FIGMA
```text
https://www.figma.com/design/YTNKcLWDHekzx918UW1UFk/proyecto?node-id=0-1&t=l0ZlNrk505Nqro12-1
```
