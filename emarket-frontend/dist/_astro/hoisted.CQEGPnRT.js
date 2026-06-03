import{s as l,b as s,a as i,p}from"./api.C9bjojF5.js";const o=l.requireAuth("/");if(!o)throw new Error("Sin sesion");const c=document.getElementById("alert-box");document.getElementById("nav-placeholder").innerHTML=`
      <div class="navbar-brand"><a href="/catalogo" style="font-size:1.1rem;font-weight:700;color:var(--color-primary);text-decoration:none;">E-Market</a></div>
      <div style="display:flex;gap:1rem;">
        <a href="/catalogo" style="font-size:.9rem;">Catalogo</a>
        <a href="/carrito" style="font-size:.9rem;font-weight:700;color:var(--color-primary);">Carrito</a>
        <a href="/pedidos" style="font-size:.9rem;">Mis pedidos</a>
      </div>
      <div style="display:flex;align-items:center;gap:.75rem;">
        <span style="font-size:.85rem;color:var(--color-text-muted);">${o.nombre}</span>
        <button class="btn btn-outline btn-sm" id="btn-logout">Salir</button>
      </div>
    `;document.getElementById("btn-logout")?.addEventListener("click",()=>{l.clear(),window.location.href="/"});async function u(){const e=await s.get(o.id);d(e)}function d(e){const r=document.getElementById("carrito-content");if(!e.items||e.items.length===0){r.innerHTML=`
          <div class="empty-state">
            Tu carrito esta vacio.<br/>
            <a href="/catalogo" class="btn btn-primary" style="margin-top:1rem;display:inline-flex;">Ver catalogo</a>
          </div>`;return}const m=e.items.map(t=>`
        <div class="item-row" data-producto-id="${t.productoId}">
          <div>
            <div class="item-nombre">${t.nombreProducto}</div>
            <div class="item-precio">${i(t.precioUnitario)} x ${t.cantidad}</div>
          </div>
          <div style="display:flex;align-items:center;gap:.75rem;">
            <span class="item-subtotal">${i(t.subtotal)}</span>
            <button class="btn btn-danger btn-sm btn-eliminar" data-id="${t.productoId}">&#10005;</button>
          </div>
        </div>
      `).join("");r.innerHTML=`
        <div id="items-list">${m}</div>
        <div class="carrito-footer">
          <div class="total-label">Total: ${i(e.total)}</div>
          <button class="btn btn-outline btn-sm" id="btn-vaciar">Vaciar carrito</button>
        </div>
        <div class="compra-box">
          <div class="compra-title">Confirmar compra</div>
          <div class="pago-row">
            <select id="metodo-pago">
              <option value="TARJETA">Tarjeta de Credito</option>
              <option value="PAYPAL">PayPal</option>
              <option value="TRANSFERENCIA">Transferencia Bancaria</option>
            </select>
            <button class="btn btn-success" id="btn-confirmar">Confirmar compra</button>
          </div>
        </div>
      `,r.querySelectorAll(".btn-eliminar").forEach(t=>{t.addEventListener("click",async()=>{t.disabled=!0;try{const a=await s.eliminar(o.id,t.dataset.id);d(a)}catch(a){n(a.message,"error"),t.disabled=!1}})}),document.getElementById("btn-vaciar")?.addEventListener("click",async()=>{const t=await s.vaciar(o.id);d(t)}),document.getElementById("btn-confirmar")?.addEventListener("click",async()=>{const t=document.getElementById("metodo-pago").value,a=document.getElementById("btn-confirmar");a.disabled=!0,a.innerHTML='<span class="spinner"></span>',c.innerHTML="";try{await p.confirmar(o.id,t),n("Compra confirmada exitosamente! Redirigiendo a tus pedidos...","success"),setTimeout(()=>{window.location.href="/pedidos"},1800)}catch(v){n(v.message,"error"),a.disabled=!1,a.textContent="Confirmar compra"}})}function n(e,r){c.innerHTML=`<div class="alert alert-${r}">${e}</div>`,c.scrollIntoView({behavior:"smooth",block:"nearest"})}u().catch(e=>{document.getElementById("carrito-content").innerHTML=`<div class="alert alert-error">Error al cargar el carrito: ${e.message}</div>`});
