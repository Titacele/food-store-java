
package ar.edu.tup.programacion3.repository;

import ar.edu.tup.programacion3.entities.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class UsuarioRepository extends BaseRepository<Usuario> {
    public UsuarioRepository() {
        super(Usuario.class);
    }

    public Optional<Usuario> buscarPorMail(String mail) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Usuario> q = em.createQuery(
                    "SELECT u FROM Usuario u WHERE lower(u.mail) = lower(:mail) AND u.eliminado = false",
                    Usuario.class
            );
            List<Usuario> res = q.setParameter("mail", mail).getResultList();
            return res.stream().findFirst();
        } finally {
            em.close();
        }
    }
}
