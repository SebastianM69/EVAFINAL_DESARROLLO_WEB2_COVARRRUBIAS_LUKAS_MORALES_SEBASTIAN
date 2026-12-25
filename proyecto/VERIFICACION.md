# Matriz de verificación del examen

Los puntos corresponden al máximo de cada indicador. La calificación la determina el docente.

| Indicador | Máximo | Evidencia y criterio de aceptación |
|---|---:|---|
| Configuración | 20 | pom.xml, compose.yaml, application.properties y schema.sql. Verificar desde una carpeta nueva que MySQL esté saludable y que clean verify finalice con cinco pruebas correctas. Informe p. 3. |
| Modelo y API | 25 | Album, Lamina y Foto. Verificar altas, consultas, modificaciones y bajas, vínculo por álbum y descarga idéntica. P01–P08, P11–P12 y P19–P21. |
| Funciones especiales | 25 | ColeccionService. P06, P09 y P10 deben mostrar lote aceptado, faltantes 2, 4 y 5, y tres copias extra de Cóndor y una de Huemul. |
| Integridad y auditoría | 20 | P13–P18 y P22. Rechazar datos inválidos y comprobar reversión. Revisar actor, instante y estados de los once eventos. |
| Informe y documentación | 10 | Informe de nueve páginas, README.md, API.md, colección Postman, capturas y comentarios del código. Completar datos de identificación antes de entregar. |

## Alcance de la verificación

En Linux se ejecutaron Maven 3.10.2, JDK 21 y MySQL Community 8.4.13. Se verificaron las cinco pruebas de integración y los 22 casos del cliente web contra el JAR. Se leyeron los métodos, URL, encabezados y cuerpos de la colección Postman para repetir las 16 solicitudes mediante un cliente HTTP y comprobar sus estados. La ejecución de los scripts de Postman en su aplicación, PowerShell y Docker Desktop queda pendiente.

## Comprobación en el equipo de entrega

1. Extraer el ZIP. Abrir la carpeta proyecto en el IDE con JDK 21 y arrancar Docker Desktop.
2. Ejecutar Iniciar.ps1 según README.md. Verificar cinco pruebas sin fallos y la aplicación en el puerto 8080.
3. Abrir http://127.0.0.1:8080/ y ejecutar las pruebas. Comprobar que aparezcan 22 pruebas correctas. Los IDs pueden variar.
4. Abrir http://127.0.0.1:8080/api/auditoria y localizar el actor de P22. Comprobar que el evento EDITAR de LAMINA cambió cantidad de 1 a 4.
5. Completar docente y grupo, revisar integrantes, guardar el informe y comprimir junto con el proyecto usando la convención EXT_GRUPO_APELLIDO_NOMBRE. Excluir target, .clave-local y cualquier credencial. Para evitar incluir archivos de ejecución, reemplazar el informe dentro de una copia limpia del ZIP original.
