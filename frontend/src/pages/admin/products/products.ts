
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { requireAuth } from "../../../utils/auth";
requireAuth(["ADMIN"]);
const KPROD="foodstore_products", KCAT="foodstore_categories";
const rows=document.getElementById("rows")!, form=document.getElementById("form") as HTMLFormElement, catSelect=document.getElementById("categoriaId") as HTMLSelectElement;
let productos:any[]=[]; let categorias:any[]=[];
function save(){ localStorage.setItem(KPROD, JSON.stringify(productos)); }
function render(){ rows.innerHTML=productos.filter(p=>!p.eliminado).map(p=>`<tr><td>${p.id}</td><td>${p.nombre}</td><td>$${p.precio}</td><td>${p.stock}</td><td>${categorias.find(c=>c.id===p.categoriaId)?.nombre||"-"}</td><td><button data-edit="${p.id}">Editar</button> <button data-del="${p.id}" class="secondary">Eliminar</button></td></tr>`).join("");
 rows.querySelectorAll("button[data-del]").forEach(b=>b.addEventListener("click",()=>{const id=Number((b as HTMLElement).dataset.del); productos=productos.map(p=>p.id===id?{...p,eliminado:true}:p); save(); render();}));
 rows.querySelectorAll("button[data-edit]").forEach(b=>b.addEventListener("click",()=>{const id=Number((b as HTMLElement).dataset.edit); const p=productos.find(x=>x.id===id); if(!p) return; for(const k of ["nombre","precio","stock","descripcion","imagen","disponible"]) (form as any)[k].value=p[k]; catSelect.value=String(p.categoriaId); form.dataset.edit=String(id);}));}
(async()=>{categorias=JSON.parse(localStorage.getItem(KCAT) || "null") || await fetchCategorias(); productos=JSON.parse(localStorage.getItem(KPROD) || "null") || await fetchProductos(); catSelect.innerHTML=categorias.filter((c:any)=>!c.eliminado).map((c:any)=>`<option value="${c.id}">${c.nombre}</option>`).join(""); render();})();
form.addEventListener("submit",(e)=>{e.preventDefault(); const fd=new FormData(form); const obj={nombre:fd.get("nombre"),precio:Number(fd.get("precio")),stock:Number(fd.get("stock")),descripcion:fd.get("descripcion"),imagen:fd.get("imagen"),disponible:fd.get("disponible")==="true",categoriaId:Number(fd.get("categoriaId")),eliminado:false}; if(obj.precio<=0||obj.stock<0){alert("Precio/stock inválidos");return;} const edit=form.dataset.edit; if(edit){ productos=productos.map(p=>p.id===Number(edit)?{...p,...obj}:p); delete form.dataset.edit;} else productos.push({id:Date.now(),...obj}); save(); form.reset(); render();});
