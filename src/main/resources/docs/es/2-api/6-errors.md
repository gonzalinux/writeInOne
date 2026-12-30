# Errores

Todas las respuestas de error, tanto en [Sitios](/docs/es/api/sites),
[Entradas](/docs/es/api/posts) y [Etiquetas](/docs/es/api/tags) como en la
[API pública del blog](/docs/es/api/public-blog), tienen el mismo formato:

```json
{ "error": "SITE_NOT_FOUND", "details": "Site with id 42 not found" }
```

`error` es un código estable pensado para programas: compara con él, no con `details` ni con
el texto del estado HTTP. `details` es un texto legible, en inglés, para registros y
depuración, y su redacción exacta puede cambiar entre versiones.

## Todos los códigos

| Estado | Código                      | Dónde puede ocurrir                                                                                   |
|--------|-----------------------------|-------------------------------------------------------------------------------------------------------|
| 400    | `VALIDATION_ERROR`          | `POST /sites`: el cuerpo no pasa la validación (p. ej. `name` en blanco)                              |
| 400    | `BAD_REQUEST`               | URL de menú no válida, `customCss` demasiado largo o dominio reservado o principal                    |
| 400    | `INVALID_INVITATION`        | el token de un enlace de invitación ha caducado, se ha revocado o no existe                           |
| 401    | `UNAUTHORIZED`              | credenciales ausentes, no válidas o caducadas en cualquier endpoint autenticado                       |
| 403    | `FORBIDDEN`                 | quien llama es miembro del sitio, pero su rol no permite la acción                                    |
| 404    | `SITE_NOT_FOUND`            | el sitio no existe o quien llama no tiene acceso a él                                                 |
| 404    | `POST_NOT_FOUND`            | la entrada no existe en ese sitio                                                                     |
| 404    | `POST_VERSION_NOT_FOUND`    | la versión indicada no existe en esa traducción                                                       |
| 404    | `INVITATION_NOT_FOUND`      | la invitación no existe en ese sitio                                                                  |
| 404    | `SERVICE_ACCOUNT_NOT_FOUND` | la cuenta de servicio no existe o no pertenece a quien llama                                          |
| 404    | `NOT_FOUND`                 | caso general para rutas sin un error más concreto                                                     |
| 409    | `SITE_DOMAIN_TAKEN`         | otro sitio ya usa ese dominio propio                                                                  |
| 409    | `SUBDOMAIN_NOT_ALLOWED`     | la etiqueta de subdominio no cumple las reglas o está reservada                                       |
| 409    | `SUBDOMAIN_HELD`            | la etiqueta de subdominio está en el plazo de reserva de otro usuario                                 |
| 409    | `SLUG_ALREADY_EXISTS`       | el slug de una traducción coincide con otro del mismo sitio e idioma                                  |
| 500    | `INTERNAL_SERVER_ERROR`     | error inesperado del servidor: puedes reintentar, y avisar si persiste                                |

La [API pública del blog](/docs/es/api/public-blog) no usa autenticación, así que nunca
devuelve `401`: un dominio que no corresponde a ningún sitio, o un slug sin entrada publicada,
da un simple `404`.

La única excepción a este formato es el [servidor MCP](/docs/es/api/mcp), que devuelve errores
JSON-RPC estándar porque es lo que esperan los clientes MCP.
