# Deployment Cloud Native

Este documento contiene los pasos de despliegue del proyecto "Sistema de Gestión de Guías de Despacho" en AWS EC2 con Docker y GitHub Actions.

## Requisitos previos

- Repositorio GitHub del proyecto.
- Instancia Ubuntu en AWS EC2 con Docker instalado.
- Acceso SSH a la instancia EC2.
- Imagen Docker publicada en Docker Hub o GitHub Container Registry.
- Secrets configurados en GitHub.

## Secrets de GitHub necesarios

En el repositorio GitHub, configure los siguientes secrets:

- `DOCKERHUB_USERNAME` - usuario de Docker Hub.
- `DOCKERHUB_PASSWORD` - contraseña o token de Docker Hub.
- `DOCKERHUB_IMAGE_NAME` - nombre completo del repositorio de imagen, por ejemplo `usuario/sistema-gestion-guias`.
- `EC2_HOST` - IP pública o DNS de la instancia EC2.
- `EC2_USER` - usuario SSH de la instancia EC2 (por ejemplo `ubuntu`).
- `EC2_KEY` - llave privada SSH en formato PEM.

## Preparación de EC2

1. Inicie una instancia Ubuntu en AWS EC2.
2. Configure un grupo de seguridad que permita al menos el puerto `22` (SSH) y `8080` (aplicación).
3. Instale Docker:

```bash
sudo apt update
sudo apt install -y docker.io
sudo usermod -aG docker $USER
```

4. Reinicie la sesión SSH para aplicar el grupo de Docker.

## Configuración del pipeline

El archivo de workflow de GitHub Actions (`.github/workflows/deploy.yml`) realiza:

- `checkout` del repositorio.
- configuración de JDK 21.
- cache de dependencias Maven.
- build del proyecto con `mvn -B clean package -DskipTests`.
- login a Docker Hub.
- build y push de la imagen Docker.
- conexión por SSH a EC2 para actualizar el contenedor.

## Ejecución de despliegue

1. Haga push a la rama `main`.
2. GitHub Actions compilará el proyecto y publicará la imagen Docker.
3. El workflow SSH conectará a la instancia EC2 y ejecutará los pasos:
   - `docker stop sistema-gestion-guias-app` si existe.
   - `docker rm sistema-gestion-guias-app` si existe.
   - `docker pull <imagen>`.
   - `docker run -d --name sistema-gestion-guias-app --restart unless-stopped -p 8080:8080 <imagen>:latest`.

## Verificación

En el navegador o con `curl`, verifique el endpoint raíz:

```bash
curl http://<EC2_HOST>:8080/guias
```

## Actualización de la aplicación

Cada push a `main` disparará el pipeline y desplegará una nueva versión del contenedor.

## Consideraciones de seguridad

- No incluir secretos en el repositorio.
- Usar `DefaultCredentialsProvider` en la aplicación para AWS S3.
- Asegurarse de que la llave privada SSH esté protegida.

## Notas adicionales

- El proyecto está empaquetado como JAR ejecutable.
- El contenedor escucha en el puerto `8080`.
- El despliegue automático se apoya en Docker y SSH.
