import{s as i,p as r,f as n,a as d}from"./api.C9bjojF5.js";const t=i.requireAuth("/");if(!t)throw new Error("Sin sesion");document.getElementById("nav-placeholder").innerHTML=`
      <div class="navbar-brand"><a href="/catalogo" style="font-size:1.1rem;font-weight:700;color:var(--color-primary);text-decoration:none;">E-Market</a></div>
      <div style="display:flex;gap:1rem;">
        <a href="/catalogo" style="font-size:.9rem;">Catalogo</a>
        <a href="/carrito" style="font-size:.9rem;">Carrito</a>
        <a href="/pedidos" style="font-size:.9rem;font-weight:700;color:var(--color-primary);">Mis pedidos</a>
      </div>
      <div style="display:flex;align-items:center;gap:.75rem;">
        <span style="font-size:.85rem;color:var(--color-text-muted);">${t.nombre}</span>
        <button class="btn btn-outline btn-sm" id="btn-logout">Salir</button>
      </div>
    `;document.getElementById("btn-logout")?.addEventListener("click",()=>{i.clear(),window.location.href="/"});const l={PENDIENTE:"badge-pendiente",PAGADO:"badge-pagado",ENVIADO:"badge-enviado",ENTREGADO:"badge-entregado"},c={TARJETA:"Tarjeta de Credito",PAYPAL:"PayPal",TRANSFERENCIA:"Transferencia Bancaria"};async function m(){const a=await r.getMisPedidos(t.id),s=document.getElementById("pedidos-list");if(!a.length){s.innerHTML=`
          <div class="empty-state">
            No tenes pedidos realizados aun.<br/>
            <a href="/catalogo" class="btn btn-primary" style="margin-top:1rem;display:inline-flex;">Ir al catalogo</a>
          </div>`;return}s.innerHTML=a.map(e=>`
        <div class="pedido-card">
          <div class="pedido-header">
            <span class="pedido-id">Pedido #${e.id.substring(0,8).toUpperCase()}</span>
            <span class="badge ${l[e.estadoNombre]||""}">${e.estadoNombre}</span>
          </div>
          <div class="pedido-meta">
            ${n(e.fecha)} &nbsp;|&nbsp;
            Pago: ${c[e.metodoPagoUsado]||e.metodoPagoUsado}
          </div>
          <div class="pedido-items">
            ${e.items.map(o=>`
              <div class="pedido-item-row">
                <span>${o.nombreProducto} x${o.cantidad}</span>
                <span>${d(o.subtotal)}</span>
              </div>
            `).join("")}
          </div>
          <div class="pedido-total">Total: ${d(e.total)}</div>
        </div>
      `).join("")}m().catch(a=>{document.getElementById("pedidos-list").innerHTML=`<div class="alert alert-error">Error al cargar pedidos: ${a.message}</div>`});
