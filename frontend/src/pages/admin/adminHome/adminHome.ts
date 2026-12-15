
import { fetchCategorias, fetchPedidos, fetchProductos } from "../../../utils/api";
import { requireAuth } from "../../../utils/auth";
requireAuth(["ADMIN"]);
(async()=>{
 const [c,p,o]=await Promise.all([fetchCategorias(),fetchProductos(),fetchPedidos()]);
 const stats=document.getElementById("stats")!;
 stats.innerHTML=`<div class="card"><h3>Categorías</h3><p>${c.length}</p></div><div class="card"><h3>Productos</h3><p>${p.length}</p></div><div class="card"><h3>Pedidos</h3><p>${o.length}</p></div><div class="card"><h3>Disponibles</h3><p>${p.filter(x=>x.disponible).length}</p></div>`;
})();
