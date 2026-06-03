# E-Market Backend — Spring Boot REST API

API REST para el sistema de e-commerce E-Market, construida sobre Spring Boot 3.2,
persistencia SQLite con JPA/Hibernate y los cuatro patrones de diseño originales
completamente integrados en la arquitectura REST.

## Requisitos

- Java 17+
- Maven 3.9+ (o usar `./mvnw` incluido, que lo descarga automáticamente)

## Ejecutar

```bash
cd emarket-backend
./mvnw spring-boot:run
# Disponible en http://localhost:8080
```

La base de datos `emarket.db` se crea automáticamente en la raíz del proyecto.
Los datos de prueba se cargan al primer inicio (21 productos, 2 usuarios).

**Credenciales de prueba:**
| Usuario       | Email                    | Password    |
|---------------|--------------------------|-------------|
| Admin         | admin@emarket.com        | admin123    |
| Cliente       | cliente@emarket.com      | cliente123  |

---

## Endpoints REST

### Auth — `/api/auth`
| Método | Ruta         | Body                              | Respuesta |
|--------|--------------|-----------------------------------|-----------|
| POST   | `/registro`  | `{nombre, email, password, rol}`  | 201 UsuarioResponse |
| POST   | `/login`     | `{email, password}`               | 200 UsuarioResponse |

### Catálogo — `/api/catalogo`
| Método | Ruta                              | Respuesta |
|--------|-----------------------------------|-----------|
| GET    | `/productos?nombre=`              | Lista de productos |
| GET    | `/categorias`                     | Árbol de categorías |
| GET    | `/categorias/{nombre}/productos`  | Productos de la rama |

### Carrito — `/api/carrito/{clienteId}`
| Método | Ruta                    | Body                    |
|--------|-------------------------|-------------------------|
| GET    | `/{clienteId}`          | —                       |
| POST   | `/{clienteId}/items`    | `{productoId, cantidad}`|
| PUT    | `/{clienteId}/items/{productoId}` | `{cantidad}` |
| DELETE | `/{clienteId}/items/{productoId}` | —            |
| DELETE | `/{clienteId}`          | —                       |

### Pedidos — `/api/pedidos`
| Método | Ruta                    | Body / Notes |
|--------|-------------------------|--------------|
| POST   | `/confirmar`            | `{clienteId, metodoPago}` — metodoPago: TARJETA/PAYPAL/TRANSFERENCIA |
| GET    | `/cliente/{clienteId}`  | Pedidos del cliente |
| GET    | `/`                     | Todos (admin) |
| PATCH  | `/{pedidoId}/estado`    | `{adminId}` — solo administradores |

---

## Integración de Patrones de Diseño con la Arquitectura REST

### Strategy — Métodos de Pago

**Clases:** `patron/strategy/MetodoPago.java` (interface), `TarjetaCredito`, `PayPal`, `Transferencia`

El endpoint `POST /api/pedidos/confirmar` recibe `metodoPago: "TARJETA"|"PAYPAL"|"TRANSFERENCIA"`.
`PedidoService.crearMetodoPago()` instancia la estrategia concreta y llama `procesarPago(total)`.
El cliente REST desacopla completamente la elección del algoritmo: agregar un nuevo método de pago
solo requiere crear una nueva clase que implemente `MetodoPago` y mapearla en el switch (OCP).

### Observer — Notificaciones de Cambio de Estado

**Clases:** `patron/observer/Observer.java` (interface), `EmailNotificacion`, `SMSNotificacion`, `PushNotificacion`

Los tipos de notificación del cliente se persisten como `List<String>` (`tiposNotificacion`)
en la tabla `cliente_notificaciones`. Al ejecutar `PATCH /api/pedidos/{id}/estado`,
`PedidoService.avanzarEstado()` llama `cliente.construirObservers()` que instancia los
observers concretos a partir de los tipos almacenados, los registra en el `Pedido` y el
patron notifica automáticamente a todos (imprime en consola del servidor).
Esto integra la persistencia JPA con el flujo Observer sin acoplar las clases del patrón a Spring.

### State — Ciclo de Vida del Pedido

**Clases:** `patron/state/EstadoPedido.java` (interface), `EstadoPendiente`, `EstadoPagado`, `EstadoEnviado`, `EstadoEntregado`

El estado se persiste como enum `EstadoNombre` (String en SQLite). Al cargar un `Pedido`
desde la DB, `@PostLoad reconstruirEstado()` instancia el objeto `EstadoPedido` correcto.
Al llamar `avanzarEstado()`, el estado actual decide la transición sin condicionales en el
controlador ni en el servicio. `EstadoEntregado.avanzar()` lanza `EMarketException` que
el `GlobalExceptionHandler` convierte en HTTP 400, cerrando el ciclo REST → patrón → HTTP.

### Composite — Jerarquía de Categorías

**Clases:** `model/Categoria.java` con auto-referencia JPA `@ManyToOne parent` / `@OneToMany subcategorias`

El endpoint `GET /api/catalogo/categorias` retorna el árbol completo.
`GET /api/catalogo/categorias/{nombre}/productos` usa `Categoria.buscarPorNombre()` recursivo
y luego `listarTodosLosProductos()` que traversa toda la rama del árbol, exactamente como
en la versión consola pero ahora expuesto como REST. La jerarquía de 3 niveles
(Catálogo Tech → Marca → Tipo) se persiste en una sola tabla con columna `parent_id`.

---

## Arquitectura de Paquetes

```
com.emarket/
├── config/       CorsConfig, DataInitializer
├── model/        Entidades JPA (Usuario, Cliente, Administrador, Producto, Categoria, Pedido, ItemCarrito, EstadoNombre)
├── patron/       Patrones de diseño puros (sin anotaciones JPA)
│   ├── strategy/ MetodoPago, TarjetaCredito, PayPal, Transferencia
│   ├── observer/ Observer, EmailNotificacion, SMSNotificacion, PushNotificacion
│   └── state/    EstadoPedido, EstadoPendiente, EstadoPagado, EstadoEnviado, EstadoEntregado
├── repository/   Interfaces Spring Data JPA
├── service/      Lógica de negocio (AuthService, CatalogoService, CarritoService, PedidoService)
├── controller/   Controladores REST
├── dto/          Objetos de transferencia de datos
└── exception/    EMarketException, GlobalExceptionHandler
```
