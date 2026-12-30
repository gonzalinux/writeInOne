# Inicio rápido

WriteInOne te permite tener uno o varios blogs desde una sola cuenta, todos gestionados
desde el panel de administración en `/admin`. Esta página recorre el camino más corto
desde una cuenta nueva hasta una entrada publicada.

> El panel está por ahora en inglés, así que aquí los botones y campos aparecen con el
> nombre que verás en pantalla.

## El modelo de datos

```
Cuenta
 └─ Sitio      (un blog: tiene dominio, idiomas, tema y configuración de menú y pie)
     ├─ Entrada   (con un estado: borrador / programada / publicada)
     │   └─ Traducción   (una por idioma: título, slug, cuerpo y extracto)
     └─ Etiqueta  (propia de cada sitio, se asigna a las entradas por nombre)
```

Un **sitio** es un blog, accesible en un subdominio gestionado (`myblog.writeinone.com`)
o en tu propio dominio detrás de un proxy inverso (`example.com/blog`). Consulta
[Subdominios](/docs/es/guides/subdomains) y
[Tu propio dominio](/docs/es/guides/proxy-domains). Una **entrada** contiene una
traducción por cada idioma en el que está escrita, en Markdown.

## 1. Crea una cuenta

Ve a `/admin/register` y rellena tu nombre, tu correo y una contraseña (al menos 4
caracteres). Te enviaremos por correo un código de 6 dígitos: introdúcelo en la pantalla
siguiente para verificar tu dirección y entrarás directamente.

## 2. Crea un sitio

En el panel, pulsa **+ New site**. En la pestaña **General**:

- Ponle un nombre en **Site name**.
- En "Where will your blog live?", elige **Free subdomain** y escribe una etiqueta (el
  formulario comprueba si está disponible mientras escribes), o **My own domain** si lo
  sirves detrás de tu propio proxy inverso (consulta
  [Tu propio dominio](/docs/es/guides/proxy-domains)).

Pulsa **Create site**. Un sitio con subdominio está activo al instante; un dominio propio
necesita un paso más de verificación, explicado en su página.

Las pestañas **Appearance**, **Languages** y **Code** permiten indicar la URL de una hoja
de estilos, activar más idiomas con su propio menú y pie, e insertar HTML en el head y el
body. Nada de eso es necesario para empezar. Consulta
[Personalización](/docs/es/guides/theming) para la pestaña Appearance.

## 3. Escribe una entrada

En el panel, pulsa **Posts** en la tarjeta de tu nuevo sitio y después **+ New post**.
Cada idioma activado tiene su propia pestaña con un título y un cuerpo en Markdown. El
slug, las etiquetas y la URL de la imagen de portada son opcionales (si dejas el slug en
blanco, se genera a partir del título).

Pulsa **Save draft**.

## 4. Publícala

Vuelve a abrir la entrada y pulsa **Publish** (o **Schedule** para elegir una fecha y hora
futuras: la entrada se publicará sola cuando lleguen). La entrada ya está disponible en la
URL de tu sitio, por ejemplo `https://my-blog.writeinone.com/es/articles/hola-mundo`.

## Siguientes pasos

- [Subdominios](/docs/es/guides/subdomains): la forma más rápida de poner un blog en marcha.
- [Tu propio dominio](/docs/es/guides/proxy-domains): sirve el blog en un dominio que controlas.
- [Personalización](/docs/es/guides/theming): cambia el aspecto del blog con el Style Editor
  o con tu propia hoja de estilos.
- ¿Quieres hacer una integración en lugar de usar la interfaz? Consulta la
  [referencia de la API](/docs/es/api/authentication) para hacer llamadas HTTP, o la
  documentación del [servidor MCP](/docs/es/api/mcp) para conectar directamente un agente
  de IA (Claude Code, Cursor, etc.).
