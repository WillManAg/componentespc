package controlador;

import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Carrito;
import modelo.ItemCarrito;
import modelo.Producto;

import java.io.IOException;

@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (!esClienteAutenticado(session, response, request.getContextPath())) {
            return;
        }

        Carrito carrito = obtenerOCrearCarrito(session);
        request.setAttribute("carrito", carrito);

        // Patrón flash: pasar el error a request y limpiarlo de sesión
        String errorCarrito = (String) session.getAttribute("errorCarrito");
        if (errorCarrito != null) {
            request.setAttribute("errorCarrito", errorCarrito);
            session.removeAttribute("errorCarrito");
        }

        request.getRequestDispatcher("/WEB-INF/vistas/compra/carrito.jsp")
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

        String accion = request.getParameter("accion");
        String idProductoTexto = request.getParameter("idProducto");
        String cantidadTexto = request.getParameter("cantidad");

        if (accion == null || idProductoTexto == null || idProductoTexto.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/carrito");
            return;
        }

        Carrito carrito = obtenerOCrearCarrito(session);

        try {
            Long idProducto = Long.parseLong(idProductoTexto.trim());

            switch (accion) {
                case "anadir":
                case "agregar":
                    procesarAgregar(session, carrito, idProducto, cantidadTexto);
                    break;
                case "actualizar":
                    procesarActualizar(session, carrito, idProducto, cantidadTexto);
                    break;
                case "eliminar":
                    carrito.eliminarProducto(idProducto);
                    break;
                default:
                    session.setAttribute("errorCarrito", "La acción solicitada no es válida.");
                    break;
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorCarrito", "El identificador o la cantidad no son válidos.");
        }

        response.sendRedirect(request.getContextPath() + "/carrito");
    }

    private void procesarAgregar(HttpSession session, Carrito carrito, Long idProducto, String cantidadTexto) {
        int cantidad = (cantidadTexto == null || cantidadTexto.isBlank()) ? 1 : Integer.parseInt(cantidadTexto.trim());

        if (cantidad <= 0) {
            session.setAttribute("errorCarrito", "La cantidad debe ser al menos 1 unidad.");
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            session.setAttribute("errorCarrito", "El producto seleccionado no existe.");
            return;
        }

        Integer stockDisponibleObj = producto.getStock();
        int stockDisponible = (stockDisponibleObj != null) ? stockDisponibleObj : 0;
        int enCarrito = obtenerCantidadEnCarrito(carrito, idProducto);

        if (cantidad > stockDisponible - enCarrito) {
            session.setAttribute("errorCarrito",
                    "No hay suficiente stock. Disponibles: " + stockDisponible + " unidades.");
            return;
        }

        carrito.agregarProducto(producto, cantidad);
    }

    private void procesarActualizar(HttpSession session, Carrito carrito, Long idProducto, String cantidadTexto) {
        if (cantidadTexto == null || cantidadTexto.isBlank()) {
            return;
        }

        int cantidad = Integer.parseInt(cantidadTexto.trim());

        if (cantidad <= 0) {
            carrito.actualizarCantidad(idProducto, cantidad);
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            session.setAttribute("errorCarrito", "El producto seleccionado no existe.");
            return;
        }

        Integer stockDisponibleObj = producto.getStock();
        int stockDisponible = (stockDisponibleObj != null) ? stockDisponibleObj : 0;

        carrito.actualizarProducto(producto);

        if (cantidad > stockDisponible) {
            session.setAttribute("errorCarrito",
                    "No hay suficiente stock. Disponibles: " + stockDisponible + " unidades.");
            return;
        }

        carrito.actualizarCantidad(idProducto, cantidad);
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

    private Carrito obtenerOCrearCarrito(HttpSession session) {
        Carrito carrito = (Carrito) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new Carrito();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }

    private int obtenerCantidadEnCarrito(Carrito carrito, Long idProducto) {
        for (ItemCarrito item : carrito.getItems()) {
            if (item.getProducto() != null && idProducto.equals(item.getProducto().getIdProducto())) {
                return item.getCantidad();
            }
        }
        return 0;
    }
}