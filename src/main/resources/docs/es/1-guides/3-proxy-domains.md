# Tu propio dominio

Puedes servir un blog desde un dominio que ya tienes, en la raíz (`example.com`) o bajo una
ruta (`example.com/blog`), poniendo delante tu propio proxy inverso. En este modo no
guardamos ningún certificado ni configuramos ningún DNS: todo eso es cosa de tu proxy, y
por eso es gratuito e ilimitado.

No se admiten subdominios de *tu* dominio (`blog.example.com`), solo un prefijo de ruta en
un dominio cuyo TLS ya gestionas tú. Los subdominios por usuario necesitarían un
certificado por sitio en la puerta de enlace, y eso no está disponible.

## 1. Apunta tu proxy a WriteInOne

Tu proxy tiene que reenviar a WriteInOne las peticiones de la ruta del blog, añadiendo dos
cabeceras a cada petición:

| Cabecera             | Valor                                                                          |
|----------------------|--------------------------------------------------------------------------------|
| `X-Site-Host`        | el dominio que hay que resolver, p. ej. `example.com`                          |
| `X-Forwarded-Prefix` | la ruta donde está montado el blog, p. ej. `/blog` (vacía si está en la raíz)  |

Si el prefijo es incorrecto, los enlaces internos del blog darán 404, porque todas las
páginas construyen sus enlaces a partir de `X-Forwarded-Prefix`.

Ejemplo de configuración de `nginx` con el blog montado en `/blog`:

```nginx
location /blog/ {
    proxy_pass http://writeinone-upstream/blog/;
    proxy_set_header X-Site-Host   example.com;
    proxy_set_header X-Forwarded-Prefix /blog;
}
```

## 2. Indica el dominio en el sitio

En la pestaña **General** del formulario del sitio, elige **My own domain** y rellena:

- **Domain**: p. ej. `example.com`
- **Path prefix** (opcional): p. ej. `blog`, si el blog está en `example.com/blog`; déjalo
  vacío si se sirve en la raíz

Guarda. El sitio queda **pendiente de verificación** y no será accesible como blog hasta
que la supere.

## 3. Verifica que es tuyo

Cuando tu proxy esté configurado y reenvíe bien las peticiones, la tarjeta del sitio en el
panel mostrará la insignia **Pending verification**. Púlsala: el diálogo te da la URL
exacta a la que WriteInOne tiene que llegar a través de tu proxy
(`https://example.com/blog/_verify`, o sin el prefijo si está en la raíz). Se comprueba
automáticamente cada pocos minutos y, cuando funciona, la insignia cambia a **✓ Verified**.

Tienes 48 horas antes de que un intento sin verificar pase a **Verification expired**. Si
ocurre, o si la configuración de tu proxy cambia más adelante, deja de reenviar las
cabeceras y un sitio ya verificado pierde la verificación, vuelve a abrir la insignia y
pulsa **Request re-verification** cuando hayas arreglado el proxy.

## Usar un dominio que ya tiene otro sitio

Si el dominio (o la combinación de dominio y prefijo) ya lo usa otro sitio, el formulario
muestra un error y no guarda. Los dominios propios no tienen un plazo de reserva como el de
las [etiquetas de subdominio](/docs/es/guides/subdomains): la propiedad se demuestra con la
verificación, no por haber llegado primero.
