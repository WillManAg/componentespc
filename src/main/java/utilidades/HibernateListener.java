/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
