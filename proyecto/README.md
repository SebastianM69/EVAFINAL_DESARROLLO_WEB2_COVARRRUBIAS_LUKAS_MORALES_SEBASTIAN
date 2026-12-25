# Colecciones · Desarrollo de Software Web II

API REST local para administrar álbumes y controlar existencias. Proyecto Maven creado mediante Spring Initializr con Java 21, Spring Boot 4.0.11, Web MVC, Data JPA, Validation y MySQL Connector/J.

## Objetivo y decisiones tecnológicas

El sistema permite administrar álbumes, registrar láminas individualmente o por lote, identificar faltantes y excedentes para intercambio, adjuntar fotografías y consultar el historial de cambios.

| Tecnología | Justificación |
|---|---|
| Java 21 y Spring Boot | Implementación de la API REST y separación de responsabilidades. |
| Maven y Maven Wrapper | Gestión de dependencias y ejecución reproducible. |
| Spring Data JPA y MySQL | Persistencia relacional, restricciones y transacciones. |
| Docker Compose | Entorno local de base de datos reproducible. |
| JUnit y Postman | Pruebas de integración y comprobación de contratos HTTP. |

Flujo de arquitectura: cliente HTTP → controlador → servicio → repositorios JPA → MySQL. El servicio concentra las reglas de negocio y la auditoría transaccional.

## 01 · Preparación

Instale JDK 21 y Docker Desktop con contenedores Linux. Abra la carpeta que contiene pom.xml en IntelliJ IDEA o VS Code con soporte Java. Seleccione JDK 21 como SDK e importe el proyecto Maven. No necesita instalar Maven globalmente. La primera ejecución descarga imágenes y dependencias.

En Windows PowerShell, desde esta carpeta, compruebe el entorno y arranque la aplicación.

~~~powershell
java -version
javac -version
docker version
docker compose version
.\Iniciar.ps1
~~~

El script genera una clave aleatoria en .clave-local solo la primera vez, levanta MySQL en 127.0.0.1:3308, espera su disponibilidad, ejecuta las pruebas y arranca el JAR en 127.0.0.1:8080. Conserve el archivo privado junto al volumen de datos. No lo incluya en entregas. Los puertos deben estar libres.

Si el sistema no permite ejecutar scripts, use los siguientes comandos en la misma consola. En una instalación existente utilice la contraseña original. Si ya existe el archivo de clave se usa automáticamente.

~~~powershell
if (Test-Path .clave-local) {
    $env:DB_PASSWORD = (Get-Content .clave-local -Raw).Trim()
} else {
    $env:DB_PASSWORD = [guid]::NewGuid().ToString('N')
    $env:DB_PASSWORD | Set-Content .clave-local -Encoding Ascii
}
docker compose up -d --wait
.\mvnw.cmd clean verify
java -jar target/colecciones-0.0.1-SNAPSHOT.jar
~~~

Continúe solo con el servicio saludable y BUILD SUCCESS. En Linux o macOS defina DB_PASSWORD, use el mismo comando de Compose, ejecute ./mvnw clean verify y arranque el JAR. Para ejecutar desde el IDE, configure DB_PASSWORD en la ejecución de ColeccionesApplication.

## 02 · Verificación

Abra http://127.0.0.1:8080/ y pulse **Ejecutar pruebas**. El cliente web envía 22 solicitudes a los 16 métodos de la API. Crea datos identificados por la hora de inicio, comprueba códigos y contenido, y elimina su álbum al terminar. Si se interrumpe, puede quedar el álbum temporal. La bitácora se conserva. Para consumo manual consulte API.md y la colección Postman.

Las cinco pruebas JUnit usan MySQL y revierten sus transacciones. Se pueden producir saltos de ID. El informe de ejecución se genera en target/surefire-reports. Las capturas de la ejecución de referencia se encuentran en evidencias/.

### Validación con Postman

1. Con la aplicación iniciada, importe la colección Postman incluida en el proyecto.
2. Compruebe que `base` apunte a `http://127.0.0.1:8080/api`.
3. En la solicitud 12, seleccione Body → form-data y adjunte una imagen JPEG o PNG válida en el campo `archivo` de tipo File. Guarde la solicitud.
4. Coloque la imagen dentro del directorio de trabajo configurado en App settings → General → Working directory. No es necesario habilitar lectura fuera de ese directorio.
5. Abra Collection Runner, seleccione las 16 solicitudes en su orden original y ejecute una iteración local. Las solicitudes de creación guardan los identificadores necesarios para las siguientes operaciones.

Resultados documentados:

| Verificación | Resultado |
|---|---:|
| Integración JUnit/MySQL | 5/5 |
| Cliente web | 22/22 |
| Postman (estados HTTP) | 16/16 |
| Fallos en Postman | 0 |
| Duración total de Postman | 1,938 s |
| Respuesta media de Postman | 18 ms |

Los tiempos corresponden a una ejecución local y no constituyen una prueba de rendimiento. Las capturas de Postman se incorporan al informe académico.

## 03 · Cierre

Detenga Java con Ctrl+C y ejecute docker compose stop en la misma sesión. Para volver a iniciar use Iniciar.ps1. Si cambia la contraseña del archivo tras inicializar el volumen, MySQL seguirá esperando la original. Ante errores revise docker compose ps y la disponibilidad de los puertos antes de alterar datos.

## 04 · Estructura y límites

- ColeccionController traduce HTTP y delega operaciones. Contratos agrupa las entradas y sus restricciones. Errores expresa fallos de validación, integridad y negocio.
- ColeccionService gestiona transacciones, comprueba pertenencia, bloquea el álbum durante escrituras y registra cambios. Repositorios define las consultas JPA.
- Album y Lamina representan el catálogo y sus existencias. Foto separa los binarios. Imagenes verifica formato y dimensiones. Evento guarda instantáneas de los cambios.
- schema.sql crea tablas e índices faltantes, Hibernate valida el esquema al iniciar. application.properties centraliza conexión y límites.
- La auditoría cubre escrituras a través del servicio. El operador es declarado por el cliente. La aplicación está pensada para prácticas locales sin autenticación. No se debe exponer públicamente.
