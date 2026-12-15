import { PRODUCTS, getCategories } from "../../data/data";
import type { Product } from "../../types/product";

const EMOJI: Record<string, string> = {
  Pizzas: "🍕", Hamburguesas: "🍔", Bebidas: "🥤",
  Postres: "🍰", Empanadas: "🥟", Ensaladas: "🥗",
};

// ── Stats ────────────────────────────────────────────────────
function renderStats() {
  const total      = PRODUCTS.length;
  const disponibles = PRODUCTS.filter((p) => p.disponible && p.stock > 0).length;
  const sinStock   = PRODUCTS.filter((p) => !p.disponible || p.stock === 0).length;
  const categorias = getCategories().length;

  document.getElementById("stats-bar")!.innerHTML = `
    <div class="stat-card">
      <span class="stat-num">${total}</span>
      <span class="stat-label">Total productos</span>
    </div>
    <div class="stat-card stat-ok">
      <span class="stat-num">${disponibles}</span>
      <span class="stat-label">Disponibles</span>
    </div>
    <div class="stat-card stat-warn">
      <span class="stat-num">${sinStock}</span>
      <span class="stat-label">Sin stock</span>
    </div>
    <div class="stat-card stat-info">
      <span class="stat-num">${categorias}</span>
      <span class="stat-label">Categorías</span>
    </div>
  `;
}

// ── Tabla ────────────────────────────────────────────────────
function renderTabla(lista: Product[]) {
  const tbody = document.getElementById("tabla-productos")!;
  tbody.innerHTML = "";

  lista.forEach((p) => {
    const catNombre = p.categorias[0]?.nombre ?? "—";
    const sinStock  = !p.disponible || p.stock === 0;

    const tr = document.createElement("tr");
    if (sinStock) tr.classList.add("fila-sin-stock");

    tr.innerHTML = `
      <td class="td-id">#${String(p.id).padStart(3, "0")}</td>
      <td><img src="${p.imagen}" alt="${p.nombre}"
        onerror="this.src='https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=80&h=60&fit=crop'" /></td>
      <td class="td-nombre">${p.nombre}</td>
      <td><span class="cat-pill">${EMOJI[catNombre] ?? "🍽️"} ${catNombre}</span></td>
      <td class="td-precio">$${p.precio.toLocaleString("es-AR")}</td>
      <td class="td-stock ${sinStock ? "stock-cero" : ""}">${p.stock} u.</td>
      <td>
        <span class="estado-badge ${sinStock ? "badge-agotado" : "badge-ok"}">
          ${sinStock ? "Sin stock" : "Disponible"}
        </span>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

// ── Formulario toggle ────────────────────────────────────────
document.getElementById("form-toggle")!.addEventListener("click", () => {
  const wrapper = document.getElementById("form-wrapper")!;
  wrapper.classList.toggle("hidden");
});

// ── Formulario submit (agrega a la vista, no persiste) ───────
document.getElementById("form-producto")!.addEventListener("submit", (e) => {
  e.preventDefault();

  const nombre      = (document.getElementById("f-nombre")      as HTMLInputElement).value.trim();
  const precio      = Number((document.getElementById("f-precio") as HTMLInputElement).value);
  const stock       = Number((document.getElementById("f-stock")  as HTMLInputElement).value);
  const catNombre   = (document.getElementById("f-categoria")   as HTMLSelectElement).value;
  const descripcion = (document.getElementById("f-descripcion") as HTMLInputElement).value.trim();

  const nuevoProducto: Product = {
    id: Date.now(),
    eliminado: false,
    createdAt: new Date().toISOString(),
    nombre,
    precio,
    descripcion,
    stock,
    imagen: "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=80&h=60&fit=crop",
    disponible: stock > 0,
    categorias: [{
      id: 99,
      eliminado: false,
      createdAt: new Date().toISOString(),
      nombre: catNombre,
      descripcion: "",
    }],
  };

  PRODUCTS.push(nuevoProducto);
  renderStats();
  renderTabla(PRODUCTS);

  (e.target as HTMLFormElement).reset();
  document.getElementById("form-wrapper")!.classList.add("hidden");
});

// ── Init ─────────────────────────────────────────────────────
renderStats();
renderTabla(PRODUCTS);
