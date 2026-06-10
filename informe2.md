# Informe 2 — Diseño: Diagramas UML y Patrones

> Los diagramas se incluyen en dos formatos: **imagen PNG** (embebida abajo, lista para el informe)
> y **archivo `.drawio` editable** (carpeta `diagramas/`, se abre en https://app.diagrams.net
> o con la extensión Draw.io de VS Code).

## 0. Diagrama de Casos de Uso

![Diagrama de casos de uso](diagramas/diagrama_casos_de_uso.png)

Actores: **Usuario no registrado** (solo puede registrarse), **Cliente** (navega el catálogo,
gestiona su carrito, confirma compras y consulta sus pedidos) y **Administrador** (gestiona
pedidos y realiza los ABM de productos, categorías y clientes). Los casos *Procesar pago* y
*Notificar cliente* se modelan con `«include»` porque son pasos obligatorios de los casos que
los incluyen, y es donde intervienen los patrones Simple Factory + Strategy y Observer.

---

## 1. Diagrama de Clases Principal

![Diagrama de clases](diagramas/diagrama_clases.png)

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -id: String
        -nombre: String
        -email: String
        -password: String
        +login(): boolean
        +logout(): void
    }

    class Cliente {
        -carrito: Carrito
        +realizarCompra(): void
        +verPedidos(): List
    }

    class Administrador {
        +actualizarEstadoPedido(pedido, estado): void
        +gestionarProductos(): void
    }

    class Carrito {
        -items: List~ItemCarrito~
        +agregarItem(producto, cantidad): void
        +eliminarItem(itemId): void
        +modificarCantidad(itemId, cantidad): void
        +calcularTotal(): double
        +vaciar(): void
    }

    class ItemCarrito {
        -cantidad: int
        -producto: Producto
        +subtotal(): double
    }

    class Pedido {
        <<context>>
        -id: String
        -fecha: Date
        -estado: EstadoPedido
        -items: List~ItemCarrito~
        -metodoPago: MetodoPago
        -observers: List~Observer~
        +avanzarEstado(): void
        +agregarObserver(o: Observer): void
        +notificar(): void
    }

    class Producto {
        -id: String
        -nombre: String
        -descripcion: String
        -precio: double
        -stock: int
        -activo: boolean
        -categoria: Categoria
        +verificarStock(cantidad): boolean
        +descontarStock(cantidad): void
    }

    class Catalogo {
        -categorias: List~Categoria~
        +buscarProducto(nombre): List
        +filtrarPorCategoria(cat): List
        +listarTodos(): List
    }

    class Categoria {
        <<composite>>
        -nombre: String
        -subcategorias: List~Categoria~
        -productos: List~Producto~
        +agregarSubcategoria(c: Categoria): void
        +agregarProducto(p: Producto): void
    }

    %% --- PATTERN: Simple Factory ---
    class MetodoPagoFactory {
        <<factory>>
        +crear(nombre: String)$ MetodoPago
    }

    %% --- PATTERN: Strategy ---
    class MetodoPago {
        <<interface>>
        +procesarPago(monto: double): boolean
        +getNombre(): String
    }

    class TarjetaCredito {
        -numeroTarjeta: String
        -cvv: String
        +procesarPago(monto: double): boolean
        +getNombre(): String
    }

    class PayPal {
        -emailCuenta: String
        +procesarPago(monto: double): boolean
        +getNombre(): String
    }

    class Transferencia {
        -cbu: String
        +procesarPago(monto: double): boolean
        +getNombre(): String
    }

    %% --- PATTERN: State ---
    class EstadoPedido {
        <<interface>>
        +avanzar(pedido: Pedido): void
        +getNombre(): String
    }

    class EstadoPendiente {
        +avanzar(pedido: Pedido): void
        +getNombre(): String
    }

    class EstadoPagado {
        +avanzar(pedido: Pedido): void
        +getNombre(): String
    }

    class EstadoEnviado {
        +avanzar(pedido: Pedido): void
        +getNombre(): String
    }

    class EstadoEntregado {
        +avanzar(pedido: Pedido): void
        +getNombre(): String
    }

    %% --- PATTERN: Observer ---
    class Observer {
        <<interface>>
        +actualizar(pedido: Pedido): void
    }

    class EmailNotificacion {
        -emailDestino: String
        +actualizar(pedido: Pedido): void
    }

    class SMSNotificacion {
        -telefono: String
        +actualizar(pedido: Pedido): void
    }

    class PushNotificacion {
        -deviceToken: String
        +actualizar(pedido: Pedido): void
    }

    %% --- RELACIONES ---
    Usuario <|-- Cliente
    Usuario <|-- Administrador

    Cliente "1" *-- "1" Carrito : tiene
    Carrito "1" *-- "1..*" ItemCarrito : contiene
    ItemCarrito "0..*" --> "1" Producto : referencia

    Cliente "1" --> "0..*" Pedido : realiza
    Pedido "1" *-- "1..*" ItemCarrito : incluye
    Pedido "1" --> "1" MetodoPago : usa
    Pedido "1" --> "1" EstadoPedido : estado actual
    Pedido "1" o-- "0..*" Observer : notifica

    Catalogo "1" o-- "1..*" Categoria : organiza
    Categoria "1" o-- "0..*" Categoria : subcategorias
    Categoria "1" o-- "0..*" Producto : tiene

    MetodoPagoFactory ..> MetodoPago : crea
    MetodoPagoFactory ..> TarjetaCredito : instancia
    MetodoPagoFactory ..> PayPal : instancia
    MetodoPagoFactory ..> Transferencia : instancia

    MetodoPago <|.. TarjetaCredito
    MetodoPago <|.. PayPal
    MetodoPago <|.. Transferencia

    EstadoPedido <|.. EstadoPendiente
    EstadoPedido <|.. EstadoPagado
    EstadoPedido <|.. EstadoEnviado
    EstadoPedido <|.. EstadoEntregado

    Observer <|.. EmailNotificacion
    Observer <|.. SMSNotificacion
    Observer <|.. PushNotificacion
```

---

## 2. Diagrama de Secuencia — CU04: Confirmar Compra

![Secuencia confirmar compra](diagramas/secuencia_confirmar_compra.png)

```mermaid
sequenceDiagram
    actor Cliente
    participant Sistema as PedidoService
    participant Carrito as CarritoService
    participant Factory as MetodoPagoFactory
    participant Pago as MetodoPago (Strategy)
    participant Pedido
    participant Obs as Observer

    Cliente->>Sistema: confirmarCompra(clienteId, metodoPago)
    Sistema->>Carrito: getItemsSnapshot(clienteId)
    Carrito-->>Sistema: items del carrito
    Sistema->>Sistema: calcular total

    Sistema->>Factory: crear(metodoPago)
    Note over Factory: PATRON SIMPLE FACTORY
    Factory-->>Sistema: estrategia concreta

    Sistema->>Pago: procesarPago(total)
    Note over Pago: PATRON STRATEGY

    alt Pago exitoso
        Pago-->>Sistema: true

        loop Por cada producto del carrito
            Sistema->>Sistema: descontarStock(producto, cantidad)
        end

        Sistema->>Pedido: crear Pedido(items, metodoPago)
        Note over Pedido: estado inicial = PENDIENTE (State)

        Sistema->>Pedido: agregarObserver(observers del cliente)
        Note over Pedido,Obs: PATRON OBSERVER

        Sistema->>Carrito: vaciar(clienteId)
        Sistema-->>Cliente: pedido creado OK (PENDIENTE)
    else Pago rechazado
        Pago-->>Sistema: false
        Sistema-->>Cliente: error: pago rechazado, no se crea pedido
    end
```

---

## 3. Diagrama de Secuencia — CU05: Cambiar Estado de Pedido

![Secuencia cambiar estado](diagramas/secuencia_cambiar_estado.png)

```mermaid
sequenceDiagram
    actor Administrador
    participant SistemaAdmin
    participant Pedido
    participant EstadoPedido
    participant Observer

    Administrador->>SistemaAdmin: listarPedidos()
    SistemaAdmin-->>Administrador: lista de pedidos

    Administrador->>SistemaAdmin: seleccionarPedido(idPedido)
    SistemaAdmin-->>Administrador: detalle del pedido

    Administrador->>SistemaAdmin: cambiarEstado(pedido, nuevoEstado)
    SistemaAdmin->>Pedido: avanzarEstado()

    Pedido->>EstadoPedido: avanzar(this)

    alt Transición válida
        EstadoPedido->>Pedido: cambiarEstado(nuevoEstado)
        Note over Pedido: ej: Pagado → Enviado → Entregado

        Pedido->>Observer: notificar(pedido)

        loop Por cada observer registrado
            Observer-->>Cliente: enviarNotificacion(mensaje, estadoNuevo)
        end

        Pedido-->>SistemaAdmin: estado actualizado OK
        SistemaAdmin-->>Administrador: confirmación de cambio
    else Transición inválida
        EstadoPedido-->>Pedido: lanzar IllegalStateException
        Pedido-->>SistemaAdmin: error: transición no permitida
        SistemaAdmin-->>Administrador: mostrar error
    end
```

---

## 4. ABM de Productos, Categorías y Clientes (panel admin)

Se incorporó la gestión completa (alta, baja y modificación) de las tres entidades desde el
rol **Administrador**, accesible en el frontend en `/admin/productos`, `/admin/categorias` y
`/admin/clientes`, y en el backend bajo `/api/admin/**` (`AdminController`).

### 4.1 Decisiones de diseño

**Baja lógica de productos.** `Producto` incorpora el atributo `activo: boolean`. Al eliminar
un producto no se borra la fila: se marca inactivo. Así los pedidos históricos que lo
referencian (`ItemCarrito → Producto`) conservan su integridad, mientras el catálogo del
cliente filtra solo activos (`findByActivoTrue`). El carrito también rechaza agregar productos
inactivos. El panel admin permite reactivarlos.

**Eliminación segura de categorías.** Por la jerarquía **Composite** de `Categoria`, solo se
permite eliminar categorías vacías (sin subcategorías ni productos). Al mover una categoría de
padre se valida que el nuevo padre no sea descendiente de ella (evita ciclos en el árbol).

**Eliminación segura de clientes.** No se permite borrar un cliente con pedidos registrados,
para preservar el historial comercial. La edición permite cambiar nombre, email (con control
de unicidad), contraseña (opcional: vacía = no se modifica) y los canales de notificación del
patrón **Observer** (EMAIL / SMS / PUSH).

**Validación de rol centralizada.** El componente `ValidadorRol` (GRASP Indirección / DRY)
verifica en la capa de servicio que el `adminId` recibido corresponda a un usuario con rol
`ADMINISTRADOR` antes de ejecutar cualquier operación de escritura. Un cliente que intente
invocar los endpoints admin recibe `400 — Operación no permitida`.

### 4.2 Patrón Simple Factory

Se agregó `MetodoPagoFactory` (paquete `patron/factory`), que centraliza la creación de las
estrategias de pago: `crear("TARJETA" | "PAYPAL" | "TRANSFERENCIA")` devuelve la implementación
concreta de `MetodoPago`. `PedidoService` ya no conoce las clases concretas (DIP): la factory
crea, la **Strategy** ejecuta. Para sumar un nuevo medio de pago solo se modifica la factory.

### 4.3 Patrones en el sistema (resumen)

| Patrón | Dónde | Rol |
|---|---|---|
| State | `EstadoPedido` + estados concretos | Ciclo de vida del pedido (Pendiente → Pagado → Enviado → Entregado) |
| Strategy | `MetodoPago` + implementaciones | Procesamiento de pago intercambiable |
| Simple Factory | `MetodoPagoFactory` | Creación centralizada de las estrategias de pago |
| Observer | `Observer` + Email/SMS/Push | Notificaciones al cliente ante cambios del pedido |
| Composite | `Categoria` (parent / subcategorías) | Jerarquía de categorías de profundidad arbitraria |
| Singleton | Beans de Spring (`@Service`, `@Component`, `@RestController`) | Una única instancia de cada service/controller en el contenedor |

