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

        HttpSession session = request.getSession(false);
        if (!esClienteAutenticado(session, response, request.getContextPath())) {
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

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (!esClienteAutenticado(session, response, request.getContextPath())) {
            return;
        }

        if (!esCsrfValido(session, request.getParameter("csrfToken"))) {
            session.setAttribute("errorCarrito", "Petición rechazada por seguridad (token CSRF no válido).");
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null || carrito.estaVacio()) {
            session.setAttribute("errorCarrito", "El carrito está vacío. Añade artículos antes de tramitar la compra.");
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        try {
            Long idUsuario = (Long) session.getAttribute("idUsuario");
            Long idPedido = compraServicio.procesarCompra(idUsuario, carrito);
            carrito.vaciar();
            session.setAttribute("mensajeExito", "Compra confirmada correctamente. Número de pedido: " + idPedido);
            response.sendRedirect(request.getContextPath() + "/catalogo");
        } catch (IllegalArgumentException | IllegalStateException e) {
            session.setAttribute("errorCarrito", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/carrito");
        } catch (RuntimeException e) {
            getServletContext().log("Error inesperado al procesar la compra", e);
            session.setAttribute("errorCarrito", "No se pudo completar la compra por un error interno. Inténtalo de nuevo.");
            response.sendRedirect(request.getContextPath() + "/carrito");
        }
    }

    private boolean esClienteAutenticado(HttpSession session, HttpServletResponse response, String contexto)
            throws IOException {
        if (session == null || !(session.getAttribute("idUsuario") instanceof Long)) {
            response.sendRedirect(contexto + "/login");
            return false;
        }
        if (!"CLIENTE".equals(String.valueOf(session.getAttribute("rol")))) {
            response.sendRedirect(contexto + "/catalogo");
            return false;
        }
        return true;
    }

    private boolean esCsrfValido(HttpSession session, String csrfFormulario) {
        String csrfSesion = (String) session.getAttribute("csrfToken");
        return csrfSesion != null && !csrfSesion.isBlank() && csrfSesion.equals(csrfFormulario);
    }
}