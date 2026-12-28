# Sistema de Gestión de Guías de Despacho

Aplicación backend en Spring Boot 3 con Java 21 para gestionar guías de despacho mediante una API REST. El sistema soporta persistencia con Spring Data JPA, generación automática de PDF, almacenamiento de archivos en AWS S3 y despliegue en contenedores Docker.

## Descripción

Este proyecto permite crear, actualizar, consultar y eliminar guías de despacho. Además, ofrece generación automática de archivos PDF, subida de los PDFs a AWS S3, descarga remota desde S3 y un historial de archivos generados con filtros avanzados.

## Tecnologías

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Data JPA Specifications
- H2 (desarrollo local)
- PostgreSQL (producción)
- AWS SDK v2 para S3
- Apache PDFBox
- Lombok
- Jakarta Validation
- Docker
- GitHub Actions

## Estructura del proyecto

- `com.transportista.guias.controller`
- `com.transportista.guias.service`
- `com.transportista.guias.service.impl`
- `com.transportista.guias.repository`
- `com.transportista.guias.entity`
- `com.transportista.guias.dto`
- `com.transportista.guias.exception`
- `com.transportista.guias.config`

## Endpoints

### Crear guía
POST `/guias`

- Crea una nueva guía de despacho.
- El campo `rutaArchivoS3` puede ser nulo inicialmente.

### Obtener todas las guías
GET `/guias`

- Recupera todas las guías existentes.

### Obtener guía por id
GET `/guias/{id}`

- Recupera los datos de una guía específica.

### Actualizar guía
PUT `/guias/{id}`

- Actualiza los datos de una guía existente.

### Eliminar guía
DELETE `/guias/{id}`

- Elimina una guía existente por su id.

### Buscar por transportista y fecha
GET `/guias/buscar?transportista={transportista}&fecha={fecha}`

- Busca guías por transportista y fecha exacta.

### Subir archivo PDF a AWS S3
POST `/guias/{id}/subir-s3`

- Busca la guía por su id.
- Genera un PDF simple usando Apache PDFBox.
- Sube el PDF a AWS S3.
- Guarda la key de S3 en `rutaArchivoS3`.
- Retorna la key y la URI de S3.

### Descargar archivo desde AWS S3
GET `/guias/{id}/descargar`

- Obtiene la ruta S3 asociada a la guía.
- Descarga el archivo desde AWS S3.
- Retorna el PDF como `application/pdf`.

### Historial de archivos generados
GET `/guias/historial`

- Devuelve solo las guías que tienen `rutaArchivoS3` no nula.
- Permite filtros opcionales combinables:
  - `transportista`
  - `fechaDesde`
  - `fechaHasta`
  - `estado`
- Retorna una lista de `GuiaResponseDTO`.

## Integración AWS S3

El sistema integra AWS S3 con AWS SDK v2 y utiliza `DefaultCredentialsProvider` para obtener credenciales desde el entorno de ejecución. El flujo en la aplicación es:

- Generación automática de PDF simple con Apache PDFBox cuando se invoca `/guias/{id}/subir-s3`.
- Subida del PDF generado a AWS S3.
- Almacenamiento de la ruta S3 en el campo `rutaArchivoS3` de la entidad `GuiaDespacho`.
- Descarga de archivos desde S3 mediante `/guias/{id}/descargar`.
- Estructura de carpetas de S3:
  - `año/transportista/nombreArchivo.pdf`
  - Ejemplo: `2026/Starken/guia001.pdf`

## Historial de archivos generados

El endpoint `/guias/historial` entrega el historial de archivos PDF generados y subidos a S3 usando consultas en la base de datos:

- Incluye únicamente registros con `rutaArchivoS3` no nula.
- Filtros dinámicos en el repositorio con Spring Data JPA Specifications.
- Filtros opcionales combinables:
  - `transportista`
  - `fechaDesde`
  - `fechaHasta`
  - `estado`
- No realiza filtrado en memoria.

## Docker y CI/CD

El proyecto cuenta con:

- `Dockerfile` multi-stage para construir la imagen del proyecto con Maven y ejecutar el JAR en OpenJDK 21.
- Workflow de GitHub Actions para compilar, construir imagen Docker, publicar y desplegar en EC2.
- Despliegue remoto mediante SSH a una instancia Ubuntu en AWS EC2.

## Configuración PostgreSQL

Para usar PostgreSQL en producción, configure en `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/guiasdb
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        format_sql: true
```

Asegúrate de crear la base de datos `guiasdb` antes de arrancar la aplicación.

## Configuración AWS

Agregar en `src/main/resources/application.yml`:

```yaml
aws:
  region: us-east-1
  s3:
    bucket: nombre-del-bucket
```

Las credenciales AWS deben proporcionarse con `DefaultCredentialsProvider`, por ejemplo:

- Variables de entorno:
  - `AWS_ACCESS_KEY_ID`
  - `AWS_SECRET_ACCESS_KEY`
- Archivo `~/.aws/credentials`
- Perfil AWS con `AWS_PROFILE`
- IAM role en la instancia EC2

## Funcionalidades principales

- Gestión de guías de despacho con CRUD completo.
- Persistencia con Spring Data JPA.
- Generación automática de archivos PDF con Apache PDFBox.
- Subida de PDF a AWS S3 usando AWS SDK v2.
- Descarga de archivos PDF desde S3.
- Historial de archivos generados con filtros dinámicos.
- Despliegue Dockerizado y CI/CD con GitHub Actions.
- Arquitectura limpia con capas Controller → Service → Repository.
