
import type { CartItem, Producto } from "../types/models";
const KEY="foodstore_cart";
export const getCart=():CartItem[]=>JSON.parse(localStorage.getItem(KEY) || "[]");
export const saveCart=(items:CartItem[])=>localStorage.setItem(KEY, JSON.stringify(items));
export const addToCart=(producto:Producto,cantidad:number)=>{
 const cart=getCart(); const item=cart.find(i=>i.idProducto===producto.id);
 if(item) item.cantidad=Math.min(item.cantidad+cantidad, producto.stock); else cart.push({idProducto:producto.id,cantidad});
 saveCart(cart);
};
export const updateQty=(idProducto:number,cantidad:number)=>{ const cart=getCart().map(i=>i.idProducto===idProducto?{...i,cantidad}:i).filter(i=>i.cantidad>0); saveCart(cart); };
export const removeItem=(idProducto:number)=>saveCart(getCart().filter(i=>i.idProducto!==idProducto));
export const clearCart=()=>localStorage.removeItem(KEY);
