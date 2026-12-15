import type { Categoria, Pedido, Producto, Usuario } from "../types/models";

const normalizeRol = (rol?: string) => rol === "CLIENTE" ? "USUARIO" : (rol || "USUARIO");

export async function fetchCategorias(): Promise<Categoria[]> {
  const res = await fetch("/data/categorias.json");
  const data = await res.json();
  return (data || []).map((c: any) => ({
    id: c.id,
    nombre: c.nombre,
    descripcion: c.descripcion ?? "",
    imagen: c.imagen ?? "",
    eliminado: Boolean(c.eliminado)
  }));
}

export async function fetchProductos(): Promise<Producto[]> {
  const res = await fetch("/data/productos.json");
  const data = await res.json();
  return (data || []).map((p: any) => ({
    id: p.id,
    nombre: p.nombre,
    precio: Number(p.precio ?? 0),
    descripcion: p.descripcion ?? "",
    stock: Number(p.stock ?? 0),
    imagen: p.imagen ?? "",
    disponible: p.disponible !== false,
    eliminado: Boolean(p.eliminado),
    categoriaId: p.categoriaId ?? p.categorias?.[0]?.id ?? 0
  }));
}

export async function fetchUsuarios(): Promise<Usuario[]> {
  const res = await fetch("/data/usuarios.json");
  const data = await res.json();
  return (data || []).map((u: any) => ({
    id: u.id,
    nombre: u.nombre ?? "",
    apellido: u.apellido ?? "",
    mail: u.mail ?? u.email ?? "",
    celular: u.celular ?? "",
    password: u.password ?? "",
    rol: normalizeRol(u.rol) as Usuario["rol"]
  }));
}

export async function fetchPedidos(): Promise<Pedido[]> {
  const res = await fetch("/data/pedidos.json");
  const data = await res.json();
  return (data || []).map((p: any) => ({
    id: p.id,
    fecha: p.fecha ?? p.createdAt ?? new Date().toISOString(),
    estado: p.estado ?? "PENDIENTE",
    total: Number(p.total ?? 0),
    formaPago: p.formaPago ?? "EFECTIVO",
    idUsuario: p.idUsuario ?? p.usuario?.id ?? 0,
    detalles: (p.detalles || []).map((d: any) => ({
      idProducto: d.idProducto ?? d.producto?.id ?? 0,
      cantidad: Number(d.cantidad ?? 0),
      subtotal: Number(d.subtotal ?? 0)
    }))
  }));
}