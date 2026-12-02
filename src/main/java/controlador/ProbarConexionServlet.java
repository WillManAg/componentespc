/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import org.hibernate.Transaction;
import utilidades.HibernateUtil;

/**
 *
 * @author william.marin
 */
@WebServlet("/probarConexion")
public class ProbarConexionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Session session = null;
        Transaction transaccion = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaccion = session.beginTransaction();

            request.setAttribute("usuarios", contar(session, "Usuario"));
            request.setAttribute("categorias", contar(session, "Categoria"));
            request.setAttribute("productos", contar(session, "Producto"));
            request.setAttribute("pedidos", contar(session, "Pedido"));
            request.setAttribute("lineas", contar(session, "LineaPedido"));

            // Una consulta HQL que comprueba la relacion Producto-Categoria.
            Long relacionados = session.createSelectionQuery(
                    "select count(p) from Producto p join p.categoria", Long.class)
                    .getSingleResult();
            request.setAttribute("relacionados", relacionados);

            transaccion.commit();
            request.setAttribute("correcto", true);

        } catch (RuntimeException e) {
            if (transaccion != null && transaccion.isActive()) {
                transaccion.rollback();
            }
            getServletContext().log("Error en la prueba de Hibernate", e);
            request.setAttribute("correcto", false);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            if (session != null) {
                session.close();
            }
        }

        request.getRequestDispatcher("/WEB-INF/vistas/conexion.jsp")
                .forward(request, response);
    }

    private long contar(Session session, String entidad) {
        // Los nombres se proporcionan desde el propio codigo, no desde el usuario.
        return session.createSelectionQuery(
                "select count(e) from " + entidad + " e", Long.class)
                .getSingleResult();
    }
}

