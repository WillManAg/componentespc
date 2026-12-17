
package utilidades;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 *
 * @author william.marin
 */
@WebListener
public class HibernateListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Método para que tomcat detener o redesplegar la aplicacion.
        HibernateUtil.cerrar();
    }
}
