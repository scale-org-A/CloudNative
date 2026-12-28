# Arquitectura del Sistema

Este documento describe la arquitectura del proyecto "Sistema de Gestión de Guías de Despacho".

## Visión general

La aplicación es un backend REST desarrollado en Spring Boot 3 con Java 21. Su arquitectura está organizada en capas claras y sigue un patrón de responsabilidad única entre:

- Controller
- Service
- Repository
- Config

La aplicación ofrece:

- API REST para CRUD de guías de despacho
- Generación de archivos PDF con Apache PDFBox
- Integración con AWS S3 para almacenamiento de documentos
- Persistencia en base de datos con Spring Data JPA
- Historial de archivos generados con filtros dinámicos

## Componentes principales

### Controller

Los controladores exponen los endpoints REST:

- `POST /guias`
- `GET /guias`
- `GET /guias/{id}`
- `PUT /guias/{id}`
- `DELETE /guias/{id}`
- `GET /guias/buscar`
- `POST /guias/{id}/subir-s3`
- `GET /guias/{id}/descargar`
- `GET /guias/historial`

### Service

La capa de servicio orquesta la lógica de negocio y delega en el repositorio y en el servicio de S3. Se encarga de:

- Validar y transformar DTOs
- Guardar y actualizar entidades `GuiaDespacho`
- Generar PDF temporal cuando se sube a S3
- Construir consultas dinámicas para historial con filtros

### Repository

La capa de persistencia usa Spring Data JPA y Specifications para ejecutar consultas en la base de datos:

- `GuiaDespachoRepository` extiende `JpaRepository` y `JpaSpecificationExecutor`
- `GuiaDespachoSpecification` define criterios de búsqueda reutilizables

### AWS S3

- `S3Config` configura el cliente de AWS SDK v2 con `DefaultCredentialsProvider`
- `S3Service` define la interfaz para subir, descargar, actualizar y eliminar archivos
- `S3ServiceImpl` implementa las operaciones de S3 usando `S3Client`

## Flujo de operación

1. El cliente hace request al endpoint REST.
2. El controller recibe la petición y la delega al service.
3. El service maneja la lógica de negocio.
4. El repository persiste o consulta la entidad.
5. En operaciones de archivo, el servicio de S3 interactúa con AWS S3.
6. La respuesta es devuelta al cliente.

## Persistencia

- En desarrollo se usa H2 en memoria.
- En entornos reales se puede usar PostgreSQL.
- La entidad principal es `GuiaDespacho`.

## Docker y CI/CD

- Se construye una imagen Docker multi-stage con Maven y OpenJDK 21.
- El despliegue se realiza con GitHub Actions y SSH hacia AWS EC2.

## Diseño Cloud Native

- Arquitectura modular y desacoplada.
- Aplicación empacada en contenedor para despliegue reproducible.
- Uso de credenciales gestionadas vía `DefaultCredentialsProvider`.
- Historial y consultas eficientes con JPA Specifications.
