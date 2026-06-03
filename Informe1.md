# Entregable 1 — E-Market: Análisis Funcional y Casos de Uso

## 1. Descripción del Sistema

**E-Market** es una plataforma de comercio electrónico que permite a los clientes navegar un catálogo de productos tecnológicos, gestionar un carrito de compras, realizar pagos y hacer seguimiento de sus pedidos. Los administradores tienen acceso a funciones de gestión de pedidos y usuarios.

> Para este trabajo elegimos **tecnología** como rubro (laptops, celulares, periféricos, accesorios).

---

## 2. Actores del Sistema

| Actor | Descripción |
|---|---|
| **Cliente** | Usuario registrado que puede comprar productos |
| **Administrador** | Usuario con privilegios para gestionar pedidos y productos |
| **Sistema de Pago** | Actor externo que procesa los pagos |
| **Sistema de Notificaciones** | Actor externo que envía emails/SMS/push |

---

## 3. Análisis Funcional — Funcionalidades del Sistema

### RF01 — Registro y Login de Usuarios
- Un usuario puede registrarse ingresando nombre, email y contraseña, eligiendo rol (Cliente o Administrador).
- El login valida credenciales y redirige según el rol.
- Validaciones: email no duplicado, contraseña mínima de 6 caracteres.

### RF02 — Catálogo de Productos
- Los productos son artículos tecnológicos con atributos: nombre, descripción, precio, stock y categoría.
- Las categorías se organizan jerárquicamente: `Tecnología > Computadoras > Laptops`.
- El catálogo puede filtrarse por categoría o nombre.

### RF03 — Carrito de Compras
- El cliente puede agregar productos, modificar cantidades o eliminarlos.
- El sistema calcula el total dinámicamente en cada modificación.
- No se puede agregar un producto con stock 0.

### RF04 — Métodos de Pago
- Al confirmar la compra, el cliente elige entre: **Tarjeta de Crédito**, **PayPal** o **Transferencia Bancaria**.
- Cada método tiene su propia lógica de procesamiento (patrón Strategy).

### RF05 — Gestión de Pedidos
- Al confirmar la compra se genera un `Pedido` con estado inicial **Pendiente**.
- Los estados posibles son: `Pendiente → Pagado → Enviado → Entregado`.
- Solo los administradores pueden avanzar el estado de un pedido.

### RF06 — Notificaciones
- Cuando el estado de un pedido cambia, el cliente recibe una notificación.
- Tipos disponibles: Email, SMS, Push (todos simulados).
- El cliente puede tener uno o más canales de notificación activos (patrón Observer).

---

## 4. Casos de Uso

### CU01 — Registrarse
**Actor:** Usuario no registrado
**Precondición:** El usuario no tiene cuenta.
**Flujo principal:**
1. El usuario ingresa nombre, email, contraseña y rol.
2. El sistema valida que el email no esté en uso.
3. El sistema crea la cuenta y redirige al login.

**Flujo alternativo:** Si el email ya existe → el sistema muestra error.

---

### CU02 — Iniciar Sesión
**Actor:** Cliente / Administrador
**Precondición:** El usuario tiene cuenta registrada.
**Flujo principal:**
1. El usuario ingresa email y contraseña.
2. El sistema valida las credenciales.
3. El sistema redirige según el rol (vista Cliente o vista Admin).

**Flujo alternativo:** Credenciales incorrectas → mensaje de error.

---

### CU03 — Agregar Producto al Carrito
**Actor:** Cliente
**Precondición:** El cliente está logueado. El producto tiene stock disponible.
**Flujo principal:**
1. El cliente navega el catálogo y selecciona un producto.
2. El cliente elige cantidad y presiona "Agregar al carrito".
3. El sistema verifica stock suficiente.
4. El sistema actualiza el carrito y recalcula el total.

**Flujo alternativo:** Stock insuficiente → el sistema muestra error.

---

### CU04 — Confirmar Compra ⭐ *(caso de uso para diagrama de secuencia)*
**Actor:** Cliente
**Precondición:** El carrito tiene al menos un producto.
**Flujo principal:**
1. El cliente revisa el carrito y presiona "Confirmar compra".
2. El sistema muestra los métodos de pago disponibles.
3. El cliente selecciona un método de pago.
4. El sistema procesa el pago a través del método elegido.
5. Si el pago es exitoso, el sistema descuenta el stock de cada producto.
6. El sistema genera un `Pedido` con estado **Pendiente**.
7. El sistema notifica al cliente por el canal configurado.

**Flujo alternativo:** Pago rechazado → el pedido no se crea, se informa al cliente.

---

### CU05 — Cambiar Estado de Pedido ⭐ *(caso de uso para diagrama de secuencia)*
**Actor:** Administrador
**Precondición:** Existe un pedido en un estado no final.
**Flujo principal:**
1. El administrador accede a la lista de pedidos.
2. El administrador selecciona un pedido y elige el nuevo estado.
3. El sistema valida que la transición de estado sea válida.
4. El sistema actualiza el estado del pedido.
5. El sistema notifica al cliente dueño del pedido.

**Flujo alternativo:** Transición inválida (ej: de Entregado a Pendiente) → el sistema rechaza la operación.

---

### CU06 — Gestionar Catálogo
**Actor:** Administrador
**Flujo principal:** El admin puede agregar, editar o eliminar productos y categorías.

---

## 5. Relaciones entre Casos de Uso

```
Registrarse         ──────────────────────────────► Sistema
Iniciar Sesión      ──────────────────────────────► Sistema
Agregar al Carrito  ──── «include» ──────────────► Verificar Stock
Confirmar Compra    ──── «include» ──────────────► Procesar Pago
                    ──── «include» ──────────────► Generar Pedido
                    ──── «include» ──────────────► Enviar Notificación
Cambiar Estado      ──── «include» ──────────────► Enviar Notificación
```

---

## 6. Decisiones de Diseño (justificación)

**¿Por qué tecnología como rubro?** Permite modelar categorías jerárquicas naturales (Electrónica > Computadoras > Laptops) y productos con atributos variados, lo que justifica bien el uso del patrón Composite para categorías.

**Patrones seleccionados y justificación:**
- **Strategy** para pagos: existen múltiples algoritmos de cobro intercambiables en tiempo de ejecución. Cada método de pago encapsula su propia lógica sin modificar el contexto.
- **Observer** para notificaciones: el Pedido actúa como sujeto observado; cada canal de notificación (Email, SMS, Push) es un observer. Cuando el estado cambia, todos los observers registrados son notificados automáticamente.
- **State** para estados del pedido: cada estado (Pendiente, Pagado, Enviado, Entregado) es una clase que encapsula las transiciones válidas desde ese estado, evitando condicionales `if/switch` dispersos.
- **Composite** *(opcional)* para categorías: permite tratar categorías y subcategorías de forma uniforme.
- **Singleton** *(opcional)* para configuración global de la app.
