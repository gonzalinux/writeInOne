# Subdominios

La forma más rápida de poner un blog en marcha: elige una etiqueta y estará disponible al
instante en `{etiqueta}.writeinone.com`, sin DNS, sin certificado y sin verificación. Está
cubierto por nuestro certificado comodín y nuestro DNS, así que no tienes que demostrar
que es tuyo.

## Crear uno

En la pestaña **General** del formulario del sitio, elige **Free subdomain** y escribe una
etiqueta en el campo **Subdomain**. Mientras escribes, el formulario comprueba la
disponibilidad y muestra "`{etiqueta}.writeinone.com` is available" o el motivo por el que
no lo está. Es la misma comprobación que se usa al cambiar el nombre de un sitio más
adelante.

Pulsa **Create site**. Queda verificado de inmediato y será visible en cuanto publiques
una entrada: no hay nada más que configurar.

## Reglas de las etiquetas

- Entre 3 y 30 caracteres
- Solo minúsculas, dígitos y guiones interiores (no puede empezar ni terminar con guion)
- Algunas etiquetas están reservadas y no se pueden usar: `www`, `admin`, `api`, `blog`,
  `mail`, `email`, `smtp`, `imap`, `verify`

## Cambiar o liberar una etiqueta

Al cambiar el subdominio de un sitio (edita el sitio, cambia el campo **Subdomain** y
guarda) o al eliminar el sitio, la etiqueta antigua queda reservada durante **7 días**. En
ese plazo nadie más puede quedársela, ni siquiera tú desde otra cuenta. Puedes recuperarla
creando un sitio con esa misma etiqueta, o cambiando otro a ella, antes de que termine el
plazo. Después queda libre para cualquiera.

## Pasar a tu propio dominio más adelante

Un sitio con subdominio no te ata a nada: puedes pasarlo a un dominio propio en cualquier
momento editando el sitio y eligiendo **My own domain**. Consulta
[Tu propio dominio](/docs/es/guides/proxy-domains).
