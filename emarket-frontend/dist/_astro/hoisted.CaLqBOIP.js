import{s as i,p as l,f as m,a as b}from"./api.C9bjojF5.js";const r=i.requireAdmin();if(!r)throw new Error("Sin permisos");document.getElementById("nav-placeholder").innerHTML=`
      <div class="navbar-brand"><a href="/catalogo" style="font-size:1.1rem;font-weight:700;color:var(--color-primary);text-decoration:none;">E-Market</a></div>
      <div style="display:flex;gap:1rem;">
        <a href="/catalogo" style="font-size:.9rem;">Catalogo</a>
        <a href="/admin/pedidos" style="font-size:.9rem;font-weight:700;color:var(--color-primary);">Admin Pedidos</a>
      </div>
      <div style="display:flex;align-items:center;gap:.75rem;">
        <span style="font-size:.85rem;color:var(--color-text-muted);">${r.nombre} (ADMIN)</span>
        <button class="btn btn-outline btn-sm" id="btn-logout">Salir</button>
      </div>
    `;document.getElementById("btn-logout")?.addEventListener("click",()=>{i.clear(),window.location.href="/"});const n={PENDIENTE:"badge-pendiente",PAGADO:"badge-pagado",ENVIADO:"badge-enviado",ENTREGADO:"badge-entregado"};async function c(){const a=await l.getTodos();g(a)}function g(a){const o=document.getElementById("tabla-pedidos");if(!a.length){o.innerHTML='<div class="empty-state">No hay pedidos registrados.</div>';return}o.innerHTML=`
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Cliente</th>
                <th>Fecha</th>
                <th>Estado</th>
                <th>Total</th>
                <th>Accion</th>
              </tr>
            </thead>
            <tbody>
              ${a.map(e=>`
                <tr data-pedido-id="${e.id}">
                  <td style="font-family:monospace;font-size:.82rem;">${e.id.substring(0,8).toUpperCase()}</td>
                  <td>
                    <div style="font-weight:500;font-size:.9rem;">${e.clienteNombre||"—"}</div>
                    <div style="font-size:.78rem;color:var(--color-text-muted);">${e.clienteEmail||""}</div>
                  </td>
                  <td style="font-size:.85rem;">${m(e.fecha)}</td>
                  <td><span class="badge ${n[e.estadoNombre]||""}">${e.estadoNombre}</span></td>
                  <td style="font-weight:600;">${b(e.total)}</td>
                  <td>
                    <button
                      class="btn btn-primary btn-sm btn-avanzar"
                      data-id="${e.id}"
                      ${e.estadoNombre==="ENTREGADO"?"disabled":""}>
                      Avanzar estado
                    </button>
                  </td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      `,o.querySelectorAll(".btn-avanzar").forEach(e=>{e.addEventListener("click",async()=>{const d=document.getElementById("alert-box");d.innerHTML="",e.disabled=!0,e.innerHTML='<span class="spinner"></span>';try{const t=await l.avanzarEstado(e.dataset.id,r.id),s=e.closest("tr");s.querySelector(".badge").className=`badge ${n[t.estadoNombre]||""}`,s.querySelector(".badge").textContent=t.estadoNombre,e.textContent="Avanzar estado",t.estadoNombre==="ENTREGADO"?e.disabled=!0:e.disabled=!1,d.innerHTML=`<div class="alert alert-success">Pedido #${t.id.substring(0,8).toUpperCase()} avanzado a ${t.estadoNombre}.</div>`}catch(t){d.innerHTML=`<div class="alert alert-error">${t.message}</div>`,e.disabled=!1,e.textContent="Avanzar estado"}})})}document.getElementById("btn-refresh")?.addEventListener("click",c);c().catch(a=>{document.getElementById("tabla-pedidos").innerHTML=`<div class="alert alert-error">Error al cargar pedidos: ${a.message}</div>`});
