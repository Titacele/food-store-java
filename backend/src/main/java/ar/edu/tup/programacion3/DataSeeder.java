package ar.edu.tup.programacion3;

import ar.edu.tup.programacion3.entities.*;
import ar.edu.tup.programacion3.enums.Rol;
import ar.edu.tup.programacion3.repository.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * Clase encargada exclusivamente de cargar datos iniciales (seed data)
 * en la base de datos: categorías, productos y usuarios de prueba.
 *
 * A diferencia de MainJPA, esta clase:
 *  - Usa la persistence-unit real configurada en persistence.xml ("miUnidad"),
 *    a través de JPAUtil (la misma conexión que usa Main.java).
 *  - Solo INSERTA datos, no modifica ni elimina nada.
 *  - Verifica si ya existen datos antes de insertar, para poder
 *    ejecutarse varias veces sin generar duplicados.
 *
 * Ejecutar esta clase ANTES de usar el menú de Main.java para poder
 * listar categorías y productos.
 */
public class DataSeeder {

    public static void main(String[] args) {
        EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();
        EntityManager em = emf.createEntityManager();

        try {
            Long cantidadCategorias = em.createQuery(
                            "SELECT COUNT(c) FROM Categoria c", Long.class)
                    .getSingleResult();

            if (cantidadCategorias > 0) {
                System.out.println("Ya existen datos cargados (" + cantidadCategorias +
                        " categorías). No se insertó nada para evitar duplicados.");
                return;
            }

            em.getTransaction().begin();

            // =====================================================
            // CATEGORÍAS
            // =====================================================
            Categoria comidas = new Categoria("Comidas", "Comidas rápidas");
            Categoria bebidas = new Categoria("Bebidas", "Bebidas frías");
            Categoria postres = new Categoria("Postres", "Postres dulces");

            em.persist(comidas);
            em.persist(bebidas);
            em.persist(postres);

            // =====================================================
            // PRODUCTOS (10)
            // =====================================================
            Producto p1 = new Producto("Hamburguesa", 2500.0,
                    "Hamburguesa completa", 50,
                    "hamburguesa.jpg", true, comidas);

            Producto p2 = new Producto("Pizza", 3500.0,
                    "Pizza mozzarella", 40,
                    "pizza.jpg", true, comidas);

            Producto p3 = new Producto("Milanesa", 4200.0,
                    "Milanesa con papas", 30,
                    "milanesa.jpg", true, comidas);

            Producto p4 = new Producto("Empanadas", 1200.0,
                    "Empanadas de carne", 100,
                    "empanadas.jpg", true, comidas);

            Producto p5 = new Producto("Gaseosa", 1500.0,
                    "Cola 500ml", 80,
                    "gaseosa.jpg", true, bebidas);

            Producto p6 = new Producto("Agua", 1000.0,
                    "Agua mineral", 120,
                    "agua.jpg", true, bebidas);

            Producto p7 = new Producto("Jugo", 1300.0,
                    "Jugo de naranja", 60,
                    "jugo.jpg", true, bebidas);

            Producto p8 = new Producto("Cerveza", 1800.0,
                    "Cerveza rubia", 70,
                    "cerveza.jpg", true, bebidas);

            Producto p9 = new Producto("Helado", 2200.0,
                    "Helado artesanal", 25,
                    "helado.jpg", true, postres);

            Producto p10 = new Producto("Flan", 1800.0,
                    "Flan casero", 20,
                    "flan.jpg", true, postres);

            em.persist(p1);
            em.persist(p2);
            em.persist(p3);
            em.persist(p4);
            em.persist(p5);
            em.persist(p6);
            em.persist(p7);
            em.persist(p8);
            em.persist(p9);
            em.persist(p10);

            // =====================================================
            // USUARIOS
            // =====================================================
            Usuario u1 = new Usuario("Juan", "Perez", "juan@mail.com",
                    "111111", "1234", Rol.USUARIO);

            Usuario u2 = new Usuario("Maria", "Gomez", "maria@mail.com",
                    "222222", "1234", Rol.USUARIO);

            Usuario admin = new Usuario("Admin", "Sistema", "admin@mail.com",
                    "000000", "admin", Rol.ADMIN);

            em.persist(u1);
            em.persist(u2);
            em.persist(admin);

            em.getTransaction().commit();

            System.out.println("=================================");
            System.out.println("DATOS DE PRUEBA CARGADOS CON ÉXITO");
            System.out.println("3 categorías, 10 productos, 3 usuarios");
            System.out.println("=================================");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            JPAUtil.close();
        }
    }
}
