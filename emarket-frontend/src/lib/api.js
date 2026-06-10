const BASE = 'http://localhost:8080/api';

async function request(url, options = {}) {
  const res = await fetch(url, options);
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.error || `HTTP ${res.status}`);
  }
  return data;
}

export const auth = {
  login: (email, password) =>
    request(`${BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    }),

  registro: (datos) =>
    request(`${BASE}/auth/registro`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),
};

export const catalogo = {
  getProductos: (nombre = '') =>
    request(`${BASE}/catalogo/productos?nombre=${encodeURIComponent(nombre)}`),

  getCategorias: () =>
    request(`${BASE}/catalogo/categorias`),

  getProductosPorCategoria: (nombreCategoria) =>
    request(`${BASE}/catalogo/categorias/${encodeURIComponent(nombreCategoria)}/productos`),

  getProductosPorCategoriaId: (categoriaId) =>
    request(`${BASE}/catalogo/categorias/id/${encodeURIComponent(categoriaId)}/productos`),
};

export const carrito = {
  get: (clienteId) =>
    request(`${BASE}/carrito/${clienteId}`),

  agregar: (clienteId, productoId, cantidad) =>
    request(`${BASE}/carrito/${clienteId}/items`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ productoId, cantidad }),
    }),

  actualizar: (clienteId, productoId, cantidad) =>
    request(`${BASE}/carrito/${clienteId}/items/${productoId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ cantidad }),
    }),

  eliminar: (clienteId, productoId) =>
    request(`${BASE}/carrito/${clienteId}/items/${productoId}`, {
      method: 'DELETE',
    }),

  vaciar: (clienteId) =>
    request(`${BASE}/carrito/${clienteId}`, { method: 'DELETE' }),
};

export const pedidos = {
  confirmar: (clienteId, metodoPago) =>
    request(`${BASE}/pedidos/confirmar`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ clienteId, metodoPago }),
    }),

  getMisPedidos: (clienteId) =>
    request(`${BASE}/pedidos/cliente/${clienteId}`),

  getTodos: () =>
    request(`${BASE}/pedidos`),

  avanzarEstado: (pedidoId, adminId) =>
    request(`${BASE}/pedidos/${pedidoId}/estado`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ adminId }),
    }),
};

// ABM del panel de administracion (productos, categorias, clientes)
export const admin = {
  // --- Productos ---
  getProductos: () =>
    request(`${BASE}/admin/productos`),

  crearProducto: (datos) =>
    request(`${BASE}/admin/productos`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  editarProducto: (id, datos) =>
    request(`${BASE}/admin/productos/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  eliminarProducto: (id, adminId) =>
    request(`${BASE}/admin/productos/${id}?adminId=${encodeURIComponent(adminId)}`, {
      method: 'DELETE',
    }),

  reactivarProducto: (id, adminId) =>
    request(`${BASE}/admin/productos/${id}/reactivar?adminId=${encodeURIComponent(adminId)}`, {
      method: 'PATCH',
    }),

  // --- Categorias ---
  crearCategoria: (datos) =>
    request(`${BASE}/admin/categorias`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  editarCategoria: (id, datos) =>
    request(`${BASE}/admin/categorias/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  eliminarCategoria: (id, adminId) =>
    request(`${BASE}/admin/categorias/${id}?adminId=${encodeURIComponent(adminId)}`, {
      method: 'DELETE',
    }),

  // --- Clientes ---
  getClientes: () =>
    request(`${BASE}/admin/clientes`),

  crearCliente: (datos) =>
    request(`${BASE}/admin/clientes`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  editarCliente: (id, datos) =>
    request(`${BASE}/admin/clientes/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(datos),
    }),

  eliminarCliente: (id, adminId) =>
    request(`${BASE}/admin/clientes/${id}?adminId=${encodeURIComponent(adminId)}`, {
      method: 'DELETE',
    }),
};

// Helpers de sesion
export const session = {
  get: () => {
    try {
      const raw = localStorage.getItem('usuario');
      return raw ? JSON.parse(raw) : null;
    } catch { return null; }
  },
  set: (usuario) => localStorage.setItem('usuario', JSON.stringify(usuario)),
  clear: () => localStorage.removeItem('usuario'),
  requireAuth: (redirectTo = '/') => {
    const u = session.get();
    if (!u) { window.location.href = redirectTo; return null; }
    return u;
  },
  requireAdmin: () => {
    const u = session.requireAuth('/');
    if (u && u.rol !== 'ADMINISTRADOR') { window.location.href = '/catalogo'; return null; }
    return u;
  },
};

export function formatPrecio(n) {
  return new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS', maximumFractionDigits: 0 }).format(n);
}

export function formatFecha(iso) {
  return new Date(iso).toLocaleString('es-AR', {
    day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
}
