# ms-usuarios – AlertaTemp

Microservicio Spring Boot de **usuarios y autenticación** para la app Android AlertaTemp.
Reemplaza a `UsuariosDemo` de la app.

- Puerto: **8081**
- Base de datos: MySQL `alertatemp_usuarios` (se crea sola al iniciar)
- Al iniciar carga los usuarios de prueba que falten (clave `Galpon123`):
  `operario1`, `operario2`, `operario3`, `supervisor1`, `supervisor2`, `jefatura1`, `admin1`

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
| GET | `/api/usuarios` | Pantalla Usuarios del administrador |
| GET | `/api/usuarios?rol=SUPERVISOR` | ContactosScreen |
| GET | `/api/usuarios/{usuario}` | PerfilScreen / restaurar sesión |
| POST | `/api/usuarios` | Registrar trabajador, lo hace el administrador (201, o 409 si ya existe) |
| PUT | `/api/usuarios/{usuario}` | Editar cuenta y rol (si `clave` viene vacía se mantiene la actual) |
| DELETE | `/api/usuarios/{usuario}` | Eliminar (204) |
| PUT | `/api/usuarios/{usuario}/perfil` | Modificar perfil. Body `{"nombre","telefono","correo"}` (no cambia rol ni clave) |
| PUT | `/api/usuarios/{usuario}/clave` | Cambiar clave. Body `{"claveActual","claveNueva"}` → 204, o 403 si la actual no calza |

### Recuperación de contraseña
| Método | Ruta | Uso en la app |
|---|---|---|
| POST | `/api/usuarios/recuperacion/solicitar` | Body `{"usuario","correo"}` → genera un código de 6 dígitos (vence en 10 min). 404 si usuario y correo no calzan |
| POST | `/api/usuarios/recuperacion/restablecer` | Body `{"usuario","codigo","claveNueva"}` → 204, o 400 si el código es incorrecto, venció o se agotaron los 5 intentos |

El envío del código es **simulado**: se escribe en la consola del microservicio y viene en `codigoSimulado` para que la app lo muestre como notificación. En producción se enviaría por correo o SMS y no vendría en la respuesta.
Los códigos se guardan en la tabla `codigos_recuperacion` (un solo uso; al pedir uno nuevo, los anteriores se anulan).

Roles válidos: `OPERARIO`, `SUPERVISOR`, `JEFATURA`, `ADMINISTRADOR`.
Los errores se devuelven como `{"status":400,"error":"Datos inválidos","campos":{...}}`.

Desde el emulador de Android la URL base es `http://10.0.2.2:8081/`.
