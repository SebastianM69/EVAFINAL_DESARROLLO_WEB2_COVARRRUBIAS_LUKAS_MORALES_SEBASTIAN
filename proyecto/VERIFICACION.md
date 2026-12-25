# Matriz de verificación del examen

## 1. Indicadores de evaluación

Los puntajes corresponden al máximo establecido en la rúbrica.
La calificación definitiva corresponde al docente.

| Indicador | Máximo | Evidencia y criterio de aceptación |
|---|---:|---|
| Configuración y conexión | 20 | pom.xml, compose.yaml, application.properties y schema.sql. MySQL operativo y compilación correcta. |
| Modelo de datos y API REST | 25 | Entidades Album, Lamina y Foto. Operaciones CRUD, relaciones y gestión de fotografías. Evidencias P01-P08, P11-P12 y P19-P21. |
| Funcionalidades especiales | 25 | Carga masiva, faltantes y repetidas. Evidencias P06, P09 y P10. |
| Validaciones y auditoría | 20 | Restricciones, transacciones, reversión de operaciones inválidas y registro de cambios. Evidencias P13-P18 y P22. |
| Informe y documentación | 10 | Informe académico, README, API.md, colección Postman y evidencias. |
| Total | 100 | Evaluación conforme a la rúbrica oficial. |

## 2. Resultados de validación

| Verificación | Resultado |
|---|---|
| Pruebas de integración JUnit con MySQL | 5/5 correctas |
| Pruebas funcionales mediante cliente web | 22/22 correctas |
| Solicitudes ejecutadas mediante Postman | 16/16 correctas |
| Fallos en la ejecución final de Postman | 0 |
| Duración de la ejecución final de Postman | 1,938 segundos |
| Tiempo medio de respuesta en Postman | 18 ms |
| Persistencia y estructura MySQL | Verificadas |
| Registro de auditoría | Verificado |

Los resultados corresponden a las ejecuciones de referencia y a
las comprobaciones efectuadas en el equipo de entrega.

Las pruebas tienen cobertura parcialmente coincidente.
Los tiempos de respuesta no constituyen pruebas de rendimiento.

## 3. Entorno de validación

### Ejecución de referencia en Linux

- Java 21.
- Maven 3.10.2.
- MySQL Community 8.4.13.
- Cinco pruebas de integración correctas.
- Veintidós casos funcionales correctos.

### Validación en Windows

- Java 21.
- Docker 29.10.1.
- Docker Compose 5.8.1.
- MySQL 8.4.9.
- API disponible en http://127.0.0.1:8080/api.
- Ejecución mediante PowerShell.
- Validación funcional mediante navegador y Postman.
- Inspección directa de las tablas MySQL.

## 4. Verificación reproducible

1. Clonar el repositorio o extraer el paquete de entrega.
2. Abrir la carpeta proyecto en el IDE con JDK 21.
3. Iniciar Docker Desktop.
4. Configurar DB_PASSWORD, iniciar MySQL con Docker Compose, compilar con Maven Wrapper e iniciar Spring Boot según README.md.
5. Comprobar la disponibilidad de MySQL y el resultado de JUnit.
6. Abrir http://127.0.0.1:8080/ y ejecutar las pruebas funcionales.
7. Importar la colección Postman y configurar la fotografía de prueba.
8. Ejecutar las 16 solicitudes en su orden original.
9. Consultar /api/auditoria y comprobar los eventos registrados.

## 5. Documentación complementaria

- README.md: instalación, ejecución y arquitectura.
- API.md: contrato REST, solicitudes y respuestas.
- Colecciones.postman_collection.json: colección de pruebas HTTP.
- evidencias/: resultados y capturas de validación.
- Informe académico: documento independiente de la entrega final.

## 6. Alcance y limitaciones

La aplicación está destinada a un entorno académico local.
La identidad del operador se declara mediante X-Actor y no
constituye un mecanismo de autenticación.

La auditoría registra operaciones realizadas mediante el servicio
de la aplicación. No registra modificaciones SQL externas.

Las credenciales locales y los artefactos de compilación se
excluyen del repositorio y del paquete de entrega.
