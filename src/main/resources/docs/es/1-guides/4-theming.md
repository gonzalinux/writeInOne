# Personalización

Todos los blogs cargan primero la hoja de estilos por defecto y después tu CSS, así que
cualquier selector que definas sustituye al original. Solo tienes que escribir lo que
quieras cambiar. Hay dos formas de hacerlo:

- **Styles URL**: en la pestaña **Appearance** del formulario del sitio, indica en **Styles
  URL** una hoja de estilos alojada por ti. Es buena opción si ya tienes un proceso para
  generarla.
- **Style Editor**: ábrelo desde la tarjeta del sitio en el panel (o desde el enlace de la
  pestaña Appearance, una vez guardado el sitio). Es una vista dividida en directo: a la
  izquierda, la portada, la entrada y la página 404 de tu blog; a la derecha, un editor de
  CSS que actualiza la vista mientras escribes. Pasa el ratón por cualquier elemento para
  ver su selector en la barra de estado. Se guarda en el CSS propio del sitio (máximo
  25.000 caracteres), sin necesidad de alojar nada.

Puedes combinar las dos: primero se carga la Styles URL y encima el CSS propio.

## Variables CSS

La forma más sencilla de cambiar el aspecto de un blog es redefinir las variables de
diseño en `:root`. Al cambiar una variable, el cambio llega a todos los elementos que la
usan.

```css
:root {
    --bg:   #fff;     /* fondo de la página */
    --fg:   #1a1a1a;  /* texto principal y enlaces */
    --border: #e5e5e5; /* líneas: cabecera, pie, separadores y bordes de tabla */
    --muted:   #888;  /* fechas, enlace de volver, texto del pie, etiquetas discretas */
    --muted-2: #555;  /* enlaces del menú, extracto, datos secundarios */
    --muted-3: #444;  /* extracto en la tarjeta de la entrada */
    --surface: #f6f6f6; /* fondo de las cabeceras de tabla y del índice de contenidos */

    /* Etiquetas */
    --tag-bg: #f0f0f0;
    --tag-fg: #555;

    /* Citas */
    --blockquote-border: #ddd;
    --blockquote-fg:     #666;

    /* Bloques de código */
    --code-bg:        #f6f6f6; /* fondo de los bloques de código */
    --inline-code-bg: #f0f0f0; /* fondo del código en línea */

    /* Botón de copiar dentro de los bloques de código */
    --copy-btn-bg:     #fff;
    --copy-btn-border: #ddd;
    --copy-btn-fg:     #555;
}
```

Para el modo oscuro, redefine las mismas variables en `html.dark`. Consulta
[más abajo](#modo-oscuro) cuándo se aplica esa clase:

```css
html.dark {
    --bg:     #111;
    --fg:     #e0e0e0;
    --border: #2a2a2a;
    /* … y así sucesivamente */
}
```

## Elementos globales

| Selector     | A qué da estilo                                                               |
|--------------|-------------------------------------------------------------------------------|
| `body`       | Fondo de la página, tipografía base, tamaño, interlineado y color del texto   |
| `a`          | Color por defecto de los enlaces (lo heredan del elemento padre)              |
| `a:hover`    | Enlace al pasar el ratón                                                      |
| `.container` | La columna central de contenido (ancho máximo de 720 px con margen interior)  |

## Cabecera y navegación

La cabecera aparece en la parte superior de todas las páginas. Se construye con los enlaces
que definas para cada idioma en la pestaña **Languages** del formulario del sitio (**+ Add
link** en "Navigation links").

| Selector             | A qué da estilo                                            |
|----------------------|------------------------------------------------------------|
| `header`             | La barra superior: fondo, borde y espaciado                |
| `nav`                | Fila con el nombre del sitio y los enlaces                 |
| `.site-name`         | El título o logo con enlace, arriba a la izquierda         |
| `.nav-links`         | La lista `<ul>` de enlaces de navegación                   |
| `.nav-links a`       | El texto de cada enlace de navegación                      |
| `.nav-links a:hover` | Enlace de navegación al pasar el ratón                     |
| `.theme-btn`         | El botón de tema claro/oscuro de la barra                  |
| `.theme-btn:hover`   | Botón de tema al pasar el ratón                            |
| `.rss-btn`           | El icono con enlace al feed RSS de la barra                |
| `.rss-btn:hover`     | Botón de RSS al pasar el ratón                             |

## Pie de página

| Selector | A qué da estilo                                                |
|----------|----------------------------------------------------------------|
| `footer` | La barra inferior: borde, espaciado, tamaño de letra y color   |

Su texto sale del campo **Footer text** de la misma pestaña **Languages**.

## Página de lista de entradas

La portada, que muestra todas las entradas publicadas.

| Selector                    | A qué da estilo                                                        |
|-----------------------------|------------------------------------------------------------------------|
| `.site-hero`                | Contenedor del título y la descripción del sitio, encima de la lista   |
| `.site-hero h1`             | Título del sitio dentro de ese bloque                                  |
| `.site-description`         | Descripción breve bajo el título del sitio                             |
| `.post-list`                | El `<ul>` que contiene todas las tarjetas                              |
| `.post-card`                | Una entrada de la lista                                                |
| `.post-card__cover`         | La imagen de portada, encima del contenido de la tarjeta               |
| `.post-card__meta`          | Fila con la fecha de publicación (y otros datos)                       |
| `.post-card__title`         | El título de la entrada en la tarjeta                                  |
| `.post-card__title a`       | El enlace del título                                                   |
| `.post-card__title a:hover` | Enlace del título al pasar el ratón                                    |
| `.post-card__excerpt`       | El extracto bajo el título                                             |
| `.post-card__tags`          | Fila con las etiquetas de la tarjeta                                   |
| `.empty-state`              | Mensaje que aparece cuando aún no hay entradas publicadas              |

### Barra de búsqueda y filtros

El buscador por título, el buscador de etiquetas y el botón de orden que aparecen encima de
la lista. Con JavaScript, las búsquedas se actualizan mientras escribes, sin recargar la
página; sin él, funcionan como un formulario normal.

| Selector                     | A qué da estilo                                                                        |
|------------------------------|----------------------------------------------------------------------------------------|
| `.search-bar`                | Fila con el buscador, las etiquetas, el orden y los botones                            |
| `.search-bar__input`         | El campo de texto para buscar entradas                                                 |
| `.search-bar__btn`           | El botón de buscar (se oculta cuando JS activa la búsqueda en directo)                 |
| `.search-bar__sort`          | El enlace para alternar entre más recientes y más antiguas                             |
| `.search-bar__clear`         | El enlace para limpiar, visible cuando hay una búsqueda, etiqueta u orden activos      |
| `.filter-label`              | La línea que indica la etiqueta por la que se filtra, encima de la lista               |
| `.tag-select`                | Contenedor del buscador de etiquetas y su desplegable                                  |
| `.tag-select__control`       | La caja con borde que contiene el campo (igual que `.search-bar__input`)               |
| `.tag-select__control input` | El propio campo de texto, dentro de `.tag-select__control`                             |
| `.tag-select__menu`          | El desplegable con las etiquetas que coinciden mientras escribes                       |
| `.tag-select__item`          | Una etiqueta sugerida en el desplegable                                                |
| `.tag-select__item:hover`    | Etiqueta sugerida al pasar el ratón                                                    |
| `.tag-select__empty`         | Mensaje del desplegable cuando ninguna etiqueta coincide                               |

### Paginación

| Selector                 | A qué da estilo                                                  |
|--------------------------|------------------------------------------------------------------|
| `.pagination`            | Contenedor de los enlaces de página y el contador                |
| `.pagination__btn`       | Cada enlace a la página más reciente o más antigua               |
| `.pagination__btn:hover` | Enlace de paginación al pasar el ratón                           |
| `.pagination__info`      | El contador de páginas, "1 / 3"                                  |

## Página de una entrada

La vista completa de una entrada.

| Selector                     | A qué da estilo                                                                        |
|------------------------------|----------------------------------------------------------------------------------------|
| `.post-header`               | Contenedor de toda la cabecera (enlace de volver, datos, título y portada)             |
| `.post-header__back`         | El enlace para volver a todas las entradas                                             |
| `.post-header__back:hover`   | Enlace de volver al pasar el ratón                                                     |
| `.post-header__meta`         | Fila con la fecha de publicación y el tiempo de lectura                                |
| `.post-header__reading-time` | El texto con los minutos de lectura, junto a la fecha                                  |
| `.post-header__title`        | El título grande de la entrada (`<h1>`)                                                |
| `.post-header__excerpt`      | El extracto o subtítulo en cursiva bajo el título                                      |
| `.post-header__tags`         | Fila de etiquetas en la cabecera                                                       |
| `.post-header__cover`        | La imagen de portada a todo el ancho, bajo la cabecera                                 |
| `.post-body`                 | El `<div>` que contiene el Markdown ya convertido                                      |

### Índice de contenidos

Las entradas con tres o más encabezados `##` / `###` tienen un bloque plegable "Contenido"
entre la cabecera y el cuerpo. Aparece cerrado, y cada elemento enlaza con su encabezado.

| Selector         | A qué da estilo                                                       |
|------------------|-----------------------------------------------------------------------|
| `.toc`           | La caja `<details>`: fondo, borde y espaciado                         |
| `.toc summary`   | El texto "Contents" / "Contenido" que se pulsa para abrirlo           |
| `.toc ol`        | La lista de elementos                                                 |
| `.toc li`        | Un elemento                                                           |
| `.toc .toc__sub` | Un elemento de un encabezado `###` (con sangría bajo su `##`)         |
| `.toc a`         | Los enlaces (`.toc a:hover` al pasar el ratón)                        |

### Botones de compartir

Una fila de enlaces para compartir al final de cada entrada. Los administradores del sitio
pueden desactivarla en los ajustes ("Show share buttons"). Cada red tiene su propia clase,
así que puedes ocultar una con, por ejemplo, `.share__link--facebook { display: none; }`.

| Selector               | A qué da estilo                                                                          |
|------------------------|------------------------------------------------------------------------------------------|
| `.share`               | La fila `<footer>` con el texto y los botones                                            |
| `.share__label`        | El texto "Share" / "Compartir"                                                           |
| `.share__link`         | Todos los botones de compartir (los enlaces y el de copiar)                              |
| `.share__link:hover`   | Botón de compartir al pasar el ratón                                                     |
| `.share__link--x` `.share__link--bluesky` `.share__link--linkedin` `.share__link--facebook` | El enlace de cada red |
| `.share__link--copy`   | El botón de copiar el enlace (recibe `.copied` durante 2 s al pulsarlo)                  |
| `.share__link--native` | Abre el menú de compartir del dispositivo; solo aparece donde es compatible              |

### Cuerpo de la entrada: elementos de Markdown

Estos selectores dan estilo al contenido de la entrada. Todos van dentro de `.post-body`,
así que no afectan al resto de la página.

| Selector                                                        | A qué da estilo                                                         |
|-----------------------------------------------------------------|-------------------------------------------------------------------------|
| `.post-body h1` `.post-body h2` `.post-body h3` `.post-body h4` | Encabezados de la entrada                                               |
| `.post-body p`                                                  | Párrafos                                                                |
| `.post-body ul` `.post-body ol`                                 | Listas con viñetas y numeradas                                          |
| `.post-body li`                                                 | Elementos de una lista                                                  |
| `.post-body blockquote`                                         | Citas (con un borde a la izquierda por defecto)                         |
| `.post-body pre`                                                | Bloques de código                                                       |
| `.post-body code`                                               | Código en línea                                                         |
| `.post-body pre code`                                           | Código dentro de un bloque (anula el fondo del código en línea)         |
| `.post-body img`                                                | Imágenes de la entrada                                                  |
| `.post-body a`                                                  | Enlaces del cuerpo de la entrada                                        |
| `.post-body hr`                                                 | Líneas horizontales (`---`)                                             |
| `.post-body table`                                              | Tablas                                                                  |
| `.post-body th` `.post-body td`                                 | Celdas de cabecera y de datos                                           |

## Página 404

| Selector              | A qué da estilo                                                   |
|-----------------------|-------------------------------------------------------------------|
| `.not-found`          | Contenedor del bloque 404: controla el espacio superior           |
| `.not-found__code`    | El número "404" grande                                            |
| `.not-found__title`   | El encabezado de página no encontrada                             |
| `.not-found__message` | El texto explicativo bajo el encabezado                           |
| `.not-found__back`    | El enlace de volver (también lleva `.post-header__back`)          |

## Componentes compartidos

| Selector | A qué da estilo                                                                           |
|----------|-------------------------------------------------------------------------------------------|
| `.tag`   | Una etiqueta, tanto en las tarjetas de la lista como en la cabecera de la entrada         |

## Modo oscuro

Cuando un sitio tiene marcada la opción **Enable theme switcher** en la pestaña
**Appearance**, el blog añade `class="dark"` al elemento `<html>` siempre que el modo
oscuro está activo, ya sea por el botón o por `prefers-color-scheme`. En la primera visita
se sigue el ajuste del sistema operativo (y sus cambios en directo) hasta que la persona
pulsa el botón; a partir de ahí se recuerda su elección. Sin el selector de tema, el blog
se queda en el único tema configurado. Usa `html.dark` en tu hoja de estilos para los
cambios del modo oscuro.

### Ejemplo: tema claro por defecto con cambios para el oscuro

```css
/* Tema claro por defecto */
body {
    background: #fff;
    color: #1a1a1a;
}

header, footer {
    border-color: #e5e5e5;
}

.tag {
    background: #f0f0f0;
    color: #555;
}

.post-body pre {
    background: #f6f6f6;
}

/* Cambios para el oscuro: se aplican cuando existe html.dark */
html.dark body {
    background: #0f0f0f;
    color: #e8e8e8;
}

html.dark header,
html.dark footer {
    border-color: #2a2a2a;
}

html.dark .site-name {
    color: #fff;
}

html.dark .nav-links a {
    color: #aaa;
}

html.dark .tag {
    background: #2a2a2a;
    color: #aaa;
}

html.dark .post-body blockquote {
    border-left-color: #444;
    color: #aaa;
}

html.dark .post-body pre {
    background: #1a1a1a;
}

html.dark .post-body code {
    background: #1e1e1e;
    color: #e8e8e8;
}
```
