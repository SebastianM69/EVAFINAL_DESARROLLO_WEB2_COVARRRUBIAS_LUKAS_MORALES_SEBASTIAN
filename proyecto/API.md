# Contrato REST · Colecciones

Base local http://127.0.0.1:8080/api. Envíe X-Actor en POST, PUT y DELETE, por ejemplo seba. Se admiten de 1 a 60 caracteres alfanuméricos ASCII, punto, guion y guion bajo. Cuerpos JSON con Content-Type application/json salvo la foto. Los PUT de datos sustituyen todos los campos editables. Las claves de la URL son IDs generados por MySQL, independientes del número impreso de la lámina.

Importe Colecciones.postman_collection.json y ejecute las solicitudes en orden en una base de desarrollo. Las altas guardan los IDs en variables de la colección. Seleccione un archivo local en la operación 12. Las operaciones 14 y 15 eliminan los registros de esta secuencia. Verifique los IDs antes de ejecutar ambas. El cliente web incluido ejecuta pruebas equivalentes y casos negativos sin Postman.

## Restricciones

Nombre de 1 a 100 caracteres, imagen HTTPS hasta 500 caracteres y fecha ISO. Total entre 1 y 5000. El par nombre y lanzamiento es único. Tipo de lámina de 1 a 40 caracteres, número entre 1 y total, cantidad entre 0 y 9999. Un lote acepta de 1 a 200 objetos y se revierte completo ante un conflicto. Las fichas nuevas no necesitan foto.

## Solicitudes y respuestas

### 01 · Crear álbum

`POST /albumes` → 201 · Álbum con id

~~~json
{
  "nombre": "Chile natural",
  "imagen": "https://example.org/chile.png",
  "lanzamiento": "2026-12-01",
  "total": 5
}
~~~

### 02 · Listar álbumes

`GET /albumes` → 200 · Arreglo de álbumes

### 03 · Ver álbum

`GET /albumes/{{album}}` → 200 · Álbum

### 04 · Editar álbum

`PUT /albumes/{{album}}` → 200 · Álbum editado

~~~json
{
  "nombre": "Chile sur",
  "imagen": "https://example.org/chile.png",
  "lanzamiento": "2026-12-01",
  "total": 5
}
~~~

### 05 · Crear lámina

`POST /albumes/{{album}}/laminas` → 201 · Lámina con id

~~~json
{
  "numero": 1,
  "nombre": "Cóndor",
  "tipo": "Base",
  "cantidad": 1
}
~~~

### 06 · Carga masiva

`POST /albumes/{{album}}/laminas/lote` → 201 · Arreglo de fichas creadas

~~~json
{
  "laminas": [
    {
      "numero": 2,
      "nombre": "Puma",
      "tipo": "Base",
      "cantidad": 0
    },
    {
      "numero": 3,
      "nombre": "Huemul",
      "tipo": "Base",
      "cantidad": 2
    }
  ]
}
~~~

### 07 · Listar láminas

`GET /albumes/{{album}}/laminas` → 200 · Fichas ordenadas por número

### 08 · Consultar lámina

`GET /albumes/{{album}}/laminas/{{lamina}}` → 200 · Ficha individual

### 09 · Editar lámina

`PUT /albumes/{{album}}/laminas/{{lamina}}` → 200 · Ficha con 3 repetidas

~~~json
{
  "numero": 1,
  "nombre": "Cóndor",
  "tipo": "Base",
  "cantidad": 4
}
~~~

### 10 · Faltantes

`GET /albumes/{{album}}/laminas/faltantes` → 200 · [2,4,5]

### 11 · Repetidas

`GET /albumes/{{album}}/laminas/repetidas` → 200 · Cóndor con 3 extras y Huemul con 1

### 12 · Adjuntar o sustituir foto

`PUT /albumes/{{album}}/laminas/{{lamina}}/foto` → 200 · Ficha con huella SHA-256

Multipart/form-data con el campo archivo. JPEG o PNG hasta 2 MiB y 8 megapíxeles.

### 13 · Descargar foto

`GET /albumes/{{album}}/laminas/{{lamina}}/foto` → 200 · Binario PNG o JPEG

### 14 · Borrar lámina

`DELETE /albumes/{{album}}/laminas/{{lamina}}` → 204 · Sin cuerpo

### 15 · Borrar álbum

`DELETE /albumes/{{album}}` → 204 · Sin cuerpo. Elimina sus fichas y fotos

### 16 · Historial

`GET /auditoria` → 200 · Últimos 100 eventos en orden descendente de ID

## Ejemplos de respuesta

Los identificadores y fechas son ilustrativos.

~~~json
{"id":7,"nombre":"Chile natural","imagen":"https://example.org/chile.png","lanzamiento":"2026-12-01","total":5}
~~~

~~~json
{"id":15,"albumId":7,"numero":1,"nombre":"Cóndor","tipo":"Base","cantidad":4,"repetidas":3,"huella":null}
~~~

En auditoría se devuelve un arreglo. Cada evento incluye id, instante, actor, accion, entidad, registro, anterior y posterior. Las instantáneas se entregan como cadenas JSON o null cuando el estado no existe.

## Diagnóstico

400 indica campos inválidos, JSON incorrecto o falta del operador. 404 indica que el recurso no pertenece al álbum o no existe. 409 indica duplicidad o reducción incompatible. 413 corresponde a un archivo demasiado grande, 415 a formato inválido y 422 a un número que supera el total. Ejemplo abreviado de un conflicto de lote.

~~~json
{"status":409,"detail":"Número duplicado en el lote."}
~~~
