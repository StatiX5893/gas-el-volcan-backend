#  Gas El Volcán - Backend

## Evaluación Final Transversal

- [Presentación final con evidencias](./Gas_El_Volcan_Presentacion_EFT_con_Evidencias.pptx)
- [Especificación de requisitos del sistema, revisión 4.0 EFT](./ERS_Gas_El_Volcan_Revision_4_0_EFT.docx)

## Descripción del proyecto

Gas El Volcán es un sistema web orientado a la gestión
y distribución de gas licuado de petróleo (GLP).

El backend se encarga de procesar las solicitudes del
frontend, administrar la lógica de negocio, gestionar
la persistencia de datos y proporcionar servicios
mediante una API REST.

El proyecto fue desarrollado en el contexto de la
asignatura Desarrollo Fullstack II de Duoc UC.

##  Objetivos del proyecto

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

##  Arquitectura del sistema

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

##  Estructura del proyecto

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

##  Instalación y ejecución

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
$env:SPRING_DATASOURCE_USERNAME = 'gasapp'
$clave = Read-Host 'Contraseña de MySQL' -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $clave).Password

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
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


### Arranque conjunto en Windows

1. Inicia MySQL y verifica que exista la base `gas_el_volcan`. Configura una cuenta local de MySQL con permisos sobre ese esquema.
2. Abre PowerShell en la carpeta interna del backend que contiene `pom.xml` y `mvnw.cmd`. Configura las variables con el ejemplo anterior y ejecuta el comando de inicio.
3. Espera el mensaje de arranque en el puerto **8080** y verifica que responda el [catálogo de la API](http://localhost:8080/api/v1/productos).
4. En otra terminal, inicia Vite siguiendo el [README del frontend](https://github.com/StatiX5893/gas-el-volcan-frontend/blob/main/README.md).

Si reutilizas una base con la columna de categoría anterior, respáldala y revisa `migracion_categorias.sql`. Si Hibernate ya creó `categoria_id` en un arranque anterior, revisa las columnas actuales antes de aplicar el script. Los productos existentes deben apuntar a categorías válidas.

##  Configuración de la base de datos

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

##  Seguridad

El backend incorpora tecnologías de seguridad para
la protección de los recursos del sistema:

- Spring Security.
- Autenticación mediante JWT.
- OAuth2 Resource Server.
- Validación de datos.
- Variables de entorno para información confidencial.

##  Pruebas

Para ejecutar las pruebas del proyecto en Windows:

```powershell
.\mvnw.cmd test
```

##  Integración con el frontend

El backend proporciona servicios REST para la
comunicación con la interfaz web del sistema.

URL base del backend:

```text
http://localhost:8080
```

La integración permite enviar y recibir información
mediante solicitudes HTTP en formato JSON.

## Verificación realizada para la transversal

### Pruebas unitarias del frontend

Jasmine y Karma ejecutaron **35 pruebas con Microsoft Edge Headless**. Todas pasaron. El reporte de Istanbul se generó en `coverage/index.html`.

| Métrica | Cobertura |
| --- | ---: |
| Sentencias | 75,19 % |
| Ramas | 61,53 % |
| Funciones | 72,56 % |
| Líneas | 76,75 % |

### API REST con Swagger

1. Abrir [Swagger UI](http://localhost:8080/swagger-ui/index.html). La consulta pública `GET /api/v1/productos` devolvió **HTTP 200** y el catálogo en JSON.
2. Iniciar sesión con una cuenta Administrador en `POST /api/v1/auth/login`. Copiar el campo `token` y pegarlo en **Authorize**, dentro de `bearerAuth`.
3. Para actualizar, ejecutar `PUT /api/v1/productos/{id}` con los datos completos del producto. La actualización autenticada en `PUT /api/v1/productos/1` devolvió **HTTP 200**.

### Recorrido de compra y reparto

1. Entrar como Cliente, añadir un producto con stock y completar la compra con **Efectivo al recibir**.
2. Guardar el número que aparece en el comprobante. Desde **Administración → Pedidos**, asignar el pedido a una cuenta Repartidor.
3. Iniciar sesión como Repartidor y avanzar el pedido por **En preparación**, **En camino** y **Entregado**.
4. Volver a entrar como Cliente y verificar el mismo pedido en **Mis pedidos**.

La prueba siguió el pedido **PED-000001**, por un cilindro GLP de 5 kg de **$6.500**. El pedido se registró como pendiente y el cliente comprobó el estado **Entregado** después de la actualización del repartidor.

##  Información académica

- Institución: Duoc UC.
- Carrera: Ingeniería en Informática.
- Asignatura: Desarrollo Fullstack II.
- Evaluación: Evaluación Parcial 3 y Evaluación Final Transversal.
- Proyecto: Gas El Volcán.
- Año: 2026.

##  Desarrollador

- GitHub: [StatiX5893](https://github.com/StatiX5893)

##  Estado del proyecto

En desarrollo académico.

---

**Gas El Volcán © 2026 | Duoc UC**
