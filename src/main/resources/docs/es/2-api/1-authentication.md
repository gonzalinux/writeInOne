# Autenticación

Esta sección documenta la **API externa**, la misma que usa el [servidor MCP de
WriteInOne](/docs/es/api/mcp). Es independiente del panel de administración que usarías a
mano (para eso, consulta las [Guías](/docs/es/guides/quickstart)).

Todas las peticiones se autentican con el token de una cuenta de servicio, enviado como
bearer token:

```
Authorization: Bearer a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9
```

Genera un token en la página **Service Accounts** del panel. Es una cadena hexadecimal
aleatoria de 64 caracteres, sin prefijo, que se muestra una sola vez al crearla y que en el
servidor solo se guarda como hash, así que guárdala enseguida. El token hereda el acceso
que tenga su propietario en cada sitio: no hay un sistema de permisos aparte que
configurar. Puedes revocar o rotar los tokens en cualquier momento, y la revocación tiene
efecto inmediato.

## URL base

```
https://writeinone.com
```

Todos los endpoints de esta sección son relativos a ella.
