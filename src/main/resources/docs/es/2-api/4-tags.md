# Etiquetas

Las etiquetas son propias de cada sitio y se asignan a las entradas. No hay un endpoint para
crearlas: aparecen la primera vez que usas un nombre en
[`POST` o `PUT /sites/{siteId}/posts/...`](/docs/es/api/posts). Si el nombre no existe, se
crea automáticamente; si existe, se reutiliza.

## Listar etiquetas

```
GET /sites/{siteId}/tags
```

```json
[
  { "id": 5, "siteId": 42, "name": "intro", "createdAt": "2026-01-10T09:00:00Z" },
  { "id": 6, "siteId": 42, "name": "meta", "createdAt": "2026-01-10T09:00:00Z" }
]
```

Se devuelven en orden alfabético por nombre.

## Eliminar una etiqueta

```
DELETE /sites/{siteId}/tags/{tagId}
```

Elimina la etiqueta de todo el sitio, no solo de una entrada. La llamada funciona aunque
`tagId` no exista: en ese caso no hace nada, y no devuelve `404`.

## Errores

| Estado | Código           | Cuándo                                     |
|--------|------------------|--------------------------------------------|
| 404    | `SITE_NOT_FOUND` | el sitio no existe o no tienes acceso a él |

Consulta [Errores](/docs/es/api/errors) para ver el formato de respuesta y la lista completa
de códigos.
