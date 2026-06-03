## 1. Diagrama de Clases Principal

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

```mermaid
sequenceDiagram
    actor Cliente
    participant Carrito
    participant Pedido
    participant MetodoPago
    participant Observer

    Cliente->>Carrito: confirmarCompra()
    Carrito->>Carrito: calcularTotal()
    Carrito-->>Cliente: total calculado

    Cliente->>Pedido: elegirMetodoPago(metodo)
    Cliente->>MetodoPago: procesarPago(total)

    alt Pago exitoso
        MetodoPago-->>Cliente: true
        Cliente->>Carrito: verificarStock()
        Carrito-->>Cliente: stock OK

        Cliente->>Pedido: crearPedido(items, metodoPago)
        Note over Pedido: estado = EstadoPendiente

        loop Por cada producto
            Pedido->>Carrito: descontarStock(producto, cantidad)
        end

        Pedido->>Pedido: avanzarEstado()
        Note over Pedido: estado = EstadoPagado

        Pedido->>Observer: notificar(pedido)
        Observer-->>Cliente: notificación enviada (email/SMS/push)

        Pedido-->>Cliente: pedido creado OK
        Carrito->>Carrito: vaciar()
    else Pago rechazado
        MetodoPago-->>Cliente: false
        Cliente-->>Cliente: mostrar error, no se crea pedido
    end
```

---

## 3. Diagrama de Secuencia — CU05: Cambiar Estado de Pedido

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