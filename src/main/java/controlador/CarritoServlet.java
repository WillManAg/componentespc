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

        Carrito carrito = obtenerOCrearCarrito(request.getSession());
        request.setAttribute("carrito", carrito);

        request.getRequestDispatcher("/WEB-INF/vistas/compra/carrito.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Carrito carrito = obtenerOCrearCarrito(session);

        String accion = request.getParameter("accion");
        String idProductoTexto = request.getParameter("idProducto");
        String cantidadTexto = request.getParameter("cantidad");

        if (accion != null && idProductoTexto != null) {
            try {
                Long idProducto = Long.parseLong(idProductoTexto);

                switch (accion) {
                    case "agregar":
                        procesarAgregar(session, carrito, idProducto, cantidadTexto);
                        break;
                    case "actualizar":
                        procesarActualizar(session, carrito, idProducto, cantidadTexto);
                        break;
                    case "eliminar":
                        carrito.eliminarProducto(idProducto);
                        break;
                }
            } catch (NumberFormatException e) {
                session.setAttribute("errorCarrito", "El identificador o la cantidad no son válidos.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/carrito");
    }

    private void procesarAgregar(HttpSession session, Carrito carrito, Long idProducto, String cantidadTexto) {
        int cantidad = (cantidadTexto == null || cantidadTexto.isBlank()) ? 1 : Integer.parseInt(cantidadTexto);

        if (cantidad <= 0) {
            session.setAttribute("errorCarrito", "La cantidad debe ser al menos 1 unidad.");
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            session.setAttribute("errorCarrito", "El producto seleccionado no existe.");
            return;
        }

        int enCarrito = obtenerCantidadEnCarrito(carrito, idProducto);
        if (enCarrito + cantidad > producto.getStock()) {
            session.setAttribute("errorCarrito",
                    "No hay suficiente stock. Disponibles: " + producto.getStock() + " unidades.");
            return;
        }

        carrito.agregarProducto(producto, cantidad);
    }

    private void procesarActualizar(HttpSession session, Carrito carrito, Long idProducto, String cantidadTexto) {
        if (cantidadTexto == null || cantidadTexto.isBlank()) {
            return;
        }

        int cantidad = Integer.parseInt(cantidadTexto);

        if (cantidad <= 0) {
            carrito.actualizarCantidad(idProducto, cantidad);
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            session.setAttribute("errorCarrito", "El producto seleccionado no existe.");
            return;
        }

        if (cantidad > producto.getStock()) {
            session.setAttribute("errorCarrito",
                    "No hay suficiente stock. Disponibles: " + producto.getStock() + " unidades.");
            return;
        }

        carrito.actualizarCantidad(idProducto, cantidad);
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
            if (item.getProducto().getIdProducto().equals(idProducto)) {
                return item.getCantidad();
            }
        }
        return 0;
    }
}