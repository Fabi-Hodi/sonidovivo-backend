# Sonido Vivo - Backend

Backend de Sonido Vivo, tienda online de instrumentos musicales. DSY1104 Desarrollo Fullstack II.

- **Integrantes:** Fabián Muñoz, Jonathan Pozo
- **Sección:** DSY1104-005D
- **Frontend:** https://github.com/Fabi-Hodi/sonidoVivoV2
- **Swagger:** http://52.73.234.170:8080/swagger-ui.html (IP elástica fija)
- **Swagger:** http://54.221.79.211:8080/swagger-ui.html (IP elástica fija) --Nueva
- **Diagramas (modelo de datos y flujo de login):** (pegar enlace de Drive)

## Tecnologías

- Java 21 y Spring Boot 3.5 (generado con Spring Initializr)
- Spring Security + JWT
- PostgreSQL en Amazon RDS, con Spring Data JPA
- Swagger para documentar y probar la API
- EC2 con Ubuntu 24.04

La base está en RDS para que los datos no dependan del servidor: si se reinicia o se cambia la EC2, los datos siguen ahí. La base no tiene acceso público; solo la EC2 se conecta a ella.

## Base de datos

Tablas:

- `rol`: Administrador, Vendedor y Cliente.
- `usuario`: nombre, correo (único), contraseña como hash, fecha de nacimiento, dirección, estado activo y su rol.
- `categoria` y `marca`: para clasificar los productos.
- `producto`: código (único), nombre, marca, modelo, descripción, precio, stock, imagen, categoría y estado activo.
- `tipo_entrega`: retiro en tienda o despacho a domicilio.
- `pedido`: usuario, fecha, estado, tipo de entrega, dirección de despacho y total.
- `detalle_pedido`: cada producto del pedido con su cantidad, precio unitario y subtotal.
- `pago`: pago simulado de cada pedido (últimos 4 dígitos, monto y estado).

Cada usuario tiene un rol. Al eliminar un usuario o un producto se desactiva en vez de borrarse. Al iniciar por primera vez se cargan el catálogo (`src/main/resources/data/productos.json`) y los tipos de entrega. El SQL está en `db/01_modelo_referencia.sql`.

**Regla de negocio:** un pedido no puede superar el stock disponible. Si se pide más de lo que hay, la API responde 409 y no se guarda nada. Al crear el pedido se descuenta el stock, y si se cancela, el stock vuelve.

## Estructura

```
src/main/java/cl/duoc/sonidovivo/
├── controller   endpoints
├── service      lógica
├── repository   acceso a la base de datos
├── model        tablas
├── dto          datos de entrada y salida
├── security     JWT y errores 401/403
├── config       seguridad, Swagger y datos iniciales
└── exception    manejo de errores
```

## Endpoints

| Método | Ruta | Permiso | Pantalla |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Público | Crear cuenta |
| POST | `/api/v1/auth/login` | Público | Login |
| GET | `/api/v1/auth/me` | Con sesión | Perfil |
| GET | `/api/v1/usuarios` | Administrador | Administrar usuarios |
| GET | `/api/v1/usuarios/{id}` | Administrador o el mismo usuario | Perfil |
| POST | `/api/v1/usuarios` | Administrador | Administrar usuarios |
| PUT | `/api/v1/usuarios/{id}` | Administrador o el mismo usuario | Perfil |
| PATCH | `/api/v1/usuarios/{id}/rol` | Administrador | Administrar usuarios |
| DELETE | `/api/v1/usuarios/{id}` | Administrador | Administrar usuarios |
| PATCH | `/api/v1/usuarios/{id}/reactivar` | Administrador | Administrar usuarios |
| GET | `/api/v1/categorias` | Público | Inicio, Catálogo |
| GET | `/api/v1/marcas` | Público | Agregar y editar producto |
| GET | `/api/v1/productos` (filtro `?categoriaId=`) | Público | Catálogo |
| GET | `/api/v1/productos/{id}` | Público | Detalles |
| GET | `/api/v1/productos/codigo/{codigo}` | Público | Detalles |
| POST | `/api/v1/productos` | Administrador | Agregar producto |
| PUT | `/api/v1/productos/{id}` | Administrador | Editar producto |
| PATCH | `/api/v1/productos/{id}/stock` | Administrador o Vendedor | Editar producto |
| DELETE | `/api/v1/productos/{id}` | Administrador | Catálogo |
| GET | `/api/v1/pedidos/tipos-entrega` | Público | Pago |
| POST | `/api/v1/pedidos` | Con sesión | Pago |
| GET | `/api/v1/pedidos` | Con sesión (cliente: solo los suyos) | Mis pedidos |
| GET | `/api/v1/pedidos/{id}` | Dueño, Administrador o Vendedor | Detalle del pedido |
| PATCH | `/api/v1/pedidos/{id}/estado` | Administrador o Vendedor | Gestión de pedidos |
| PATCH | `/api/v1/pedidos/{id}/cancelar` | Dueño (solo si está PENDIENTE) | Mis pedidos |

Para probar en Swagger: hacer login, copiar el `accessToken`, presionar **Authorize** y pegarlo. En `postman/` hay una colección con las pruebas.

## Seguridad

- **Contraseñas:** se guardan con BCrypt, que es lento a propósito y agrega una sal distinta a cada contraseña. Es lo que recomienda OWASP.
- **Login:** si los datos están mal, siempre responde "Correo o contraseña incorrectos". Después de 5 intentos fallidos, el correo se bloquea 5 minutos.
- **JWT:** lo genera el backend al hacer login, firmado con una clave que está en el servidor (no en el código). Dura 60 minutos. En cada petición se revisa que sea válido y que la cuenta siga activa.
- **Permisos:** el registro siempre crea clientes. Solo el Administrador lista usuarios, cambia roles y desactiva cuentas. Un cliente solo puede ver y editar su propia cuenta, y solo ve sus propios pedidos. Solo el Administrador crea, edita y elimina productos; Administrador y Vendedor cambian el estado de los pedidos.
- **Errores:** 401 si no hay sesión o el token no es válido; 403 si no tiene permiso.

## Cómo ejecutarlo

En la EC2:

```bash
git clone https://github.com/Fabi-Hodi/sonidovivo-backend.git
cd sonidovivo-backend
cp .env.example .env      # completar con los datos del RDS
./mvnw clean package -DskipTests
set -a; source .env; set +a
java -jar target/sonidovivo-backend-0.1.0.jar
```

El `.env` tiene las claves y no se sube a GitHub. Al iniciar se crean las tablas y estas cuentas de prueba (contraseña: la de `DEMO_PASSWORD`):

- `fabian@sonidovivo.cl` y `jonathan@sonidovivo.cl`: Administrador
- `vendedor@sonidovivo.cl`: Vendedor
- `cliente@sonidovivo.cl`: Cliente

## Fuentes

- OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- Spring Security: https://docs.spring.io/spring-security/reference/
- JWT (RFC 7519): https://datatracker.ietf.org/doc/html/rfc7519


## Estado

| Funcionalidad | Diseñado | Implementado | Probado |
|---|---|---|---|
| Tabla de usuarios en PostgreSQL (RDS) | Sí | Sí | Sí (18-11-2026) |
| Inicio de sesión con JWT | Sí | Sí | Sí (18-11-2026) |
| Registro con rol Cliente asignado por el servidor | Sí | Sí | Sí (18-11-2026) |
| Listar usuarios (solo Administrador) | Sí | Sí | Sí (18-11-2026) |
| Modificar usuario | Sí | Sí | Sí (18-11-2026) |
| Eliminar (desactivar) usuario | Sí | Sí | Sí (18-11-2026) |
| Swagger de usuarios y autenticación | Sí | Sí | Sí (18-11-2026) |
| Validación de datos en el servidor (400) | Sí | Sí | Sí (20-11-2026) |
| Cambio de rol solo por el Administrador | Sí | Sí | Sí (20-11-2026) |
| 401 sin token o con token alterado | Sí | Sí | Sí (20-11-2026) |
| 401 con token vencido | Sí | Sí | No |
| 403 por rol insuficiente o cuenta de otro usuario | Sí | Sí | Sí (20-11-2026) |
| Login y registro desde el frontend | Sí | Sí | Sí (21-11-2026) |
| Gestión de usuarios desde el frontend | Sí | Sí | Sí (28-11-2026) |
| Catálogo (productos, categorías y marcas) | Sí | Sí | Sí (28-11-2026) |
| Pedidos con regla de stock (409) | Sí | Sí | Sí (28-11-2026) |
| Cambio de estado de pedidos (Administrador y Vendedor) | Sí | Sí | Sí (28-11-2026) |
