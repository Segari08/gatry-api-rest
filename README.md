# Gatry API REST

API REST para el registro y autenticación de usuarios del sistema Gatry, desarrollada con Spring Boot y MySQL.

## 1. Descripción del proyecto

Este proyecto implementa servicios web REST que permiten registrar nuevos usuarios e iniciar sesión mediante la validación de sus credenciales.

El sistema asigna automáticamente el rol `CLIENTE` durante el registro público y utiliza el algoritmo BCrypt para proteger las contraseñas almacenadas en la base de datos.

## 2. Tecnologías utilizadas

- Java 21
- Spring Boot 4.1.1
- Spring Data JPA
- Spring Web MVC
- Spring Validation
- Spring Security Crypto (BCrypt)
- MySQL 8
- Maven

## 3. Funcionalidades

- Registro de usuarios.
- Asignación automática del rol CLIENTE.
- Validación de nombres de usuario duplicados.
- Cifrado de contraseñas mediante BCrypt.
- Autenticación de usuarios.
- Validación del estado de la cuenta.
- Respuestas HTTP según el resultado de las operaciones.

## 4. Requisitos previos

Para ejecutar el proyecto se necesita:

- Java JDK 21.
- MySQL 8 o superior.
- Maven (también se incluye Maven Wrapper).
- Git.

## 5. Configuración de la base de datos

La aplicación utiliza la base de datos `gatry_db`.

Antes de ejecutar el proyecto, es necesario contar con las tablas `Usuario` y `Rol`, de acuerdo con el modelo de datos de Gatry.

La tabla `Rol` debe contener, como mínimo, los siguientes registros:

| id_rol | nombre_rol |
|---|---|
| 1 | ADMINISTRADOR |
| 2 | TECNICO |
| 3 | CLIENTE |

La tabla `Usuario` debe disponer de los campos utilizados por la entidad correspondiente, incluyendo `id_usuario`, `id_rol`, `nombre_usuario`, `contrasena` y `estado`.

**Importante:** Hibernate está configurado con `ddl-auto=none`, por lo que no crea ni modifica automáticamente las tablas.

## 6. Variables de entorno

La conexión a MySQL utiliza las siguientes variables de entorno:

- `GATRY_API_DB_USER`: usuario de conexión a MySQL.
- `GATRY_API_DB_PASSWORD`: contraseña del usuario de conexión.

Estas variables deben configurarse en el entorno antes de iniciar la aplicación.

No se deben publicar contraseñas ni credenciales reales en el repositorio.

## 7. Servicios REST disponibles

La API utiliza el puerto `8081` y expone los siguientes endpoints:

### 7.1. Registro de usuarios

**Método:** POST

**Endpoint:** `/api/auth/registro`

Permite registrar un nuevo usuario. El sistema asigna automáticamente el rol `CLIENTE` y almacena la contraseña cifrada mediante BCrypt.

**Ejemplo de solicitud:**

```json
{
  "nombreUsuario": "cliente_prueba",
  "contrasena": "GatryPrueba2026"
}
```

**Respuesta exitosa (HTTP 201):**

```json
{
  "mensaje": "Usuario registrado correctamente",
  "nombreUsuario": "cliente_prueba",
  "nombreRol": "CLIENTE"
}
```

**Posibles respuestas:**

| Código HTTP | Descripción |
|---|---|
| 201 | Usuario registrado correctamente |
| 400 | Datos de entrada inválidos |
| 409 | El nombre de usuario ya está registrado |
| 500 | El rol CLIENTE no está configurado |

### 7.2. Autenticación de usuarios

**Método:** POST

**Endpoint:** `/api/auth/login`

Permite validar las credenciales de un usuario registrado. La contraseña ingresada se compara con el hash almacenado mediante BCrypt. También se verifica que la cuenta esté activa.

**Ejemplo de solicitud:**

```json
{
  "nombreUsuario": "cliente_prueba",
  "contrasena": "GatryPrueba2026"
}
```

**Respuesta exitosa (HTTP 200):**

```json
{
  "mensaje": "Autenticación exitosa",
  "nombreUsuario": "cliente_prueba",
  "nombreRol": "CLIENTE"
}
```

**Posibles respuestas:**

| Código HTTP | Descripción |
|---|---|
| 200 | Autenticación exitosa |
| 400 | Datos de entrada inválidos |
| 401 | Credenciales incorrectas |
| 403 | La cuenta no está activa |

## 8. Ejecución del proyecto

Para iniciar la aplicación desde una terminal, primero se deben configurar las variables de entorno de conexión a MySQL.

Después, ubicarse en la carpeta raíz del proyecto y ejecutar:

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en:

`http://localhost:8081`

## 9. Ejecución de pruebas

Para ejecutar las pruebas automatizadas se utiliza el siguiente comando:

```bash
./mvnw clean test
```

Las pruebas verifican:

- Carga del contexto de Spring Boot.
- Inicio de sesión con credenciales correctas.
- Rechazo de contraseñas incorrectas.
- Registro de usuarios con el rol CLIENTE y contraseña cifrada.
- Rechazo del registro de usuarios duplicados.

## 10. Estructura del proyecto

```text
gatry-api-rest/
├── src/
│   ├── main/
│   │   ├── java/com/gatry/api/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── GatryApiRestApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/gatry/api/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 11. Repositorio

Código fuente disponible en GitHub:

https://github.com/Segari08/gatry-api-rest

## 12. Autor

Proyecto desarrollado como parte de las actividades de formación del programa Análisis y Desarrollo de Software (ADSO) del SENA.
