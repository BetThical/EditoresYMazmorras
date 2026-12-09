# EditoresYMazmorras

## Nombre de usuario y apodo

La cuenta distingue dos campos:

- **`username`**: identidad única de autenticación. Se usa para iniciar sesión
  (`POST /auth/login`), como `subject` del JWT y para resolver al usuario en
  cada petición. No cambia al editar el perfil.
- **`nombre`**: apodo visible en la aplicación (cabecera, datos públicos del
  usuario, etc.). Puede ser distinto del `username` y se puede cambiar.

En el registro (`POST /auth/rexistro`) el apodo es opcional: si no se envía
(o llega vacío), el servidor usa el `username` como apodo.

```json
{
  "username": "Xabi777",
  "nombre": "Xabi",
  "email": "xabi@example.com",
  "password": "contrasena-segura"
}
```

Para cambiar solo el apodo, con el JWT en `Authorization: Bearer ...`:

```http
PATCH /usuarios/me
Content-Type: application/json

{ "nombre": "Nuevo apodo" }
```

La API completa está documentada en Swagger: `http://localhost:8081/swagger-ui/index.html`.
