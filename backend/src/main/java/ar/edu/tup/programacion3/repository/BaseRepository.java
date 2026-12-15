
package ar.edu.tup.programacion3.repository;

import ar.edu.tup.programacion3.entities.Base;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public abstract class BaseRepository<T extends Base> {
    protected final EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();
    protected final Class<T> clazz;

    protected BaseRepository(Class<T> clazz) {
        this.clazz = clazz;
    }

    public T guardar(T entity) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T managed;
            if (entity.getId() == null) {
                em.persist(entity);
                managed = entity;
            } else {
                managed = em.merge(entity);
            }
            tx.commit();
            return managed;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<T> buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(clazz, id));
        } finally {
            em.close();
        }
    }

    public List<T> listarActivos() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "FROM " + clazz.getSimpleName() + " e WHERE e.eliminado = false ORDER BY e.id",
                    clazz
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public boolean eliminarLogico(Long id) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            T entity = em.find(clazz, id);
            if (entity == null || entity.isEliminado()) {
                return false;
            }
            tx.begin();
            entity.setEliminado(true);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
