# Sonido Vivo - Backend

API REST del sistema **Sonido Vivo**, tienda en línea de instrumentos musicales, equipos de sonido y accesorios. Proyecto desarrollado para el Examen Final Transversal (EFT) de la asignatura **DSY1104 Desarrollo Fullstack II** (Caso asignado: *Forma B – Tienda Sonido Vivo*).

- **Integrantes:** Fabián Muñoz, Jonathan Pozo
- **Sección:** DSY1104-005D
- **Repositorio Frontend:** https://github.com/Fabi-Hodi/sonidoVivoV2.git
- **Documentación viva de la API (Swagger UI):** http://54.221.79.211:8080/swagger-ui.html
- **Carpeta de documentación (Google Drive):** 

## Tecnologías

- **Java 21** y **Spring Boot 3.5**
- **Spring Security + JWT (HS256)** con renovación periódica y control de acceso por roles
- **PostgreSQL 17 en Amazon RDS** con Spring Data JPA
- **Springdoc OpenAPI / Swagger UI** para documentación interactiva y pruebas de contratos
- **AWS EC2 (Ubuntu 24.04)** con IP elástica fija

La base de datos está alojada en Amazon RDS de forma privada (sin acceso público; solo acepta conexiones desde la instancia EC2 del backend) para asegurar la persistencia independiente del servidor de aplicaciones.

## Modelo de Base de Datos

Tablas principales del sistema:

- `rol`: `ADMINISTRADOR`, `VENDEDOR` y `CLIENTE`.
- `usuario`: nombre, correo (único), contraseña encriptada con BCrypt, fecha de nacimiento, dirección, estado activo y rol asignado.
- `categoria` y `marca`: clasificación y catálogo maestro de instrumentos.
- `producto`: código único (ej. `GA001`), nombre, marca, modelo, descripción, precio, stock, imagen, categoría y estado activo.
- `tipo_entrega`: `RETIRO` (retiro en tienda) o `DOMICILIO` (despacho a domicilio).
- `pedido`: cliente, fecha, estado (`PENDIENTE`, `PAGADO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`), tipo de entrega, dirección de despacho, código de seguimiento (`SV-AAAA-NNNNNN`) y total.
- `detalle_pedido`: productos asociados a cada orden con cantidad, precio unitario y subtotal.
- `pago`: registro simulado de cobro (últimos 4 dígitos de tarjeta, monto, estado y fecha).
- `historial_estado`: auditoría de cada transición de estado de un pedido con fecha y usuario responsable.

Al eliminar un usuario o un producto se aplica **eliminación lógica** (`activo = false`) para conservar la integridad referencial de los pedidos históricos. Al arrancar por primera vez, `DataInitializer` carga los roles, tipos de entrega, cuentas de demostración y el catálogo inicial (`src/main/resources/data/productos.json` con 51 productos en 10 categorías). El script SQL de referencia se encuentra en `db/01_modelo_referencia.sql`.

**Reglas de negocio principales:**
- Un pedido no puede superar el stock disponible: el servidor bloquea los registros en transacción, valida disponibilidad y responde `409 Conflict` si falta inventario. Al confirmar la compra se descuenta el stock, y al cancelar se restituye automáticamente.
- No se permite eliminar una categoría que tenga productos asociados (`409 Conflict`).
- Al marcar un pedido con despacho a domicilio como `ENVIADO`, el servidor genera automáticamente un código de seguimiento único con formato `SV-AAAA-NNNNNN`.

## Estructura del Proyecto

```text
src/main/java/cl/duoc/sonidovivo/
├── config/       Configuración de Spring Security, CORS, OpenAPI/Swagger y carga inicial (DataInitializer)
├── controller/   Controladores REST (/auth, /usuarios, /productos, /categorias, /marcas, /pedidos, /reportes)
├── dto/          Objetos de transferencia de datos (Request/Response) y validaciones Jakarta
├── exception/    Manejo global de excepciones (GlobalExceptionHandler) con respuestas JSON uniformes
├── model/        Entidades JPA mapeadas a PostgreSQL
├── repository/   Interfaces Spring Data JPA con consultas personalizadas
├── security/     Filtro JWT, generación/validación de tokens y control de intentos fallidos
└── service/      Lógica de negocio transaccional y reglas del dominio
```

## Endpoints de la API (`/api/v1`)

| Método | Ruta | Permiso | Módulo / Pantalla |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Público | Crear cuenta |
| `POST` | `/api/v1/auth/login` | Público | Iniciar sesión |
| `POST` | `/api/v1/auth/refresh` | Con sesión | Renovación automática de JWT |
| `GET` | `/api/v1/auth/me` | Con sesión | Verificación de sesión / Perfil |
| `GET` | `/api/v1/usuarios` | Administrador | Administración de usuarios |
| `GET` | `/api/v1/usuarios/{id}` | Administrador o mismo usuario | Mi Perfil |
| `POST` | `/api/v1/usuarios` | Administrador | Crear usuario con rol |
| `PUT` | `/api/v1/usuarios/{id}` | Administrador o mismo usuario | Editar usuario / Mi Perfil |
| `PATCH` | `/api/v1/usuarios/{id}/rol` | Administrador | Cambiar rol de usuario |
| `DELETE` | `/api/v1/usuarios/{id}` | Administrador | Desactivar usuario |
| `PATCH` | `/api/v1/usuarios/{id}/reactivar` | Administrador | Reactivar usuario |
| `GET` | `/api/v1/categorias` | Público | Inicio, Catálogo, Panel |
| `POST` | `/api/v1/categorias` | Administrador | Panel (Gestión de categorías) |
| `PUT` | `/api/v1/categorias/{id}` | Administrador | Panel (Gestión de categorías) |
| `DELETE` | `/api/v1/categorias/{id}` | Administrador | Panel (Gestión de categorías) |
| `GET` | `/api/v1/marcas` | Público | Agregar y editar producto |
| `GET` | `/api/v1/productos` (`?categoriaId=`) | Público | Inicio (Destacados) y Catálogo |
| `GET` | `/api/v1/productos/{id}` | Público | Detalle de producto |
| `GET` | `/api/v1/productos/codigo/{codigo}` | Público | Detalle de producto |
| `POST` | `/api/v1/productos` | Administrador | Agregar producto |
| `PUT` | `/api/v1/productos/{id}` | Administrador | Editar producto |
| `PATCH` | `/api/v1/productos/{id}/stock` | Administrador o Vendedor | Reposición de stock |
| `DELETE` | `/api/v1/productos/{id}` | Administrador | Eliminar producto (lógico) |
| `GET` | `/api/v1/pedidos/tipos-entrega` | Público | Checkout / Pago |
| `POST` | `/api/v1/pedidos` | Con sesión | Confirmar compra |
| `GET` | `/api/v1/pedidos` (`?cliente=`) | Con sesión (Cliente: solo suyos) | Mis pedidos / Gestión pedidos |
| `GET` | `/api/v1/pedidos/{id}` | Dueño, Administrador o Vendedor | Detalle y Comprobante |
| `GET` | `/api/v1/pedidos/{id}/historial` | Dueño, Administrador o Vendedor | Historial de cambios de estado |
| `PATCH` | `/api/v1/pedidos/{id}/estado` | Administrador o Vendedor | Actualizar estado de pedido |
| `PATCH` | `/api/v1/pedidos/{id}/cancelar` | Dueño (solo si está `PENDIENTE`) | Cancelar pedido |
| `GET` | `/api/v1/reportes/stock-critico` | Administrador o Vendedor | Panel (Stock crítico) |
| `GET` | `/api/v1/reportes/ventas` | Administrador | Panel (Resumen de ventas) |

**Pruebas en Swagger:** Abrir http://54.221.79.211:8080/swagger-ui.html, ejecutar `POST /api/v1/auth/login`, copiar el `accessToken` devuelto, presionar el botón **Authorize** en la parte superior derecha y pegarlo. También se incluye una colección de pruebas en `postman/SonidoVivo.postman_collection.json`.

## Seguridad

- **Contraseñas:** Almacenadas mediante hash **BCrypt** con factor de costo 12. Ningún endpoint devuelve contraseñas ni hashes.
- **Protección contra fuerza bruta:** Ante credenciales inválidas responde con mensaje genérico `401 Unauthorized`. Tras 5 intentos fallidos consecutivos, bloquea el correo por 5 minutos (`429 Too Many Requests`).
- **Tokens JWT:** Firmados con algoritmo HS256 mediante clave secreta configurada por variable de entorno. Tienen vigencia de 60 minutos y se renuevan automáticamente cada 30 minutos mediante `/auth/refresh`.
- **Control de acceso por rol:** Validado en el servidor en cada petición (`@PreAuthorize`), restringiendo recursos ajenos con `403 Forbidden` (por ejemplo, consulta de comprobantes de otro cliente).

## Cómo ejecutar el proyecto

### Requisitos previos
- Java 21 (JDK)
- PostgreSQL 17 (local o instancia Amazon RDS)

### Ejecución en servidor (EC2) o entorno local

```bash
git clone [https://github.com/Fabi-Hodi/sonidovivo-backend.git](https://github.com/Fabi-Hodi/sonidovivo-backend.git)
cd sonidovivo-backend
cp .env.example .env      # Configurar credenciales de PostgreSQL, JWT_SECRET, CORS_ORIGINS y DEMO_PASSWORD
./mvnw clean package -DskipTests
set -a; source .env; set +a
java -jar target/sonidovivo-backend-0.1.0.jar
```

> **Nota:** El archivo `.env` contiene secretos y está excluido del repositorio mediante `.gitignore`.

### Cuentas de demostración contraseña: Demo2026!
- **Administradores:** `fabian@sonidovivo.cl` / `jonathan@sonidovivo.cl`
- **Vendedor:** `vendedor@sonidovivo.cl`
- **Cliente:** `cliente@sonidovivo.cl`

## Estado de Implementación (Cierre EFT)

| Funcionalidad | Diseñado | Implementado | Probado |
| :--- | :---: | :---: | :---: |
| Modelo relacional en PostgreSQL (RDS) y carga inicial | Sí | Sí | Sí |
| Autenticación JWT, bloqueo por intentos y `/auth/refresh` | Sí | Sí | Sí |
| Gestión de usuarios, cambio de roles y eliminación lógica | Sí | Sí | Sí |
| Gestión de perfil propio (`GET/PUT /usuarios/{id}`) | Sí | Sí | Sí |
| Catálogo de productos, destacados y reposición de stock | Sí | Sí | Sí |
| CRUD completo de categorías con validación de integridad (`409`) | Sí | Sí | Sí |
| Flujo de pedidos, control de stock (`409`) y comprobante seguro (`403`) | Sí | Sí | Sí |
| Historial de estados y código de seguimiento (`SV-AAAA-NNNNNN`) | Sí | Sí | Sí |
| Filtro de pedidos por nombre de cliente (`?cliente=`) | Sí | Sí | Sí |
| Reportes de stock crítico y ventas por período | Sí | Sí | Sí |
| Documentación OpenAPI / Swagger UI actualizada | Sí | Sí | Sí |
