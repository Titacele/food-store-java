
import { defineConfig } from "vite";
import { resolve } from "path";
export default defineConfig({
  build: { rollupOptions: { input: {
    index: resolve(__dirname, "index.html"),
    login: resolve(__dirname, "src/pages/auth/login/login.html"),
    registro: resolve(__dirname, "src/pages/auth/registro/registro.html"),
    home: resolve(__dirname, "src/pages/store/home/index.html"),
    detail: resolve(__dirname, "src/pages/store/productDetail/index.html"),
    cart: resolve(__dirname, "src/pages/store/cart/cart.html"),
    ordersClient: resolve(__dirname, "src/pages/client/orders/index.html"),
    adminHome: resolve(__dirname, "src/pages/admin/adminHome/index.html"),
    adminCategories: resolve(__dirname, "src/pages/admin/categories/index.html"),
    adminProducts: resolve(__dirname, "src/pages/admin/products/index.html"),
    adminOrders: resolve(__dirname, "src/pages/admin/orders/index.html"),
  }}}
});
