# ms-usuarios – AlertaTemp

Microservicio Spring Boot de **usuarios y autenticación** para la app Android AlertaTemp.
Reemplaza a `UsuariosDemo` de la app.

- Puerto: **8081**
- Base de datos: MySQL `alertatemp_usuarios` (se crea sola al iniciar)
- Al primer inicio carga los 6 usuarios de prueba (clave `Galpon123`):
  `operario1`, `operario2`, `operario3`, `supervisor1`, `supervisor2`, `jefatura1`

## Ejecutar
1. Iniciar MySQL (Laragon o XAMPP) con usuario `root` sin clave.
   Si tu MySQL usa otra clave, cámbiala en `src/main/resources/application.properties`.
2. Abrir la carpeta en IntelliJ (o VS Code) y ejecutar `UsuariosApplication`,
   o por consola: `mvn spring-boot:run`
3. Pruebas: `mvn test` (usan H2 en memoria, no necesitan MySQL).

## Endpoints
| Método | Ruta | Uso en la app |
|---|---|---|
| POST | `/api/usuarios/login` | LoginScreen. Body `{"usuario":"operario1","clave":"Galpon123"}` → usuario (sin clave) o 401 |
| GET | `/api/usuarios` | Lista todos |
| GET | `/api/usuarios?rol=SUPERVISOR` | ContactosScreen |
| GET | `/api/usuarios/{usuario}` | PerfilScreen / restaurar sesión |
| POST | `/api/usuarios` | Crear usuario (201, o 409 si ya existe) |
| PUT | `/api/usuarios/{usuario}` | Editar (si `clave` viene vacía se mantiene la actual) |
| DELETE | `/api/usuarios/{usuario}` | Eliminar (204) |

Roles válidos: `OPERARIO`, `SUPERVISOR`, `JEFATURA`.
Los errores se devuelven como `{"status":400,"error":"Datos inválidos","campos":{...}}`.

Desde el emulador de Android la URL base es `http://10.0.2.2:8081/`.
