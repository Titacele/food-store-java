
package ar.edu.tup.programacion3.repository;

import ar.edu.tup.programacion3.entities.Producto;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ProductoRepository extends BaseRepository<Producto>{

    public ProductoRepository(){
        super(Producto.class);
    }

    // Consulta JPQL que devuelve los productos activos de una categoría.
    public List<Producto> buscarPorCategoria(Long categoriaId){
        EntityManager em = emf.createEntityManager();
        try{
            return em.createQuery(
                    "SELECT p FROM Producto p WHERE p.categoria.id = :categoriaId AND p.eliminado = false",
                    Producto.class)
                    .setParameter("categoriaId", categoriaId)
                    .getResultList();
        }finally{
            em.close();
        }
    }
}
