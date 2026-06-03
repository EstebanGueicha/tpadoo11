import{s as p,c as n,a as y,b}from"./api.C9bjojF5.js";const i=p.requireAuth("/");if(!i)throw new Error("Sin sesion");document.getElementById("nav-placeholder").innerHTML=`
      <div class="navbar-brand"><a href="/catalogo" style="font-size:1.1rem;font-weight:700;color:var(--color-primary);text-decoration:none;">E-Market</a></div>
      <div style="display:flex;gap:1rem;align-items:center;">
        <a href="/catalogo" style="font-size:.9rem;">Catalogo</a>
        <a href="/carrito" style="font-size:.9rem;">Carrito</a>
        <a href="/pedidos" style="font-size:.9rem;">Mis pedidos</a>
        ${i.rol==="ADMINISTRADOR"?'<a href="/admin/pedidos" style="font-size:.9rem;">Admin</a>':""}
      </div>
      <div style="display:flex;align-items:center;gap:.75rem;">
        <span style="font-size:.85rem;color:var(--color-text-muted);">${i.nombre}</span>
        <button class="btn btn-outline btn-sm" id="btn-logout">Salir</button>
      </div>
    `;document.getElementById("btn-logout")?.addEventListener("click",()=>{p.clear(),window.location.href="/"});let v=[],m="__all__",u;async function h(){const[a,t]=await Promise.all([n.getProductos(),n.getCategorias()]);v=a,E(t),d(a)}function E(a){const t=document.getElementById("cat-tree");t.innerHTML='<div class="categoria-item active" data-nombre="__all__">Todas</div>';function e(o,r,s){const c=document.createElement("div");if(c.className="categoria-item",c.dataset.nombre=o.nombre,c.textContent=o.nombre,r.appendChild(c),o.subcategorias?.length>0){const l=document.createElement("div");l.className="categoria-children",o.subcategorias.forEach(f=>e(f,l)),r.appendChild(l)}}a.forEach(o=>e(o,t)),t.addEventListener("click",async o=>{const r=o.target.closest(".categoria-item");if(r)if(t.querySelectorAll(".categoria-item").forEach(s=>s.classList.remove("active")),r.classList.add("active"),m=r.dataset.nombre,m==="__all__")d(v);else{const s=await n.getProductosPorCategoria(m);d(s)}})}function d(a){const t=document.getElementById("productos-grid");if(!a.length){t.innerHTML='<div class="empty-state">No hay productos en esta categoria.</div>';return}t.innerHTML=a.map(e=>`
        <div class="producto-card">
          <div class="producto-header">
            <span class="producto-nombre">${e.nombre}</span>
            ${e.stock===0?'<span class="badge badge-pendiente">Sin stock</span>':`<span style="font-size:.75rem;color:var(--color-text-muted);">Stock: ${e.stock}</span>`}
          </div>
          <span class="producto-cat">${e.categoriaNombre||""}</span>
          <p class="producto-desc">${e.descripcion}</p>
          <div class="producto-footer">
            <span class="producto-precio">${y(e.precio)}</span>
            <div class="accion">
              <input type="number" class="input-qty" min="1" max="${e.stock}" value="1" ${e.stock===0?"disabled":""} />
              <button class="btn btn-primary btn-sm btn-agregar" data-id="${e.id}" data-nombre="${e.nombre}" ${e.stock===0?"disabled":""}>
                Agregar
              </button>
            </div>
          </div>
        </div>
      `).join(""),t.querySelectorAll(".btn-agregar").forEach(e=>{e.addEventListener("click",async()=>{const o=e.closest(".producto-card"),r=parseInt(o.querySelector(".input-qty").value)||1,s=e.dataset.id;e.disabled=!0;try{await b.agregar(i.id,s,r),g(`"${e.dataset.nombre}" agregado al carrito`)}catch(c){g(c.message,!0)}finally{e.disabled=!1}})})}document.getElementById("search").addEventListener("input",a=>{clearTimeout(u),u=setTimeout(async()=>{const t=a.target.value.trim();try{const e=await n.getProductos(t);d(e)}catch{}},300)});function g(a,t=!1){const e=document.getElementById("toast");e.textContent=a,e.style.background=t?"var(--color-danger)":"var(--color-success)",e.classList.add("show"),setTimeout(()=>e.classList.remove("show"),2500)}h().catch(a=>{document.getElementById("productos-grid").innerHTML=`<div class="alert alert-error">Error al cargar productos: ${a.message}</div>`});
