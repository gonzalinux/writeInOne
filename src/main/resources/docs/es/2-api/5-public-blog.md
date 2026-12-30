# API pública del blog

Además de la API de gestión de [Sitios](/docs/es/api/sites),
[Entradas](/docs/es/api/posts) y [Etiquetas](/docs/es/api/tags), cada blog ofrece su propia
API JSON, pequeña, **pública y sin autenticación**. Sirve para crear una interfaz a medida
con el contenido publicado de un blog, o para contar visitas desde un tema propio.

Estos endpoints no cuelgan de `/sites/{siteId}` ni necesitan clave. El sitio se obtiene de la
propia petición, igual que en las páginas HTML: por la cabecera `Host` en un
[subdominio gestionado](/docs/es/guides/subdomains), o por `X-Site-Host` y
`X-Forwarded-Prefix` en [tu propio dominio](/docs/es/guides/proxy-domains). Llámalos *en el
dominio del blog*, no en `writeinone.com`.

## Listar entradas publicadas

```
GET https://myblog.writeinone.com/en/posts?page=0&size=10&tag=intro&search=hello
```

Admite los mismos filtros que [listar entradas](/docs/es/api/posts#listar-entradas) en la API
de gestión (`page`, `size` con un máximo de 100, `tag` y `search`), limitados al sitio del
dominio y solo a entradas con estado `published`.

```json
{
  "content": [
    {
      "post": { "id": 1, "siteId": 42, "status": "PUBLISHED", "coverUrl": null, "viewCount": 12, "publishedAt": "2026-01-10T09:00:00Z", "scheduledAt": null, "createdAt": "...", "updatedAt": "..." },
      "translation": { "id": 1, "postId": 1, "siteId": 42, "lang": "en", "title": "Hello, world", "slug": "hello-world", "body": "# Hi\n\nFirst post.", "excerpt": "Intro", "createdAt": "...", "updatedAt": "..." },
      "tags": [{ "id": 5, "siteId": 42, "name": "intro", "createdAt": "..." }]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

A diferencia de la lista de la API de gestión, aquí `translation` va en singular y contiene la
traducción completa, `body` incluido: solo hay un idioma por petición y no hay contenido
privado que ocultar.

## Registrar una visita

```
POST https://myblog.writeinone.com/en/posts/hello-world/event
{ "type": "view" }
```

Suma una visita al contador de la entrada. Devuelve `204 No Content` si todo va bien, `400` si
`type` no es `"view"` (el único tipo admitido por ahora) y `404` si el slug no corresponde a
una entrada publicada en ese idioma.

La página de entrada por defecto lo llama automáticamente cuando alguien la abre. Una interfaz
propia basada en la [lista anterior](#listar-entradas-publicadas) tiene que llamarlo por su
cuenta para que el contador sea correcto.

## Sitemap

```
GET https://myblog.writeinone.com/sitemap.xml
```

Un sitemap XML estándar con la portada del blog, una entrada por cada idioma configurado
(`/en`, `/es`) y otra por cada entrada **publicada** en cada idioma, todas estas con su fecha
`<lastmod>`. Nunca incluye borradores ni entradas programadas. Es independiente del de la
plataforma, `https://writeinone.com/sitemap.xml`, que solo incluye el propio `writeinone.com`.

El `/robots.txt` del blog indica este sitemap a los buscadores. Los buscadores solo leen el
`robots.txt` de la raíz de un dominio, así que si el blog está bajo una ruta
(`example.com/blog`) tienes que añadir la URL de su sitemap al `robots.txt` del sitio
principal.

## Feed RSS

```
GET https://myblog.writeinone.com/{lang}/rss.xml
GET https://myblog.writeinone.com/rss.xml
```

Un feed RSS 2.0 con las 20 entradas publicadas más recientes en `{lang}` (`en` o `es`). El
título y la descripción salen de la configuración del sitio en ese idioma o, si no hay, del
nombre y la descripción del sitio. `/rss.xml`, sin idioma, sirve el feed del idioma por
defecto (el primero de `languages`). El `<guid>` de cada elemento es su enlace permanente, y
las entradas con imagen de portada llevan una etiqueta `<enclosure>`.
