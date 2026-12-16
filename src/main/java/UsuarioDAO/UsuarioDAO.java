package UsuarioDAO;

import modelo.Usuario;
import utilidades.HibernateUtil;
import utilidades.PasswordUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UsuarioDAO {
    
      private static final String HASH_FALSO = PasswordUtil.cifrar("contraseña-falsa-para-igualar-tiempos");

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

    /**
     * Guarda un usuario. El atributo password debe llegar en texto plano;
     * se protege (hash) antes de persistir, de modo que nunca se almacena
     * la contraseña original.
     */
    public void guardar(Usuario usuario) {

        String passwordPlano = usuario.getPassword();

        if (passwordPlano == null || passwordPlano.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        Transaction transaction = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            usuario.setPassword(PasswordUtil.cifrar(passwordPlano));

            session.persist(usuario);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            // Si falla, se restaura el valor original para no dejar un hash en el objeto
            usuario.setPassword(passwordPlano);

            throw e;
        }
    }

    /**
     * Comprueba las credenciales durante el inicio de sesión.
     *
     * @return el Usuario si el nombre de usuario existe y la contraseña es
     *         correcta; null en caso contrario (sin distinguir cuál falló).
     */
    public Usuario autenticar(String nomUsuario, String passwordPlano) {

        if (nomUsuario == null || passwordPlano == null) {
            return null;
        }

        Usuario usuario = buscarPorUsuario(nomUsuario);

         if (usuario == null) {
            PasswordUtil.verificar(passwordPlano, HASH_FALSO);
            return null;
        }

        if (PasswordUtil.verificar(passwordPlano, usuario.getPassword())) {
            return usuario;
        }

        return null;
    }
}