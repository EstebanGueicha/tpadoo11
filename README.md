# E-Market — Instalación y Ejecución

## Requisitos

### Backend
- **Java 17** (JDK) — [descargar](https://adoptium.net/)
- Maven no es necesario instalarlo; el proyecto incluye el Maven Wrapper (`mvnw`) que descarga Maven 3.9.6 automáticamente

### Frontend
- **Node.js 18+** — [descargar](https://nodejs.org/)
- **npm** (viene incluido con Node.js)

---

## Instalación

### Backend

No requiere instalación adicional. El primer `./mvnw spring-boot:run` descarga las dependencias automáticamente.

### Frontend

```bash
cd emarket-frontend
npm install
```

---

## Ejecución

### Backend (Spring Boot — puerto 8080)

```bash
cd emarket-backend
./mvnw spring-boot:run
```

La base de datos SQLite (`emarket.db`) se crea automáticamente en el primer arranque junto con los datos de prueba.

### Frontend (Astro — puerto 4321)

```bash
cd emarket-frontend
npm run dev
```

---

## Acceso

| URL | Descripción |
|-----|-------------|
| `http://localhost:4321` | Aplicación web (frontend) |
| `http://localhost:8080` | API REST (backend) |

### Usuarios de prueba

| Rol | Email | Contraseña |
|-----|-------|------------|
| Administrador | admin@emarket.com | admin123 |
| Cliente | cliente@emarket.com | cliente123 |

---

## Estructura del proyecto

```
TPADOO/
├── emarket-backend/    # Spring Boot 3.2 / Java 17 — REST API
├── emarket-frontend/   # Astro 4.x — frontend estático
└── src/                # App original Java (consola)
```
