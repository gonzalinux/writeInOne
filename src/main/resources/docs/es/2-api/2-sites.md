# Sitios

Un sitio es el objeto principal que posees: un blog, con su dominio, sus idiomas, su tema y
su menú y pie. Consulta [Subdominios](/docs/es/guides/subdomains) y
[Tu propio dominio](/docs/es/guides/proxy-domains) para saber cómo `domain` y `prefix`
determinan dónde es accesible un sitio.

Todos los endpoints siguientes necesitan la cabecera `Authorization: Bearer <key>` (consulta
[Autenticación](/docs/es/api/authentication)) y solo actúan sobre los sitios a los que tiene
acceso el propietario de la clave.

## Crear un sitio

```
POST /sites
{
  "name": "My Blog",
  "domain": "my-blog",
  "description": "Optional description",
  "stylesUrl": null,
  "customCss": null,
  "availableThemes": ["LIGHT"],
  "languages": ["ENGLISH"],
  "config": {}
}
```

Un `domain` sin puntos se trata como etiqueta de subdominio (`my-blog.writeinone.com`) y el
sitio se crea directamente como `VERIFIED`. Un dominio completo (con algún punto) se trata
como dominio propio y empieza como `NOT_VERIFIED`; consulta
[Tu propio dominio](/docs/es/guides/proxy-domains).

`availableThemes` admite `LIGHT` y `DARK`; `languages` admite `ENGLISH` y `SPANISH`. Si se
omiten, ambos toman una lista con un solo elemento (`LIGHT` y `ENGLISH`).

Devuelve el [`Site`](#el-objeto-site) creado.

## Listar tus sitios

```
GET /sites
```

Devuelve todos los sitios a los que tienes acceso, como un array JSON (sin paginación).

## Obtener un sitio

```
GET /sites/{id}
```

## Actualizar un sitio

```
PATCH /sites/{id}
{
  "name": "New name",
  "domain": "example.com",
  "prefix": "/blog",
  "requestVerification": true,
  "stylesUrl": "https://example.com/blog.css",
  "customCss": null,
  "availableThemes": ["LIGHT", "DARK"],
  "languages": ["ENGLISH", "SPANISH"],
  "config": {}
}
```

Todos los campos son opcionales: envía solo lo que cambia, porque los campos omitidos no se
tocan. La única excepción es `customCss`: enviar `""` lo borra expresamente, ya que `null`
significa "no tocar".

Envía `requestVerification: true` al pasar a un dominio propio, o para forzar una nueva
verificación de uno ya configurado, e iniciar así la verificación de DNS y proxy (consulta
[Tu propio dominio](/docs/es/guides/proxy-domains)). Al cambiar el `domain` de un sitio con
subdominio, la etiqueta antigua queda reservada frente a otros usuarios (consulta
[Subdominios](/docs/es/guides/subdomains)).

`prefix` solo se aplica a dominios propios: en los subdominios gestionados se fuerza a `""`
envíes lo que envíes. Tiene que cumplir `^/?[a-zA-Z0-9-]{0,20}$` (alfanumérico y guiones,
máximo 20 caracteres).

## Eliminar un sitio

```
DELETE /sites/{id}
```

Elimina el sitio y sus entradas. Si el sitio usaba una etiqueta de subdominio, esta queda
reservada durante un plazo antes de que otra persona pueda usarla.

## Comprobar si un subdominio está disponible

```
GET /sites/subdomain             # reglas: longitud mínima y máxima, dominio base
GET /sites/subdomain?name=foo    # si "foo" está disponible
```

Siempre devuelve `200`, también cuando no está disponible: en ese caso `available` es
`false` y `reason` explica por qué. Consulta las
[reglas de las etiquetas](/docs/es/guides/subdomains#reglas-de-las-etiquetas). Es útil para
validar una etiqueta en el cliente antes de llamar a `POST /sites` o `PATCH /sites/{id}`.

## El objeto `Site`

```json
{
  "id": 42,
  "userId": 7,
  "name": "My Blog",
  "domain": "my-blog.writeinone.com",
  "prefix": "",
  "description": null,
  "stylesUrl": null,
  "customCss": null,
  "availableThemes": ["LIGHT"],
  "languages": ["ENGLISH"],
  "config": { "faviconUrl": null, "headHtml": null, "bodyHtml": null, "en": {}, "es": {} },
  "status": "VERIFIED",
  "createdAt": "2026-01-10T09:00:00Z",
  "updatedAt": "2026-01-10T09:00:00Z",
  "verifyDate": "2026-01-10T09:00:00Z"
}
```

`status` es `VERIFIED` o `NOT_VERIFIED`.

## `config`

Un pequeño objeto JSON con los textos y enlaces del sitio en cada idioma:

```json
{
  "faviconUrl": "https://example.com/favicon.ico",
  "headHtml": null,
  "bodyHtml": null,
  "en": {
    "title": "My Blog",
    "description": "Notes on building things",
    "footer": "© 2026 My Blog",
    "nav": [{ "label": "About", "url": "/en/about" }]
  },
  "es": { "footer": "", "nav": [] }
}
```

Cada `nav[].url` tiene que empezar por `http://`, `https://` o `/`; cualquier otra cosa se
rechaza con `400 BAD_REQUEST`. Es mínimo a propósito: lo más elaborado va en `customCss`
(máximo 25.000 caracteres) o en `stylesUrl`.

## Errores

| Estado | Código                  | Cuándo                                                                                          |
|--------|-------------------------|-------------------------------------------------------------------------------------------------|
| 400    | `VALIDATION_ERROR`      | el cuerpo de `POST /sites` no pasa la validación (p. ej. `name` en blanco)                      |
| 400    | `BAD_REQUEST`           | URL de menú no válida, `customCss` demasiado largo o dominio reservado o principal              |
| 404    | `SITE_NOT_FOUND`        | el sitio no existe o no tienes acceso a él                                                      |
| 409    | `SITE_DOMAIN_TAKEN`     | otro sitio ya usa ese dominio propio                                                            |
| 409    | `SUBDOMAIN_NOT_ALLOWED` | la etiqueta no cumple las reglas de longitud o caracteres, o está reservada                     |
| 409    | `SUBDOMAIN_HELD`        | la etiqueta está en el plazo de reserva de otro usuario                                         |

Consulta [Errores](/docs/es/api/errors) para ver el formato de respuesta y la lista completa
de códigos.
