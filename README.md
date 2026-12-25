# Sistema de Gestión de Colecciones

## Desarrollo de Software Web II - Examen Transversal

**Institución:** IPSS

**Integrantes:**

- Lukas Covarrubias
- Sebastián Morales

## Descripción

Aplicación basada en una API REST para administrar álbumes
coleccionables, gestionar láminas, controlar existencias,
identificar faltantes y repetidas, almacenar fotografías
y mantener un historial de modificaciones.

El proyecto utiliza una arquitectura por capas y persistencia
relacional mediante MySQL.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Backend | Spring Boot 4.0.11 |
| API | Spring Web MVC |
| Persistencia | Spring Data JPA |
| Base de datos | MySQL 8.4 |
| Dependencias | Maven Wrapper |
| Infraestructura | Docker Compose |
| Validaciones | Jakarta Validation |
| Pruebas | JUnit y Postman |
| Control de versiones | Git y GitHub |

## Funcionalidades

- Administración de álbumes y láminas.
- Registro individual y carga masiva de láminas.
- Identificación de láminas faltantes.
- Identificación de láminas repetidas y excedentes.
- Gestión de fotografías.
- Validaciones de integridad.
- Auditoría transaccional de modificaciones.
- Cliente web para comprobaciones funcionales.

## Arquitectura

Cliente HTTP -> Controlador REST -> Servicio -> Repositorios JPA -> MySQL

## Resultados de validación

| Prueba | Resultado |
|---|---:|
| Integración JUnit | 5/5 |
| Cliente web funcional | 22/22 |
| Postman | 16/16 |

## Ejecución rápida en Windows

Requisitos: Java 21 y Docker Desktop.

```powershell
git clone https://github.com/SebastianM69/EVAFINAL_DESARROLLO_WEB2_COVARRRUBIAS_LUKAS_MORALES_SEBASTIAN.git

cd EVAFINAL_DESARROLLO_WEB2_COVARRRUBIAS_LUKAS_MORALES_SEBASTIAN/proyecto

$env:DB_PASSWORD = Read-Host "Contraseña de MySQL"
docker compose up -d --wait
.\mvnw.cmd clean verify
java -jar target/colecciones-0.0.1-SNAPSHOT.jar
```

Una vez iniciada la aplicación:

- Cliente web: http://127.0.0.1:8080/
- API REST: http://127.0.0.1:8080/api
- Auditoría: http://127.0.0.1:8080/api/auditoria

## Documentación

| Documento | Contenido |
|---|---|
| [Guía de ejecución](proyecto/README.md) | Instalación, arquitectura y configuración. |
| [Contrato REST](proyecto/API.md) | Endpoints, solicitudes y respuestas. |
| [Matriz de verificación](proyecto/VERIFICACION.md) | Indicadores y resultados de validación. |
| [Colección Postman](proyecto/Colecciones.postman_collection.json) | Solicitudes para pruebas HTTP. |
| [Evidencias](proyecto/evidencias/) | Capturas y resultados de pruebas. |
| [Código fuente](proyecto/src/main/) | Implementación del sistema. |
| [Pruebas de integración](proyecto/src/test/) | Casos automatizados. |

## Alcance

Proyecto académico desarrollado para ejecución local.
Las credenciales se administran mediante variables de entorno
y no se incluyen en el control de versiones.
