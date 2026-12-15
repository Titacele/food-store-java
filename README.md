# FoodStore TPI - v4 estable

## Estructura
- `frontend/` → Vite + TypeScript
- `backend/` → Java + JPA/Hibernate + H2

---

# Cómo correr el frontend
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

## Login del frontend
Entrar a:
- `/src/pages/auth/login/login.html`

### Credenciales de prueba
**Administrador**
- email: `admin@foodstore.com`
- password: `admin123`

**Cliente**
- email: `cliente@foodstore.com`
- password: `1234`

> Los usuarios están en `frontend/public/data/usuarios.json`.

---

# Cómo correr el backend
```bash
cd backend
chmod +x gradlew
./gradlew run
```

Si preferís, abrí la carpeta `backend/` en IntelliJ y ejecutá:
- `ar.edu.tup.programacion3.Main`

---

# Correcciones de la v4
- frontend preparado para correr con **npm**
- login corregido con credenciales reales
- adaptación de los JSON del profesor al modelo del frontend:
  - `email -> mail`
  - `CLIENTE -> USUARIO`
  - `categorias[] -> categoriaId`
  - `pedido.usuario.id -> idUsuario`
  - `detalle.producto.id -> idProducto`

## v5
- Se agregaron imágenes placeholder en `frontend/public/images/` y se corrigieron las rutas de `productos.json` y `categorias.json`.


## Enlace al video
https://youtu.be/lUFTOjT-nuM

