
import { fetchCategorias } from "../../../utils/api";
import { requireAuth } from "../../../utils/auth";
requireAuth(["ADMIN"]);
const KEY="foodstore_categories"; const rows=document.getElementById("rows")!, form=document.getElementById("form") as HTMLFormElement;
let categorias:any[]=[];
function save(){ localStorage.setItem(KEY, JSON.stringify(categorias)); }
function render(){ rows.innerHTML=categorias.filter(c=>!c.eliminado).map(c=>`<tr><td>${c.id}</td><td>${c.nombre}</td><td>${c.descripcion}</td><td><button data-edit="${c.id}">Editar</button> <button data-del="${c.id}" class="secondary">Eliminar</button></td></tr>`).join("");
 rows.querySelectorAll("button[data-del]").forEach(b=>b.addEventListener("click",()=>{const id=Number((b as HTMLElement).dataset.del); categorias=categorias.map(c=>c.id===id?{...c,eliminado:true}:c); save(); render();}));
 rows.querySelectorAll("button[data-edit]").forEach(b=>b.addEventListener("click",()=>{const id=Number((b as HTMLElement).dataset.edit); const c=categorias.find(x=>x.id===id); if(!c) return; (form.nombre as any).value=c.nombre; (form.descripcion as any).value=c.descripcion; (form.imagen as any).value=c.imagen||""; form.dataset.edit=String(id);}));}
(async()=>{categorias=JSON.parse(localStorage.getItem(KEY) || "null") || await fetchCategorias(); render();})();
form.addEventListener("submit",(e)=>{e.preventDefault(); const fd=new FormData(form); const edit=form.dataset.edit; if(edit){ categorias=categorias.map(c=>c.id===Number(edit)?{...c,nombre:fd.get("nombre"),descripcion:fd.get("descripcion"),imagen:fd.get("imagen")}:c); delete form.dataset.edit; } else categorias.push({id:Date.now(),nombre:fd.get("nombre"),descripcion:fd.get("descripcion"),imagen:fd.get("imagen"),eliminado:false}); save(); form.reset(); render();});
