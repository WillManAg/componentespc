package UsuarioDAO;

import modelo.Usuario;
import utilidades.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UsuarioDAO {

    public Usuario buscarPorUsuario(String nomUsuario) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Usuario WHERE nomUsuario = :usuario",
                    Usuario.class)
                    .setParameter("usuario", nomUsuario)
                    .uniqueResult();
        }
    }

    public Usuario buscarPorCorreo(String correo) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) { 

            return session.createQuery(
                    "FROM Usuario WHERE correo = :correo",
                    Usuario.class)
                    .setParameter("correo", correo)
                    .uniqueResult();
        }
    }

    public void guardar(Usuario usuario) {

        Transaction transaction = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.persist(usuario);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }
}