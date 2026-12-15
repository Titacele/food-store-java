
import { fetchPedidos, fetchProductos } from "../../../utils/api";
import { getSession, requireAuth } from "../../../utils/auth";
import { clearCart, getCart, removeItem, updateQty } from "../../../utils/cart";
requireAuth(["USUARIO","ADMIN"]);
const itemsEl=document.getElementById("items")!, totalEl=document.getElementById("total")!, form=document.getElementById("checkout") as HTMLFormElement;
let productos:any[]=[]; const cart=()=>getCart();
function render(){
 const c=cart(); let total=0;
 itemsEl.innerHTML=c.length?c.map(i=>{ const p=productos.find(x=>x.id===i.idProducto); const subtotal=(p?.precio||0)*i.cantidad; total+=subtotal; return `<div class="card"><div class="row"><div><strong>${p?.nombre}</strong><p>$${p?.precio} x ${i.cantidad}</p></div><div class="actions"><button data-act="minus" data-id="${i.idProducto}">-</button><button data-act="plus" data-id="${i.idProducto}">+</button><button data-act="del" data-id="${i.idProducto}" class="secondary">Eliminar</button></div><div>$${subtotal}</div></div></div>`}).join(""):"<div class='card'>El carrito está vacío.</div>";
 totalEl.textContent=`Total: $${total}`;
 itemsEl.querySelectorAll("button[data-id]").forEach(btn=>btn.addEventListener("click",()=>{ const id=Number((btn as HTMLElement).dataset.id), act=(btn as HTMLElement).dataset.act; const item=c.find(x=>x.idProducto===id); if(!item) return; if(act==="minus") updateQty(id,item.cantidad-1); if(act==="plus") updateQty(id,item.cantidad+1); if(act==="del") removeItem(id); render(); }));
}
(async()=>{ productos=await fetchProductos(); render(); })();
(document.getElementById("clear") as HTMLButtonElement).onclick=()=>{ clearCart(); render(); };
form.addEventListener("submit", async(e)=>{
 e.preventDefault(); const session=getSession(); if(!session) return;
 const pedidos=await fetchPedidos(); const c=cart(); if(!c.length){ alert("Carrito vacío"); return; }
 let total=0; const detalles=c.map(i=>{ const p=productos.find(x=>x.id===i.idProducto); const subtotal=p.precio*i.cantidad; total+=subtotal; return {idProducto:i.idProducto,cantidad:i.cantidad,subtotal}; });
 const fd=new FormData(form);
 const nuevos=[...pedidos,{id:Date.now(),fecha:new Date().toISOString().slice(0,10),estado:"PENDIENTE",total,formaPago:fd.get("formaPago"),idUsuario:session.id,detalles,direccion:fd.get("direccion"),telefono:fd.get("telefono"),notas:fd.get("notas")}];
 localStorage.setItem("foodstore_orders", JSON.stringify(nuevos));
 clearCart(); alert("Pedido confirmado"); location.href="/src/pages/client/orders/index.html";
});
