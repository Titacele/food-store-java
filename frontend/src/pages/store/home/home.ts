
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { logout, requireAuth } from "../../../utils/auth";
import { addToCart } from "../../../utils/cart";
import type { Categoria, Producto } from "../../../types/models";
requireAuth(["USUARIO","ADMIN"]);
(document.getElementById("logout") as HTMLAnchorElement).onclick=(e)=>{e.preventDefault();logout();location.href="/src/pages/auth/login/login.html";}
const grid=document.getElementById("grid")!, search=document.getElementById("search") as HTMLInputElement, category=document.getElementById("category") as HTMLSelectElement, sort=document.getElementById("sort") as HTMLSelectElement;
let productos:Producto[]=[]; let categorias:Categoria[]=[];
function render(){
 let list=productos.filter(p=>p.disponible && !p.eliminado);
 if(search.value) list=list.filter(p=>p.nombre.toLowerCase().includes(search.value.toLowerCase()));
 if(category.value) list=list.filter(p=>String(p.categoriaId)===category.value);
 if(sort.value==="name-asc") list.sort((a,b)=>a.nombre.localeCompare(b.nombre));
 if(sort.value==="name-desc") list.sort((a,b)=>b.nombre.localeCompare(a.nombre));
 if(sort.value==="price-asc") list.sort((a,b)=>a.precio-b.precio);
 if(sort.value==="price-desc") list.sort((a,b)=>b.precio-a.precio);
 grid.innerHTML=list.map(p=>`<div class="card"><img src="${p.imagen}"><h3>${p.nombre}</h3><p>${p.descripcion}</p><p>$${p.precio}</p><div class="actions"><a class="btn" href="/src/pages/store/productDetail/index.html?id=${p.id}">Ver detalle</a><button data-id="${p.id}">Agregar</button></div></div>`).join("");
 grid.querySelectorAll("button[data-id]").forEach(btn=>btn.addEventListener("click",()=>{ const p=productos.find(x=>x.id===Number((btn as HTMLElement).dataset.id))!; addToCart(p,1); alert("Agregado al carrito"); }));
}
(async()=>{[categorias,productos]=await Promise.all([fetchCategorias(),fetchProductos()]); category.innerHTML='<option value="">Todas las categorías</option>'+categorias.map(c=>`<option value="${c.id}">${c.nombre}</option>`).join(""); render();})();
[search,category,sort].forEach(el=>el.addEventListener("input",render));
