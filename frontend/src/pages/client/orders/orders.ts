
import { fetchPedidos, fetchProductos } from "../../../utils/api";
import { getSession, requireAuth } from "../../../utils/auth";
requireAuth(["USUARIO","ADMIN"]);
const ordersEl=document.getElementById("orders")!; const session=getSession()!;
(async()=>{
 const [pedidosBase, productos]=await Promise.all([fetchPedidos(), fetchProductos()]);
 const pedidos = JSON.parse(localStorage.getItem("foodstore_orders") || "null") || pedidosBase;
 const mine=pedidos.filter((p:any)=>p.idUsuario===session.id).sort((a:any,b:any)=>String(b.fecha).localeCompare(String(a.fecha)));
 ordersEl.innerHTML=mine.length?mine.map((p:any)=>`<div class="card"><h3>Pedido #${p.id}</h3><p>Fecha: ${p.fecha}</p><p><span class="badge ${p.estado}">${p.estado}</span></p><p>Total: $${p.total}</p><ul>${p.detalles.slice(0,3).map((d:any)=>{ const prod=productos.find(x=>x.id===d.idProducto); return `<li>${prod?.nombre} x${d.cantidad}</li>`}).join("")}</ul></div>`).join(""):"<div class='card'>No tenés pedidos todavía.</div>";
})();
