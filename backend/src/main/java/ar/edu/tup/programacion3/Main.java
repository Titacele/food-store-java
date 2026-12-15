
package ar.edu.tup.programacion3;

import ar.edu.tup.programacion3.entities.*;
import ar.edu.tup.programacion3.enums.Estado;
import ar.edu.tup.programacion3.enums.FormaPago;
import ar.edu.tup.programacion3.enums.Rol;
import ar.edu.tup.programacion3.repository.*;

import java.util.*;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    public static void main(String[] args) {
        try {
            int op;
            do {
                System.out.println("\n=== FOOD STORE - MENÚ PRINCIPAL ===");
                System.out.println("1 - Categorías");
                System.out.println("2 - Productos");
                System.out.println("3 - Usuarios");
                System.out.println("4 - Pedidos");
                System.out.println("5 - Productos por categoría");
                System.out.println("6 - Pedidos por usuario");
                System.out.println("7 - Pedidos por estado");
                System.out.println("8 - Total facturado");
                System.out.println("0 - Salir");
                op = leerInt("Opción: ");
                switch (op) {
                    case 1 -> menuCategorias();
                    case 2 -> menuProductos();
                    case 3 -> menuUsuarios();
                    case 4 -> menuPedidos();
                    case 5 -> reporteProductosPorCategoria();
                    case 6 -> reportePedidosPorUsuario();
                    case 7 -> reportePedidosPorEstado();
                    case 8 -> totalFacturado();
                    case 0 -> System.out.println("Hasta luego.");
                    default -> System.out.println("Opción inválida.");
                }
            } while (op != 0);
        } finally {
            JPAUtil.close();
        }
    }

    private static void menuCategorias() {
        int op;
        do {
            System.out.println("\n--- CATEGORÍAS ---");
            System.out.println("1 - Alta");
            System.out.println("2 - Modificar");
            System.out.println("3 - Baja lógica");
            System.out.println("4 - Listar");
            System.out.println("0 - Volver");
            op = leerInt("Opción: ");
            switch (op) {
                case 1 -> altaCategoria();
                case 2 -> modificarCategoria();
                case 3 -> bajaCategoria();
                case 4 -> listarCategorias();
            }
        } while (op != 0);
    }

    private static void altaCategoria() {
        String nombre = leerNoVacio("Nombre: ");
        System.out.print("Descripción: ");
        String descripcion = sc.nextLine();
        Categoria c = categoriaRepo.guardar(new Categoria(nombre, descripcion));
        System.out.println("Categoría creada con ID " + c.getId());
    }

    private static void modificarCategoria() {
        listarCategorias();
        Long id = leerLong("ID de categoría: ");
        Optional<Categoria> op = categoriaRepo.buscarPorId(id);
        if (op.isEmpty() || op.get().isEliminado()) {
            System.out.println("Categoría no encontrada.");
            return;
        }
        Categoria c = op.get();
        System.out.print("Nuevo nombre (" + c.getNombre() + "): ");
        String nombre = sc.nextLine();
        if (!nombre.isBlank()) c.setNombre(nombre);
        System.out.print("Nueva descripción (" + c.getDescripcion() + "): ");
        String descripcion = sc.nextLine();
        if (!descripcion.isBlank()) c.setDescripcion(descripcion);
        categoriaRepo.guardar(c);
        System.out.println("Categoría actualizada.");
    }

    private static void bajaCategoria() {
        listarCategorias();
        Long id = leerLong("ID de categoría: ");
        System.out.print("Confirmar baja lógica (s/n): ");
        if (confirmar()) {
            System.out.println(categoriaRepo.eliminarLogico(id) ? "Categoría dada de baja." : "No se pudo dar de baja.");
        }
    }

    private static void listarCategorias() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorías activas.");
            return;
        }
        categorias.forEach(c -> System.out.println(c.getId() + " - " + c.getNombre() + " | " + c.getDescripcion()));
    }

    private static void menuProductos() {
        int op;
        do {
            System.out.println("\n--- PRODUCTOS ---");
            System.out.println("1 - Alta");
            System.out.println("2 - Modificar");
            System.out.println("3 - Baja lógica");
            System.out.println("4 - Listar");
            System.out.println("0 - Volver");
            op = leerInt("Opción: ");
            switch (op) {
                case 1 -> altaProducto();
                case 2 -> modificarProducto();
                case 3 -> bajaProducto();
                case 4 -> listarProductos();
            }
        } while (op != 0);
    }

    private static void altaProducto() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("Primero debe crear una categoría.");
            return;
        }
        listarCategorias();
        Long idCat = leerLong("ID de categoría: ");
        Categoria categoria = categoriaRepo.buscarPorId(idCat).orElse(null);
        if (categoria == null || categoria.isEliminado()) {
            System.out.println("Categoría inválida.");
            return;
        }

        String nombre = leerNoVacio("Nombre: ");
        double precio = leerDoublePositivo("Precio: ");
        System.out.print("Descripción: ");
        String descripcion = sc.nextLine();
        int stock = leerIntNoNegativo("Stock: ");
        System.out.print("Imagen (texto/url): ");
        String imagen = sc.nextLine();
        boolean disponible = leerBoolean("¿Disponible? (s/n): ");

        Producto producto = new Producto(nombre, precio, descripcion, stock, imagen, disponible, categoria);
        producto = productoRepo.guardar(producto);
        System.out.println("Producto creado con ID " + producto.getId());
    }

    private static void modificarProducto() {
        listarProductos();
        Long id = leerLong("ID de producto: ");
        Optional<Producto> op = productoRepo.buscarPorId(id);
        if (op.isEmpty() || op.get().isEliminado()) {
            System.out.println("Producto no encontrado.");
            return;
        }
        Producto p = op.get();

        System.out.print("Nuevo nombre (" + p.getNombre() + "): ");
        String nombre = sc.nextLine();
        if (!nombre.isBlank()) p.setNombre(nombre);

        System.out.print("Nuevo precio (" + p.getPrecio() + "): ");
        String precioTxt = sc.nextLine();
        if (!precioTxt.isBlank()) {
            double precio = Double.parseDouble(precioTxt);
            if (precio <= 0) {
                System.out.println("El precio debe ser > 0.");
                return;
            }
            p.setPrecio(precio);
        }

        System.out.print("Nueva descripción (" + p.getDescripcion() + "): ");
        String desc = sc.nextLine();
        if (!desc.isBlank()) p.setDescripcion(desc);

        System.out.print("Nuevo stock (" + p.getStock() + "): ");
        String stockTxt = sc.nextLine();
        if (!stockTxt.isBlank()) {
            int stock = Integer.parseInt(stockTxt);
            if (stock < 0) {
                System.out.println("El stock no puede ser negativo.");
                return;
            }
            p.setStock(stock);
        }

        System.out.print("Nueva imagen (" + p.getImagen() + "): ");
        String imagen = sc.nextLine();
        if (!imagen.isBlank()) p.setImagen(imagen);

        System.out.print("¿Disponible? actual=" + p.getDisponible() + " (s/n o Enter para mantener): ");
        String disp = sc.nextLine().trim().toLowerCase();
        if (disp.equals("s")) p.setDisponible(true);
        else if (disp.equals("n")) p.setDisponible(false);

        System.out.print("¿Cambiar categoría? (s/n): ");
        if (confirmar()) {
            listarCategorias();
            Long idCat = leerLong("Nuevo ID categoría: ");
            Categoria categoria = categoriaRepo.buscarPorId(idCat).orElse(null);
            if (categoria != null && !categoria.isEliminado()) {
                p.setCategoria(categoria);
            }
        }

        productoRepo.guardar(p);
        System.out.println("Producto actualizado.");
    }

    private static void bajaProducto() {
        listarProductos();
        Long id = leerLong("ID de producto: ");
        System.out.print("Confirmar baja lógica (s/n): ");
        if (confirmar()) {
            System.out.println(productoRepo.eliminarLogico(id) ? "Producto dado de baja." : "No se pudo dar de baja.");
        }
    }

    private static void listarProductos() {
        List<Producto> productos = productoRepo.listarActivos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos activos.");
            return;
        }
        productos.forEach(p -> System.out.printf(Locale.US,
                "%d - %s | $%.2f | stock=%d | disponible=%s | categoría=%s%n",
                p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), p.getDisponible(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : "-"));
    }

    private static void menuUsuarios() {
        int op;
        do {
            System.out.println("\n--- USUARIOS ---");
            System.out.println("1 - Alta");
            System.out.println("2 - Modificar");
            System.out.println("3 - Baja lógica");
            System.out.println("4 - Listar");
            System.out.println("5 - Buscar por mail");
            System.out.println("0 - Volver");
            op = leerInt("Opción: ");
            switch (op) {
                case 1 -> altaUsuario();
                case 2 -> modificarUsuario();
                case 3 -> bajaUsuario();
                case 4 -> listarUsuarios();
                case 5 -> buscarUsuarioPorMail();
            }
        } while (op != 0);
    }

    private static void altaUsuario() {
        String nombre = leerNoVacio("Nombre: ");
        String apellido = leerNoVacio("Apellido: ");
        String mail = leerNoVacio("Mail: ");
        if (usuarioRepo.buscarPorMail(mail).isPresent()) {
            System.out.println("Ya existe un usuario activo con ese mail.");
            return;
        }
        System.out.print("Celular: ");
        String celular = sc.nextLine();
        String contrasena = leerNoVacio("Contraseña: ");
        Rol rol = leerRol();
        Usuario u = usuarioRepo.guardar(new Usuario(nombre, apellido, mail, celular, contrasena, rol));
        System.out.println("Usuario creado con ID " + u.getId());
    }

    private static void modificarUsuario() {
        listarUsuarios();
        Long id = leerLong("ID de usuario: ");
        Optional<Usuario> op = usuarioRepo.buscarPorId(id);
        if (op.isEmpty() || op.get().isEliminado()) {
            System.out.println("Usuario no encontrado.");
            return;
        }
        Usuario u = op.get();

        System.out.print("Nombre (" + u.getNombre() + "): ");
        String nombre = sc.nextLine();
        if (!nombre.isBlank()) u.setNombre(nombre);

        System.out.print("Apellido (" + u.getApellido() + "): ");
        String apellido = sc.nextLine();
        if (!apellido.isBlank()) u.setApellido(apellido);

        System.out.print("Mail (" + u.getMail() + "): ");
        String mail = sc.nextLine();
        if (!mail.isBlank()) {
            Optional<Usuario> existente = usuarioRepo.buscarPorMail(mail);
            if (existente.isPresent() && !existente.get().getId().equals(u.getId())) {
                System.out.println("Ese mail ya está en uso.");
                return;
            }
            u.setMail(mail);
        }

        System.out.print("Celular (" + u.getCelular() + "): ");
        String celular = sc.nextLine();
        if (!celular.isBlank()) u.setCelular(celular);

        System.out.print("Contraseña (Enter para mantener): ");
        String contrasena = sc.nextLine();
        if (!contrasena.isBlank()) u.setContrasena(contrasena);

        System.out.print("¿Cambiar rol? actual=" + u.getRol() + " (s/n): ");
        if (confirmar()) {
            u.setRol(leerRol());
        }

        usuarioRepo.guardar(u);
        System.out.println("Usuario actualizado.");
    }

    private static void bajaUsuario() {
        listarUsuarios();
        Long id = leerLong("ID de usuario: ");
        System.out.print("Confirmar baja lógica (s/n): ");
        if (confirmar()) {
            System.out.println(usuarioRepo.eliminarLogico(id) ? "Usuario dado de baja." : "No se pudo dar de baja.");
        }
    }

    private static void listarUsuarios() {
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos.");
            return;
        }
        usuarios.forEach(u -> System.out.println(u.getId() + " - " + u.getNombre() + " " + u.getApellido() +
                " | " + u.getMail() + " | " + u.getRol()));
    }

    private static void buscarUsuarioPorMail() {
        String mail = leerNoVacio("Mail a buscar: ");
        Optional<Usuario> usuario = usuarioRepo.buscarPorMail(mail);
        System.out.println(usuario.map(Object::toString).orElse("No existe un usuario activo con ese mail."));
    }

    private static void menuPedidos() {
        int op;
        do {
            System.out.println("\n--- PEDIDOS ---");
            System.out.println("1 - Crear pedido");
            System.out.println("2 - Listar pedidos");
            System.out.println("3 - Cambiar estado");
            System.out.println("4 - Baja lógica");
            System.out.println("0 - Volver");
            op = leerInt("Opción: ");
            switch (op) {
                case 1 -> altaPedido();
                case 2 -> listarPedidos(pedidoRepo.listarActivos());
                case 3 -> cambiarEstadoPedido();
                case 4 -> bajaPedido();
            }
        } while (op != 0);
    }

    private static void altaPedido() {
        if (usuarioRepo.listarActivos().isEmpty() || productoRepo.listarActivos().isEmpty()) {
            System.out.println("Debe haber al menos un usuario y un producto activos.");
            return;
        }
        listarUsuarios();
        Long idUsuario = leerLong("ID del usuario: ");
        FormaPago formaPago = leerFormaPago();

        Map<Long, Integer> items = new LinkedHashMap<>();
        String seguir;
        do {
            listarProductos();
            Long idProducto = leerLong("ID del producto: ");
            int cantidad = leerInt("Cantidad: ");
            items.put(idProducto, cantidad);
            System.out.print("¿Agregar otro producto? (s/n): ");
            seguir = sc.nextLine().trim().toLowerCase();
        } while (seguir.equals("s"));

        try {
            Pedido pedido = pedidoRepo.crearPedido(idUsuario, formaPago, items);
            System.out.println("Pedido creado con ID " + pedido.getId() + " por $" + String.format(Locale.US, "%.2f", pedido.getTotal()));
        } catch (Exception e) {
            System.out.println("No se pudo crear el pedido: " + e.getMessage());
        }
    }

    private static void cambiarEstadoPedido() {
        listarPedidos(pedidoRepo.listarActivos());
        Long id = leerLong("ID de pedido: ");
        Optional<Pedido> op = pedidoRepo.buscarPorId(id);
        if (op.isEmpty() || op.get().isEliminado()) {
            System.out.println("Pedido no encontrado.");
            return;
        }
        Pedido pedido = op.get();
        System.out.println("Estado actual: " + pedido.getEstado());
        Estado estado = leerEstado();
        pedido.setEstado(estado);
        pedidoRepo.guardar(pedido);
        System.out.println("Estado actualizado.");
    }

    private static void bajaPedido() {
        listarPedidos(pedidoRepo.listarActivos());
        Long id = leerLong("ID de pedido: ");
        System.out.print("Confirmar baja lógica (s/n): ");
        if (confirmar()) {
            System.out.println(pedidoRepo.eliminarLogico(id) ? "Pedido dado de baja." : "No se pudo dar de baja.");
        }
    }

    private static void reporteProductosPorCategoria() {
        listarCategorias();
        Long idCat = leerLong("ID de categoría: ");
        List<Producto> productos = productoRepo.buscarPorCategoria(idCat);
        if (productos.isEmpty()) {
            System.out.println("No hay productos activos para esa categoría.");
            return;
        }
        productos.forEach(p -> System.out.printf(Locale.US, "%d - %s | $%.2f | stock=%d%n",
                p.getId(), p.getNombre(), p.getPrecio(), p.getStock()));
    }

    private static void reportePedidosPorUsuario() {
        listarUsuarios();
        Long idUsuario = leerLong("ID de usuario: ");
        listarPedidos(pedidoRepo.buscarPorUsuario(idUsuario));
    }

    private static void reportePedidosPorEstado() {
        Estado estado = leerEstado();
        listarPedidos(pedidoRepo.buscarPorEstado(estado));
    }

    private static void totalFacturado() {
        double total = pedidoRepo.buscarPorEstado(Estado.TERMINADO).stream()
                .map(Pedido::getTotal)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
        System.out.println("Total facturado: " + String.format(Locale.US, "$%.2f", total));
    }

    private static void listarPedidos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos para mostrar.");
            return;
        }
        for (Pedido pedido : pedidos) {
            System.out.println(pedido);
            for (DetallePedido detalle : pedido.getDetalles()) {
                System.out.printf(Locale.US, "   - %s x%d = $%.2f%n",
                        detalle.getProducto().getNombre(), detalle.getCantidad(), detalle.getSubtotal());
            }
        }
    }

    private static int leerInt(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }

    private static Long leerLong(String mensaje) {
        return (long) leerInt(mensaje);
    }

    private static int leerIntNoNegativo(String mensaje) {
        int valor;
        do {
            valor = leerInt(mensaje);
            if (valor < 0) System.out.println("Debe ser >= 0.");
        } while (valor < 0);
        return valor;
    }

    private static double leerDoublePositivo(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                double valor = Double.parseDouble(sc.nextLine());
                if (valor <= 0) {
                    System.out.println("Debe ser mayor a 0.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }

    private static String leerNoVacio(String mensaje) {
        String valor;
        do {
            System.out.print(mensaje);
            valor = sc.nextLine().trim();
            if (valor.isBlank()) System.out.println("El campo es obligatorio.");
        } while (valor.isBlank());
        return valor;
    }

    private static boolean leerBoolean(String mensaje) {
        System.out.print(mensaje);
        return confirmar();
    }

    private static boolean confirmar() {
        String valor = sc.nextLine().trim().toLowerCase();
        return valor.equals("s") || valor.equals("si");
    }

    private static Rol leerRol() {
        System.out.println("1 - ADMIN");
        System.out.println("2 - USUARIO");
        int op = leerInt("Rol: ");
        return op == 1 ? Rol.ADMIN : Rol.USUARIO;
    }

    private static Estado leerEstado() {
        Estado[] values = Estado.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + " - " + values[i]);
        }
        int op = leerInt("Estado: ");
        return values[Math.max(0, Math.min(op - 1, values.length - 1))];
    }

    private static FormaPago leerFormaPago() {
        FormaPago[] values = FormaPago.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + " - " + values[i]);
        }
        int op = leerInt("Forma de pago: ");
        return values[Math.max(0, Math.min(op - 1, values.length - 1))];
    }
}
