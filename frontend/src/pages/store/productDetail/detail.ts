
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { addToCart } from "../../../utils/cart";
import { requireAuth } from "../../../utils/auth";
requireAuth(["USUARIO","ADMIN"]);
const params=new URLSearchParams(location.search); const id=Number(params.get("id")); const detail=document.getElementById("detail")!;
(async()=>{
 const [productos,categorias]=await Promise.all([fetchProductos(),fetchCategorias()]);
 const p=productos.find(x=>x.id===id); if(!p){detail.textContent="Producto no encontrado"; return;}
 const cat=categorias.find(c=>c.id===p.categoriaId)?.nombre || "";
 detail.innerHTML=`<div class="card"><div class="row"><img src="${p.imagen}" style="max-width:420px;width:100%;border-radius:12px"><div><h1>${p.nombre}</h1><p>${p.descripcion}</p><p>Categoría: ${cat}</p><p>Precio: $${p.precio}</p><p>Stock: ${p.stock}</p><p>Estado: ${p.disponible?"Disponible":"No disponible"}</p><input id="qty" type="number" min="1" max="${p.stock}" value="1"><div class="actions"><button id="add">Agregar al carrito</button><a class="btn secondary" href="/src/pages/store/home/index.html">Volver</a></div></div></div></div>`;
 (document.getElementById("add") as HTMLButtonElement).onclick=()=>{ const qty=Math.min(Math.max(Number((document.getElementById("qty") as HTMLInputElement).value),1),p.stock); addToCart(p,qty); alert("Producto agregado"); };
})();
