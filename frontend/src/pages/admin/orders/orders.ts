
import { fetchPedidos, fetchProductos, fetchUsuarios } from "../../../utils/api";
import { requireAuth } from "../../../utils/auth";
requireAuth(["ADMIN"]);
const ordersEl=document.getElementById("orders")!, estado=document.getElementById("estado") as HTMLSelectElement;
let pedidos:any[]=[]; let usuarios:any[]=[]; let productos:any[]=[]; const KEY="foodstore_orders";
function render(){
 let list=[...pedidos].sort((a,b)=>String(b.fecha).localeCompare(String(a.fecha))); if(estado.value) list=list.filter(p=>p.estado===estado.value);
 ordersEl.innerHTML=list.map(p=>{ const u=usuarios.find(x=>x.id===p.idUsuario); return `<div class="card"><h3>Pedido #${p.id}</h3><p>${u?.nombre||""} ${u?.apellido||""}</p><p>${p.fecha}</p><p><span class="badge ${p.estado}">${p.estado}</span></p><p>Total: $${p.total}</p><ul>${p.detalles.map((d:any)=>{const prod=productos.find(x=>x.id===d.idProducto); return `<li>${prod?.nombre} x${d.cantidad}</li>`}).join("")}</ul><select data-id="${p.id}"><option ${p.estado==="PENDIENTE"?"selected":""}>PENDIENTE</option><option ${p.estado==="CONFIRMADO"?"selected":""}>CONFIRMADO</option><option ${p.estado==="TERMINADO"?"selected":""}>TERMINADO</option><option ${p.estado==="CANCELADO"?"selected":""}>CANCELADO</option></select></div>`}).join("");
 ordersEl.querySelectorAll("select[data-id]").forEach(sel=>sel.addEventListener("change",()=>{const id=Number((sel as HTMLElement).dataset.id); pedidos=pedidos.map(p=>p.id===id?{...p,estado:(sel as HTMLSelectElement).value}:p); localStorage.setItem(KEY, JSON.stringify(pedidos)); render();}));
}
(async()=>{ [usuarios,productos]=await Promise.all([fetchUsuarios(),fetchProductos()]); pedidos=JSON.parse(localStorage.getItem(KEY) || "null") || await fetchPedidos(); render(); })();
estado.addEventListener("change",render);
