# Entradas

Una entrada pertenece a un [sitio](/docs/es/api/sites) y contiene una **traducción** por
idioma, además de unas etiquetas y un estado de publicación comunes. Todos los endpoints
siguientes cuelgan del sitio, `/sites/{siteId}/posts`, y requieren acceso a él.

## Crear una entrada

```
POST /sites/{siteId}/posts
{
  "coverUrl": null,
  "translations": {
    "en": { "title": "Hello, world", "body": "# Hi\n\nFirst post.", "excerpt": "Intro" },
    "es": { "title": "Hola, mundo", "body": "# Hola\n\nPrimer post." }
  },
  "tags": ["intro", "meta"]
}
```

- `translations` usa como clave el código de idioma (`en` / `es`). Cada una necesita `title`
  y `body`; `slug` y `excerpt` son opcionales.
- Si se omite `slug`, se genera a partir de `title`: en minúsculas, sin caracteres no
  alfanuméricos y con los espacios convertidos en guiones simples. Si coincide con otro ya
  existente en el mismo sitio e idioma, devuelve `409 SLUG_ALREADY_EXISTS`.
- `tags` es una lista de **nombres**, no de identificadores. Si una etiqueta no existe en el
  sitio, se crea en el momento; si existe, se reutiliza. No hay un endpoint aparte para
  crear etiquetas: esta es la única forma.
- La entrada se crea con el estado `draft`.

Devuelve la entrada creada con sus traducciones y etiquetas; consulta
[la forma de la respuesta](#la-forma-de-la-respuesta) más abajo.

## Listar entradas

```
GET /sites/{siteId}/posts?page=0&size=10&status=published&tag=intro&search=hello
```

Todos los parámetros son opcionales:

| Parámetro | Por defecto | Notas                                                                          |
|-----------|-------------|--------------------------------------------------------------------------------|
| `page`    | `0`         | empieza en cero                                                                |
| `size`    | `10`        | sin límite superior                                                            |
| `status`  | —           | `draft`, `scheduled`, `published` o `archived` (en minúsculas)                 |
| `tag`     | —           | nombre exacto de la etiqueta                                                   |
| `search`  | —           | busca en los títulos de cualquier idioma, sin distinguir mayúsculas            |

Si usas varios filtros, se tienen que cumplir todos. Los resultados van de más reciente a
más antiguo según la fecha de creación.

```json
{
  "content": [
    {
      "post": { "id": 1, "siteId": 42, "status": "PUBLISHED", "coverUrl": null, "viewCount": 12, "publishedAt": "2026-01-10T09:00:00Z", "scheduledAt": null, "createdAt": "...", "updatedAt": "..." },
      "translations": [{ "postId": 1, "lang": "en", "slug": "hello-world", "title": "Hello, world" }],
      "tags": [{ "id": 5, "siteId": 42, "name": "intro", "createdAt": "..." }]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

Las traducciones de la lista son más ligeras (`postId`, `lang`, `slug`, `title`) que el
objeto completo que devuelven los endpoints de una sola entrada. Para obtener `body` y
`excerpt`, pide la entrada por su ID.

## Obtener una entrada

```
GET /sites/{siteId}/posts/{postId}
```

Devuelve la entrada completa; consulta
[la forma de la respuesta](#la-forma-de-la-respuesta).

## Actualizar una entrada

```
PUT /sites/{siteId}/posts/{postId}
{
  "coverUrl": "https://example.com/cover.jpg",
  "translations": {
    "en": { "title": "Hello, world (updated)", "body": "..." }
  },
  "tags": ["intro"]
}
```

- Todos los campos son opcionales y `null` significa "no cambiar", **excepto** `tags`: si lo
  incluyes, aunque sea `[]`, sustituye por completo las etiquetas de la entrada. Omite
  `tags` para no tocarlas.
- `translations` usa el idioma como clave, igual que al crear. Si el idioma aún no tenía
  traducción, se crea y es visible de inmediato. Si ya la tenía, **no** se sobrescribe: se
  crea una nueva **versión en borrador** (consulta
  [Versiones de una entrada](#versiones-de-una-entrada) más abajo) y `post_translations`, que
  es lo que sirven `GET` y el blog público, no cambia. Con este endpoint no se puede
  eliminar una sola traducción.
- Se aplica la misma regla de slugs repetidos que al crear (`409 SLUG_ALREADY_EXISTS`).

Devuelve la entrada con todas sus traducciones *publicadas* y etiquetas actuales, no solo
las que has enviado. En una traducción que ya existía, verás el contenido anterior hasta
que se publique el nuevo borrador. Mira `latestVersions` en
[la forma de la respuesta](#la-forma-de-la-respuesta) para ver la versión que acaba de crear
tu edición.

## Versiones de una entrada

Cada traducción conserva un historial completo de versiones: cada una es una copia entera
del contenido, nunca una diferencia. Al crear una entrada, o al añadirle un idioma, se crea
la versión 1 y se publica al momento. Al editar una traducción *existente* con el `PUT`
anterior se añade otra versión con estado `draft` sin tocar el contenido publicado. Es el
control que evita que quien edita, persona o IA, sobrescriba sin querer lo ya publicado.
Puede haber varios borradores de la misma traducción a la vez; no se bloquea nada.

```
GET /sites/{siteId}/posts/{postId}/translations/{lang}/versions
GET /sites/{siteId}/posts/{postId}/translations/{lang}/versions/{versionId}
POST /sites/{siteId}/posts/{postId}/translations/{lang}/versions/{versionId}/publish
```

- El endpoint de lista devuelve todas las versiones de esa traducción, de más reciente a más
  antigua, con `draft` y `published` mezcladas.
- `publish` copia `title`, `slug`, `body` y `excerpt` de esa versión a la fila publicada de
  `post_translations` y marca la versión como `published`. Así también se vuelve atrás:
  publica de nuevo una versión anterior. Requiere el rol `editor` o `admin` en el sitio (un
  `writer` puede crear borradores, pero no publicarlos) y devuelve `409
  SLUG_ALREADY_EXISTS` si el slug de la versión coincide ahora con el de otra traducción.
- La primera vez que se publica esa traducción, este endpoint también pone el `status` de la
  **entrada** en `published` (y fija `publishedAt`) si no lo estaba. De lo contrario, la
  traducción tendría una versión publicada pero seguiría invisible, porque las consultas del
  blog también exigen `posts.status = 'published'`. Solo afecta a la entrada de la traducción
  publicada, y nunca publica *otra* traducción de la misma entrada que siga en borrador (por
  ejemplo, publicar `en` no muestra un `es` en borrador). El `publish` de la entrada, más
  abajo, sigue siendo la forma de lanzar a la vez todas las traducciones nunca publicadas.
- Solo se conservan los 30 **borradores** más recientes de cada traducción; los anteriores se
  eliminan automáticamente. Las versiones publicadas no se eliminan nunca.

```json
{
  "id": 9, "postTranslationId": 1, "versionNumber": 2, "status": "DRAFT",
  "title": "Hello, world (updated)", "slug": "hello-world", "body": "...", "excerpt": null,
  "authorId": 7, "createdAt": "2026-01-11T09:00:00Z", "publishedAt": null, "updatedAt": "2026-01-11T09:00:00Z"
}
```

`status` es `DRAFT` o `PUBLISHED`. `publishedAt` se fija una sola vez, cuando la versión se
publica por primera vez; `updatedAt` cambia cada vez que esa misma versión se vuelve a
publicar.

## Eliminar una entrada

```
DELETE /sites/{siteId}/posts/{postId}
```

## Publicar, retirar y programar

```
POST /sites/{siteId}/posts/{postId}/publish
POST /sites/{siteId}/posts/{postId}/unpublish
POST /sites/{siteId}/posts/{postId}/schedule
{ "scheduledAt": "2026-03-01T09:00:00Z" }
```

- `publish` pone `status` en `published` y fija `publishedAt` en el momento actual.
- `unpublish` devuelve `status` a `draft`. Se conserva `publishedAt`: volver a publicar no lo
  reinicia.
- `schedule` pone `status` en `scheduled` con el `scheduledAt` indicado (ISO-8601, con
  desfase horario obligatorio). Un proceso en segundo plano pasa la entrada a `published`
  cuando llega `scheduledAt`; no hay que llamar a nada más.

Los tres devuelven solo el objeto [`Post`](#la-forma-de-la-respuesta), sin traducciones ni
etiquetas.

## La forma de la respuesta

`GET`, `POST` y `PUT` devuelven:

```json
{
  "post": {
    "id": 1, "siteId": 42, "status": "DRAFT", "coverUrl": null,
    "viewCount": 0, "publishedAt": null, "scheduledAt": null,
    "createdAt": "2026-01-10T09:00:00Z", "updatedAt": "2026-01-10T09:00:00Z"
  },
  "translations": [
    { "id": 1, "postId": 1, "siteId": 42, "lang": "en", "title": "Hello, world", "slug": "hello-world", "body": "# Hi\n\nFirst post.", "excerpt": "Intro", "currentVersionId": 3, "createdAt": "...", "updatedAt": "..." }
  ],
  "tags": [{ "id": 5, "siteId": 42, "name": "intro", "createdAt": "..." }],
  "latestVersions": {
    "en": { "id": 9, "postTranslationId": 1, "versionNumber": 2, "status": "DRAFT", "title": "...", "slug": "hello-world", "body": "...", "excerpt": null, "authorId": 7, "createdAt": "...", "publishedAt": null, "updatedAt": "..." }
  }
}
```

En las respuestas JSON, `status` es `DRAFT`, `SCHEDULED`, `PUBLISHED` o `ARCHIVED` (en
mayúsculas), pero el **filtro** `status` de la lista usa minúsculas (`draft`, `scheduled`,
`published`, `archived`). Ahora mismo ningún endpoint asigna `ARCHIVED`.

`latestVersions` usa el idioma como clave, con un elemento por cada traducción que tenga al
menos una versión; consulta [Versiones de una entrada](#versiones-de-una-entrada). Es la
versión más reciente, esté publicada o no, así que te permite saber sin otra llamada si una
traducción tiene un borrador pendiente. La única excepción es `POST` (crear), que siempre
devuelve `{}`, porque en una traducción recién creada el contenido publicado y su versión 1
son idénticos. El `currentVersionId` de cada traducción apunta a la versión publicada en ese
momento, y es `null` hasta que se publica por primera vez.

## Errores

| Estado | Código                   | Cuándo                                                                                             |
|--------|--------------------------|----------------------------------------------------------------------------------------------------|
| 403    | `FORBIDDEN`              | falta el rol que exige la acción (p. ej. un `writer` que intenta publicar una versión)             |
| 404    | `SITE_NOT_FOUND`         | el sitio no existe o no tienes acceso a él                                                         |
| 404    | `POST_NOT_FOUND`         | la entrada no existe en ese sitio                                                                  |
| 404    | `POST_VERSION_NOT_FOUND` | la versión no existe en esa traducción                                                             |
| 409    | `SLUG_ALREADY_EXISTS`    | el slug de una traducción coincide con otro del mismo sitio e idioma                               |

Consulta [Errores](/docs/es/api/errors) para ver el formato de respuesta y la lista completa
de códigos.
