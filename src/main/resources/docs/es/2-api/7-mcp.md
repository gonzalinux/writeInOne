# Servidor MCP

WriteInOne ofrece un servidor [MCP](https://modelcontextprotocol.io) en `POST /mcp` para que
los agentes de IA (Claude Code, Cursor, Codex, etc.) puedan crear entradas directamente. Está
alojado junto al resto de la API: no hay nada más que instalar ni ejecutar.

La autenticación es el mismo [bearer token](/docs/es/api/authentication) que en la API REST. La
clave hereda el acceso de su propietario en cada sitio, como en todas partes. Si se llama a una
herramienta sobre un sitio del que el propietario no es miembro, ocurre lo mismo que en la API
REST: un error equivalente a `404`, no a `403`, para no revelar si el sitio existe.

## Conectar un cliente

Apunta tu cliente MCP a:

```
https://writeinone.com/mcp
```

con una cabecera `Authorization: Bearer <key>`, generada en la página **Service Accounts** del
panel. La configuración exacta depende del cliente:

### Claude Code

```bash
claude mcp add --transport http writeinone https://writeinone.com/mcp \
  --header "Authorization: Bearer a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9"
```

Esto guarda el servidor en el ámbito local. Añade `--scope project` para compartirlo mediante
`.mcp.json`, de modo que el resto del equipo lo tenga al clonar el repositorio (cada persona
seguirá necesitando su propia clave).

### Claude Cowork (también claude.ai y Claude Desktop)

Todos comparten la misma interfaz de conectores. Ve a **Customize > Connectors > Add custom
connector**, pega `https://writeinone.com/mcp` como URL, abre **Request headers** y añade:

| Campo | Valor |
|-------|-------|
| Header name | `authorization` |
| Header value | `Bearer a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9` |
| Required | yes |

La autenticación por cabeceras está en beta en claude.ai. Si aún no está disponible en tu
cuenta, pide acceso a tu contacto en Anthropic.

### Cursor

Añade a `.cursor/mcp.json` (proyecto) o `~/.cursor/mcp.json` (global):

```json
{
  "mcpServers": {
    "writeinone": {
      "url": "https://writeinone.com/mcp",
      "headers": { "Authorization": "Bearer a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9" }
    }
  }
}
```

### Codex

Añade a `~/.codex/config.toml` (o a `.codex/config.toml` en un proyecto de confianza), con la
clave en una variable de entorno y no en el propio archivo:

```toml
[mcp_servers.writeinone]
url = "https://writeinone.com/mcp"
bearer_token_env_var = "WRITEINONE_MCP_KEY"
```

o, de forma equivalente, desde la línea de comandos:

```bash
codex mcp add writeinone --url https://writeinone.com/mcp \
  --bearer-token-env-var WRITEINONE_MCP_KEY
```

### opencode

Añade a `opencode.json`:

```json
{
  "mcp": {
    "writeinone": {
      "type": "remote",
      "url": "https://writeinone.com/mcp",
      "headers": { "Authorization": "Bearer a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9" }
    }
  }
}
```

El servidor no guarda estado: nunca emite un ID de sesión y responde a cada petición con un
único objeto JSON, sin abrir un stream SSE. Es el comportamiento estándar de
[Streamable HTTP](https://modelcontextprotocol.io/specification/2025-06-18/basic/transports)
(asignar una sesión es opcional en la especificación) y los principales clientes ya lo admiten.

## Herramientas

| Herramienta | Qué hace |
|-------------|----------|
| `list_sites` | Lista los sitios a los que tiene acceso el propietario de la clave, con su rol en cada uno |
| `list_posts` | Lista las entradas de un sitio, con filtros por `status`, `tag` y `search` |
| `get_post` | Obtiene el contenido **publicado** de una entrada por `siteId` + `lang` + `slug` |
| `list_tags` | Lista las etiquetas de un sitio |
| `create_draft` | Crea una entrada en borrador (`status: draft`) con una o varias traducciones |
| `edit` | Edita la portada o las traducciones de una entrada. Editar una traducción crea una nueva **versión en borrador** (consulta las [versiones](/docs/es/api/posts#versiones-de-una-entrada)) sin tocar el contenido publicado |
| `list_versions` | Lista el historial de versiones (borradores y publicadas) de una traducción |
| `publish` | Publica una o varias versiones en borrador (una llamada puede abarcar varios idiomas). La primera vez que se publica una traducción, publica también la entrada |
| `unpublish` | Retira una entrada publicada (`status` vuelve a `draft`) sin tocar su contenido ni su historial |
| `schedule` | Programa una entrada para que se publique sola más adelante |
| `update_site_config` | Actualiza el CSS y el favicon de un sitio, y el menú, pie, título y descripción de cada idioma |

Llama a `tools/list` desde un cliente conectado para ver el JSON Schema completo de los
argumentos de cada herramienta.

**`create_draft` solo crea entradas nuevas**; no puede editar una existente. Para eso está
`edit`: si la entrada ya tiene una traducción publicada en ese idioma, añade una versión en
borrador sin tocar lo publicado; si aún no tiene ese idioma, crea la traducción directamente,
igual que `create_draft`, porque todavía no hay nada publicado que proteger. La excepción a este
modelo de borrador y revisión es `coverUrl`: como en la API REST, cambia la entrada publicada al
momento, sin versiones ni publicación. `edit` nunca cambia las etiquetas.

**El flujo completo de un agente es `create_draft` → `edit` → `publish`.** `publish` acepta
`lang` + `versionId` para publicar una traducción, o un mapa `versions` (p. ej.
`{"en": 12, "es": 13}`) para publicar varias en la misma llamada, muy útil cuando las
traducciones de una entrada deben salir a la vez. No hay un paso aparte para publicar la
entrada: al publicar la primera versión de una traducción, la entrada también pasa a
`published`, porque nada es visible hasta que se cumplen ambas cosas. Nunca afecta a una
traducción que no se nombre en la llamada: publicar "en" no muestra un "es" en borrador que no
hayas incluido. La misma herramienta sirve para volver atrás: publica de nuevo una versión
anterior. `unpublish` es la operación inversa a nivel de entrada: la oculta sin descartar nada,
así que al publicarla de nuevo (con el `publish` de la entrada en REST, o con `publish` aquí y
el mismo `versionId`) vuelve exactamente lo que había.

**Lo que limita la publicación es el rol, no las herramientas disponibles**, igual que en la API
REST: `publish`, `unpublish` y `schedule` requieren `editor` o `admin` en el sitio (la
comprobación `requirePublish()` de `PostService`). Da a una cuenta de servicio el rol `writer` si
quieres que cree y edite borradores pero nunca publique ni retire nada; al llamar a cualquiera de
esas tres herramientas recibirá un error de permisos `-32002`, igual que en la API REST.

**`update_site_config` requiere `admin`**, un nivel por encima de las herramientas de publicación.
Todos sus campos son opcionales: solo cambian los que envías y el resto del sitio conserva su
valor. Como `sites.config` se guarda en un único bloque JSONB, la herramienta lee primero el sitio
y combina tus cambios antes de guardar, así que cambiar solo `en.title` no borra `es`, el favicon
ni nada más.

Hay algo que esta herramienta **no puede tocar a propósito**: los fragmentos `headHtml` y
`bodyHtml` del sitio (HTML sin escapar que se inserta en todas las páginas: scripts del tema,
analítica y similares). Solo los puede editar una persona desde el panel. A diferencia de quien
edita su propio sitio a mano, un agente MCP puede estar procesando contenido externo no fiable como
parte de su trabajo (por ejemplo, resumir un artículo en un borrador), lo que lo convierte en un
objetivo más realista para una inyección de prompts que intente colar una etiqueta `<script>` en
todas las páginas. Nada más en esta herramienta es bastante más peligroso que lo que ya puede hacer
con el contenido de las entradas, así que solo se excluyen esos dos campos.

## Errores

Los errores de MCP usan el formato estándar de JSON-RPC, no el `{error, details}` del resto de la
[API](/docs/es/api/errors):

```json
{ "jsonrpc": "2.0", "id": 1, "error": { "code": -32001, "message": "Site with id 42 not found" } }
```

| Código | Significado |
|--------|-------------|
| `-32001` | No encontrado: el sitio o la entrada no existe, o el propietario de la clave no tiene acceso |
| `-32002` | Prohibido: el propietario de la clave tiene acceso, pero no el rol que exige la acción |
| `-32003` | Conflicto: el slug de una traducción coincide con otro del mismo sitio e idioma |
| `-32601` | Método o herramienta no encontrados |
| `-32602` | Parámetros no válidos: faltan argumentos, están mal formados o su combinación no se admite (p. ej. pasar `postId` a `create_draft`) |
| `-32603` | Error interno: puedes reintentar, y avisar si persiste |
