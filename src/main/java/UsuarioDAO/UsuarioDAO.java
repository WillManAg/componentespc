package UsuarioDAO;

import modelo.Usuario;
import utilidades.HibernateUtil;
import utilidades.PasswordFileUtil;
import utilidades.PasswordUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UsuarioDAO {

    // Hash de una contraseña inventada. Se usa cuando el usuario no existe para
    // que la respuesta tarde lo mismo que con un usuario real (si no, midiendo
    // el tiempo se podría averiguar qué nombres de usuario están registrados).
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
     * Guarda el usuario en la base de datos y su hash en el fichero externo.
     * La contraseña llega en texto plano como parámetro; nunca se guarda
     * en la base de datos ni en la entidad.
     *
     * Si algo falla, se deshace la transacción y se borra el hash del fichero,
     * para no dejar el usuario a medias.
     */
    public void guardar(Usuario usuario, String passwordPlano) {

        if (passwordPlano == null || passwordPlano.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        Transaction transaction = null;
        Long idConHash = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.persist(usuario);   // IDENTITY: el INSERT se hace ya y el id queda disponible

            PasswordFileUtil.guardar(usuario.getIdUsuario(), PasswordUtil.cifrar(passwordPlano));
            idConHash = usuario.getIdUsuario();

            transaction.commit();

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            if (idConHash != null) {
                try {
                    PasswordFileUtil.eliminar(idConHash);
                } catch (RuntimeException ignorada) {
                    // Si tampoco se puede limpiar, el id no se reutilizará (AUTO_INCREMENT)
                }
            }
            throw e;
        }
    }

    /**
     * Comprueba las credenciales durante el inicio de sesión.
     *
     * @return el Usuario si existe y la contraseña es correcta; null en caso
     *         contrario (sin distinguir cuál falló).
     */
    public Usuario autenticar(String nomUsuario, String passwordPlano) {

        if (nomUsuario == null || passwordPlano == null) {
            return null;
        }

        Usuario usuario = buscarPorUsuario(nomUsuario);
        String hash = (usuario == null) ? null : PasswordFileUtil.obtener(usuario.getIdUsuario());

        if (hash == null) {
            PasswordUtil.verificar(passwordPlano, HASH_FALSO);
            return null;
        }

        return PasswordUtil.verificar(passwordPlano, hash) ? usuario : null;
    }
}