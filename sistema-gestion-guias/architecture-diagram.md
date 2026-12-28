# Diagrama de Arquitectura (Mermaid)

```mermaid
flowchart LR
  Client[Cliente REST] -->|HTTP| Controller[Spring Boot Controller]
  Controller --> Service[Service Layer]
  Service --> Repository[Repository / JPA]
  Repository --> Database[(H2 / PostgreSQL)]
  Service -->|PDFBox| PDF[Generación PDF]
  Service -->|AWS SDK v2| S3[AWS S3 Bucket]
  S3 -->|Archivos| Storage[(Bucket S3)]

  subgraph CI/CD
    Actions[GitHub Actions]
    Actions -->|Build/Push| DockerHub[Docker Hub / Container Registry]
    Actions -->|SSH deploy| EC2[EC2 Ubuntu]
  end

  EC2 -->|Docker run| Container[Aplicación Dockerizada]
  Container --> Service
```
```