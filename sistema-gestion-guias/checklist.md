# Checklist de Evidencias para Evaluación

Este checklist está diseñado para la entrega académica del proyecto "Sistema de Gestión de Guías de Despacho".

## Documentación

- [x] `README.md` con descripción detallada del proyecto.
- [x] `architecture.md` explicando la arquitectura del sistema.
- [x] `deployment.md` con pasos de despliegue en EC2 + Docker + GitHub Actions.
- [x] `architecture-diagram.md` con diagrama Mermaid de la arquitectura.
- [x] `checklist.md` con evidencias de evaluación.

## Funcionalidades REST

- [x] `POST /guias` crea guías de despacho.
- [x] `GET /guias` lista todas las guías.
- [x] `GET /guias/{id}` obtiene una guía por id.
- [x] `PUT /guias/{id}` actualiza una guía existente.
- [x] `DELETE /guias/{id}` elimina una guía.
- [x] `GET /guias/buscar` busca guías por transportista y fecha.
- [x] `POST /guias/{id}/subir-s3` genera PDF y sube a S3.
- [x] `GET /guias/{id}/descargar` descarga el PDF desde S3.
- [x] `GET /guias/historial` retorna historial de archivos generados.

## Integración Cloud Native

- [x] Dockerfile multi-stage para construcción y runtime.
- [x] Workflow GitHub Actions para build, docker push y despliegue.
- [x] Uso de AWS SDK v2 y DefaultCredentialsProvider.
- [x] Uso de JPA Specifications para filtrado eficiente en historial.
- [x] Despliegue remoto en EC2 con SSH y Docker.

## Infraestructura y despliegue

- [x] Instancia EC2 Ubuntu preparada con Docker.
- [x] Secrets de GitHub configurados: `DOCKERHUB_USERNAME`, `DOCKERHUB_PASSWORD`, `DOCKERHUB_IMAGE_NAME`, `EC2_HOST`, `EC2_USER`, `EC2_KEY`.
- [x] Aplicación corriendo en contenedor Docker en `8080`.
- [x] Nuevo despliegue con cada push a `main`.

## Soporte de datos

- [x] H2 configurado para desarrollo local.
- [x] PostgreSQL documentado para producción.
- [x] `rutaArchivoS3` solo para guías con archivo en S3.
- [x] Estructura de almacenamiento S3 por `año/transportista/nombreArchivo.pdf`.

## Verificación

- [x] Compilación Maven exitosa.
- [x] Generación de JAR válido.
- [x] Imagen Docker construible y ejecutable.
- [x] Endpoints REST accesibles.
- [x] Flujo S3 upload/download funcionando.
