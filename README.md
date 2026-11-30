# gas-el-volcan-backend

# 🔥 Gas El Volcán - Backend

## 📋 Descripción del proyecto

Gas El Volcán es un sistema web orientado a la gestión
y distribución de gas licuado de petróleo (GLP).

El backend se encarga de procesar las solicitudes del
frontend, administrar la lógica de negocio, gestionar
la persistencia de datos y proporcionar servicios
mediante una API REST.

El proyecto fue desarrollado en el contexto de la
asignatura Desarrollo Fullstack II de Duoc UC.

## 🎯 Objetivos del proyecto

- Digitalizar los procesos de gestión de la empresa.
- Facilitar la administración de productos y pedidos.
- Mejorar la gestión de usuarios y clientes.
- Proporcionar una API REST para el frontend.
- Implementar mecanismos de seguridad y autenticación.
- Garantizar la persistencia de la información.

## 🛠️ Tecnologías utilizadas

| Tecnología | Descripción |
|---|---|
| Java 17 | Lenguaje de programación |
| Spring Boot 4.2.0 | Framework backend |
| Spring Security | Seguridad y autenticación |
| JWT | Autenticación mediante tokens |
| Spring Data JPA | Persistencia de datos |
| Hibernate | Mapeo objeto-relacional |
| MySQL | Base de datos relacional |
| Maven | Gestión de dependencias |
| Swagger / OpenAPI | Documentación de APIs |
| Git y GitHub | Control de versiones |

## 🏗️ Arquitectura del sistema

El sistema utiliza una arquitectura cliente-servidor,
separando el frontend, el backend y la base de datos.

```text
Frontend
    |
    | HTTP / JSON
    v
Backend - Spring Boot
    |
    | JPA / Hibernate
    v
Base de datos MySQL
```

## 📁 Estructura del proyecto

```text
gas-el-volcan-backend/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## ⚙️ Requisitos de instalación

Para ejecutar el proyecto se necesita:

- Java JDK 17.
- MySQL Server.
- Git.
- Visual Studio Code o IntelliJ IDEA.
- Maven o Maven Wrapper.

## 🚀 Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/StatiX5893/gas-el-volcan-backend.git
```

### 2. Ingresar a la carpeta del proyecto

```bash
cd gas-el-volcan-backend
```

### 3. Crear la base de datos

Ejecutar en MySQL:

```sql
CREATE DATABASE IF NOT EXISTS gas_el_volcan;

CREATE USER IF NOT EXISTS 'gasapp'@'localhost'
IDENTIFIED BY 'TU_CONTRASEÑA';

GRANT ALL PRIVILEGES ON gas_el_volcan.*
TO 'gasapp'@'localhost';

FLUSH PRIVILEGES;
```

### 4. Configurar las variables de entorno

Desde PowerShell en Windows:

```powershell
$env:DB_PASSWORD="TU_CONTRASEÑA"
$env:JWT_SECRET="TU_CLAVE_SECRETA_SEGURA"
```

La clave JWT debe cumplir los requisitos de longitud
y formato establecidos por la configuración de seguridad.

No se deben publicar contraseñas ni claves secretas
en GitHub.

### 5. Ejecutar el backend

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

El servidor estará disponible en:

http://localhost:8080

## 🗄️ Configuración de la base de datos

| Parámetro | Valor |
|---|---|
| Motor | MySQL |
| Servidor | localhost |
| Puerto MySQL | 3306 |
| Base de datos | gas_el_volcan |
| Usuario | gasapp |
| Puerto Backend | 8080 |

Hibernate está configurado para actualizar la
estructura de la base de datos automáticamente.

## 📡 API REST

La comunicación entre el frontend y el backend se
realiza mediante solicitudes HTTP y datos en formato JSON.

Los principales métodos HTTP utilizados en una API REST son:

| Método | Función |
|---|---|
| GET | Consultar información |
| POST | Registrar información |
| PUT | Actualizar información |
| DELETE | Eliminar información |

## 📚 Documentación de APIs

El proyecto incorpora Swagger y OpenAPI para facilitar
la documentación y las pruebas de los servicios REST.

Ruta predeterminada de Swagger:

http://localhost:8080/swagger-ui/index.html

Documentación OpenAPI:

http://localhost:8080/v3/api-docs

## 🔐 Seguridad

El backend incorpora tecnologías de seguridad para
la protección de los recursos del sistema:

- Spring Security.
- Autenticación mediante JWT.
- OAuth2 Resource Server.
- Validación de datos.
- Variables de entorno para información confidencial.

## 🧪 Pruebas

Para ejecutar las pruebas del proyecto en Windows:

```powershell
.\mvnw.cmd test
```

## 🔄 Integración con el frontend

El backend proporciona servicios REST para la
comunicación con la interfaz web del sistema.

URL base del backend:

```text
http://localhost:8080
```

La integración permite enviar y recibir información
mediante solicitudes HTTP en formato JSON.

## 🎓 Información académica

- Institución: Duoc UC.
- Carrera: Ingeniería en Informática.
- Asignatura: Desarrollo Fullstack II.
- Evaluación: Evaluación Parcial 3.
- Proyecto: Gas El Volcán.
- Año: 2026.

## 👨‍💻 Desarrollador

- GitHub: [StatiX5893](https://github.com/StatiX5893)

## 📌 Estado del proyecto

En desarrollo académico.

---

**Gas El Volcán © 2026 | Duoc UC**
