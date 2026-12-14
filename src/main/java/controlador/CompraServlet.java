package controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Carrito;
import servicio.CompraServicio;

import java.io.IOException;

@WebServlet("/comprar")
public class CompraServlet extends HttpServlet {

    private final CompraServicio compraServicio = new CompraServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Long idUsuario = (Long) session.getAttribute("idUsuario");

        if (idUsuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null || carrito.estaVacio()) {
            session.setAttribute("errorCarrito", "El carrito está vacío. Añade artículos antes de tramitar la compra.");
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        request.setAttribute("carrito", carrito);
        request.getRequestDispatcher("/WEB-INF/vistas/compra/finalizarCompra.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Long idUsuario = (Long) session.getAttribute("idUsuario");

        if (idUsuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String csrfSesion = (String) session.getAttribute("csrfToken");
        String csrfFormulario = request.getParameter("csrfToken");
        if (csrfSesion != null && !csrfSesion.equals(csrfFormulario)) {
            session.setAttribute("errorCarrito", "Petición rechazada por seguridad (token CSRF no válido).");
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null || carrito.estaVacio()) {
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        try {
            Long idPedido = compraServicio.procesarCompra(idUsuario, carrito);
            carrito.vaciar();
            session.setAttribute("mensajeExito", "Compra confirmada correctamente. Número de pedido: " + idPedido);
            response.sendRedirect(request.getContextPath() + "/catalogo");
        } catch (RuntimeException e) {
            session.setAttribute("errorCarrito", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/carrito");
        }
    }
}