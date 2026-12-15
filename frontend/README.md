# Frontend FoodStore (v4 estable con npm)

## Requisitos
- Node 20 LTS
- npm 10+ / 11+

## Instalación y ejecución
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

## URL de login
Abrí la URL que muestre Vite y entrá a:
- `/src/pages/auth/login/login.html`

## Credenciales válidas
### Administrador
- **Email:** `admin@foodstore.com`
- **Contraseña:** `admin123`

### Cliente
- **Email:** `cliente@foodstore.com`
- **Contraseña:** `1234`

## Nota importante
Los usuarios vienen del archivo:
- `public/data/usuarios.json`

En esta v4 el frontend normaliza automáticamente:
- `email -> mail`
- `CLIENTE -> USUARIO`

para que el login y las rutas funcionen con los datos del profesor.