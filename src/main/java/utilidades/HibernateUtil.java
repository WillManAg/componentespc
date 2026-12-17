
package utilidades;
import modelo.Usuario;
import modelo.Categoria;
import modelo.Producto;
import modelo.Pedido;
import modelo.LineaPedido;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
/**
 *
 * @author william.marin
 */
public class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Usuario.class)
                    .addAnnotatedClass(Categoria.class)
                    .addAnnotatedClass(Producto.class)
                    .addAnnotatedClass(Pedido.class)
                    .addAnnotatedClass(LineaPedido.class)
                    .buildSessionFactory();
        }
        return sessionFactory;
    }

    public static synchronized void cerrar() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}

