
package ar.edu.tup.programacion3.repository;

import ar.edu.tup.programacion3.entities.Pedido;
import ar.edu.tup.programacion3.entities.Producto;
import ar.edu.tup.programacion3.entities.Usuario;
import ar.edu.tup.programacion3.enums.Estado;
import ar.edu.tup.programacion3.enums.FormaPago;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Map;

public class PedidoRepository extends BaseRepository<Pedido> {
    public PedidoRepository() {
        super(Pedido.class);
    }

    public List<Pedido> buscarPorUsuario(Long usuarioId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles d " +
                    "LEFT JOIN FETCH d.producto WHERE p.usuario.id = :usuarioId AND p.eliminado = false ORDER BY p.fecha DESC, p.id DESC",
                    Pedido.class
            ).setParameter("usuarioId", usuarioId).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pedido> buscarPorEstado(Estado estado) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles d " +
                    "LEFT JOIN FETCH d.producto WHERE p.estado = :estado AND p.eliminado = false ORDER BY p.fecha DESC, p.id DESC",
                    Pedido.class
            ).setParameter("estado", estado).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Pedido> listarActivos() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles d " +
                    "LEFT JOIN FETCH d.producto WHERE p.eliminado = false ORDER BY p.fecha DESC, p.id DESC",
                    Pedido.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Pedido crearPedido(Long usuarioId, FormaPago formaPago, Map<Long, Integer> productosYCantidades) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Usuario usuario = em.find(Usuario.class, usuarioId);
            if (usuario == null || usuario.isEliminado()) {
                throw new IllegalArgumentException("El usuario no existe o está dado de baja.");
            }
            if (productosYCantidades == null || productosYCantidades.isEmpty()) {
                throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
            }

            Pedido pedido = new Pedido(usuario, formaPago);

            for (Map.Entry<Long, Integer> entry : productosYCantidades.entrySet()) {
                Long productoId = entry.getKey();
                int cantidad = entry.getValue();

                if (cantidad <= 0) {
                    throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
                }

                Producto producto = em.find(Producto.class, productoId);
                if (producto == null || producto.isEliminado()) {
                    throw new IllegalArgumentException("Producto inexistente: " + productoId);
                }
                if (!Boolean.TRUE.equals(producto.getDisponible())) {
                    throw new IllegalArgumentException("Producto no disponible: " + producto.getNombre());
                }
                if (producto.getStock() < cantidad) {
                    throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
                }

                producto.setStock(producto.getStock() - cantidad);
                if (producto.getStock() == 0) {
                    producto.setDisponible(false);
                }

                pedido.addDetallePedido(cantidad, producto);
            }

            pedido.calcularTotal();
            em.persist(pedido);
            tx.commit();
            return pedido;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
