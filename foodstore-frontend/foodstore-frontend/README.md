# Food Store - Frontend

Aplicación web e-commerce para Food Store. TypeScript + Vite + HTML5 + CSS3.

## Requisitos

- **Node.js 18+** 

## Instalación y ejecución

```bash
npm install
npm run dev
```

Configurado en http://localhost:5173 para verlo en el navegador

## Cuentas de prueba

| Rol | Email | Contraseña |
|---|---|---|
| Admin | admin@admin.com | 123456 |
| Cliente | cliente@food.com | cliente123 |


## Notas

- Los datos se leen de archivos JSON estáticos en `/data/`.
- La autenticación es solo frontend (localStorage), sin seguridad real.
- El carrito persiste en localStorage entre sesiones.
