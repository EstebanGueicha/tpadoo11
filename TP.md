TPO Proceso de Desarrollo de Software
Aplicación de E-Commerce
Objetivo
Diseñar y desarrollar una aplicación de comercio electrónico en Java, aplicando conceptos de
Análisis y Diseño Orientado a Objetos, diagramas UML y al menos tres patrones de diseño
vistos en clase. El trabajo se realizará en grupos de aproximadamente 6 alumnos.
Enunciado
La empresa E-Market desea lanzar una plataforma de e-commerce. La aplicación debe
permitir:
1. Registro y login de usuarios
o Cada usuario puede registrarse como Cliente o Administrador.
o El login debe validar credenciales y permitir acceso diferenciado según el rol.
2. Catálogo de productos
o Los alumnos decidirán qué tipo de productos se venden (ejemplo: libros, ropa,
tecnología, alimentos).
o Cada producto tiene atributos básicos (nombre, precio, stock, categoría).
o El catálogo debe poder organizarse jerárquicamente (categorías y
subcategorías).
3. Carrito de compras
o Los clientes pueden agregar productos al carrito, modificar cantidades y
eliminar ítems.
o El sistema debe calcular el total dinámicamente.
4. Métodos de pago
o Deben existir al menos tres formas de pago (ejemplo: tarjeta de crédito,
PayPal, transferencia).
o El sistema debe permitir elegir el método de pago en tiempo de ejecución
5. Gestión de pedidos
o Al confirmar la compra, se genera un pedido con estado inicial “Pendiente”.
o El pedido puede cambiar de estado (Pendiente → Pagado → Enviado →
Entregado).
o Los administradores pueden actualizar el estado de los pedidos.
6. Notificaciones
o Los clientes deben recibir notificaciones cuando su pedido cambie de estado.
o Las notificaciones pueden ser por email, SMS o push (simulado).
Requisitos de diseño
 Diagramas UML:
o Diagrama de clases principal.
o Diagrama de secuencia para al menos dos casos de uso (ejemplo: “Confirmar
compra”, “Cambiar estado de pedido”).
 Patrones de diseño (mínimo 3):
o Strategy: para implementar los distintos métodos de pago.
o Observer: para las notificaciones de cambios de estado en los pedidos.
o State: para manejar los estados de un pedido.
o (Opcional: Composite para categorías de productos, Singleton para la clase de
configuración, Facade para simplificar acceso a subsistemas).
 Implementación en Java:
o Código orientado a objetos, con encapsulamiento, herencia y polimorfismo.
o Aplicación de los patrones seleccionados.
o Validaciones básicas (ejemplo: stock suficiente, credenciales correctas).
Entregables
1. Informe con análisis funcional, casos de uso, .
2. Diagramas UML completos y diseño detallado de patrones aplicados.
3. Código Java funcionando, con comentarios para fácil comprensión
Evaluación
 Documentación y presentación (20%): claridad del informe, explicación de
decisiones de diseño.
 Diseño UML (30%): claridad, corrección y aplicación de patrones.
 Implementación en Java (50%): calidad del código, uso de principios GRASP,
SOLID, evitar “Bad Smells”, aplicación de POO y patrones.
 Para aprobar, cada uno de los entregables debe estar aprobado, es decir, no es
posible aprobar entregando sólo el código y la documentación sin entregar los
diagramas UML.
 Fecha de entrega: 16/06/26.
 El detalle de la defensa se explicará en clase.