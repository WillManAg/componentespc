/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author william.marin
 */

import dao.CategoriaDAO;
import dao.ProductoDAO;
import modelo.Categoria;
import modelo.Producto;
import seguridad.SesionUtil;
import seguridad.UsuarioSesion;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = {
    "/admin/productos",
    "/admin/productos/formulario"
})
public class AdminProductosServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    // IMPORTANTEE verificar los permisos antes de ejecutar el doGet o doPost
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSesion usuario = SesionUtil.getUsuario(request);

        if (usuario == null) {
            SesionUtil.redirigirALogin(request, response);
            return;
        }

        if (!usuario.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        super.service(request, response);
    }

    // con GET mostrar el listado o el formulario.
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        // Se reutiliza el token de seguridad o se genera si no existe.
        if (sesion.getAttribute("csrfToken") == null) {
            sesion.setAttribute("csrfToken", UUID.randomUUID().toString());
        }

        try {

            if (request.getServletPath().equals("/admin/productos/formulario")) {

                String id = parametro(request, "id");

                // Si no se recibe ID se entiende que se está creando el producto
                if (id.isEmpty()) {
                    mostrarFormulario(request, response, null,
                            Map.of("stock", "0"));
                    return;
                }

                // Si recibimos ID pues es que se está modificando un producto.
                Producto producto = productoDAO.buscarPorId(leerId(id));

                if (producto == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                mostrarFormulario(request, response,
                        producto.getIdProducto(), valoresProducto(producto));

            } else {

                // En eliminación mostramos antes una confirmación.
                String confirmar = parametro(request, "confirmar");

                if (!confirmar.isEmpty()) {

                    Producto producto = productoDAO.buscarPorId(leerId(confirmar));

                    if (producto == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }

                    request.setAttribute("confirmarProducto", producto);
                }

                request.setAttribute("productos", productoDAO.listarTodos());

                request.getRequestDispatcher(
                        "/WEB-INF/vistas/admin/adminProductos.jsp")
                        .forward(request, response);
            }

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identificador incorrecto.");
        }
    }

    // POST > crear, modificar o eliminar
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Comprobación del token CSRF
        Object token = request.getSession(false).getAttribute("csrfToken");

        if (!(token instanceof String)
                || !token.equals(request.getParameter("csrfToken"))) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Token de seguridad incorrecto.");

            return;
        }

        String accion = parametro(request, "accion");

        // DELETE
        if (accion.equals("eliminar")) {

            try {

                Long id = leerId(parametro(request, "idProducto"));

                if (!productoDAO.eliminar(id)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                redirigir(request, response, "eliminado");

            } catch (IllegalArgumentException e) {

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Identificador incorrecto.");

            } catch (IllegalStateException e) {

                getServletContext().log("No se pudo eliminar el producto", e);

                response.sendError(HttpServletResponse.SC_CONFLICT,
                        "No se puede eliminar el producto. Comprueba si está asociado a un pedido.");
            }

            return;
        }

        // Comprobar que la acción sea válida
        if (!accion.equals("crear") && !accion.equals("modificar")) {

            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Long id = null;

        if (accion.equals("modificar")) {

            try {
                id = leerId(parametro(request, "idProducto"));

            } catch (IllegalArgumentException e) {

                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        // Conservar los datos que están en el formulario
        Map<String, String> valores = new HashMap<>();

        for (String campo : new String[]{
            "nombre", "descripcion", "precio", "stock",
            "imagen", "idCategoria", "stockOriginal"
        }) {
            valores.put(campo, parametro(request, campo));
        }

        Producto datos;
        int stockOriginal = 0;

        // Validar los campos antes de modificar la base de datos
        try {

            datos = validarProducto(valores);

            if (id != null) {
                stockOriginal = leerStock(valores.get("stockOriginal"));
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute("error", e.getMessage());

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            mostrarFormulario(request, response, id, valores);
            return;
        }

        try {

            // CREATE
            if (accion.equals("crear")) {

                productoDAO.crear(datos);
                redirigir(request, response, "creado");

            // UPDATE
            } else {

                if (!productoDAO.modificar(id, datos, stockOriginal)) {

                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                redirigir(request, response, "modificado");
            }

        } catch (IllegalStateException e) {

            getServletContext().log("No se pudo guardar el producto", e);

            response.sendError(HttpServletResponse.SC_CONFLICT,
                    "No se pudo guardar el producto. Vuelve a abrir el formulario y comprueba el stock.");
        }
    }

    // Valida los datos y construye el objeto Producto
    private Producto validarProducto(Map<String, String> valores) {

        String nombre = valores.get("nombre");
        String descripcion = valores.get("descripcion");
        String precio = valores.get("precio");
        String imagen = valores.get("imagen");

        if (nombre.isEmpty() || nombre.length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio y admite hasta 150 caracteres.");
        }

        if (descripcion.isEmpty() || descripcion.length() > 16000) {
            throw new IllegalArgumentException(
                    "Introduce una descripción válida.");
        }

        if (!precio.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException(
                    "Introduce un precio válido y no negativo.");
        }

        int stock = leerStock(valores.get("stock"));

        if (imagen.length() > 255) {
            throw new IllegalArgumentException(
                    "La imagen admite hasta 255 caracteres.");
        }

        Long idCategoria = leerId(valores.get("idCategoria"));

        Categoria categoria = categoriaDAO.buscarPorId(idCategoria);

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "La categoría seleccionada no existe.");
        }

        Producto producto = new Producto();

        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setImagen(imagen.isEmpty() ? null : imagen);
        producto.setCategoria(categoria);

        return producto;
    }

    // Prepara la información de un producto que ya existe para editarlo
    private Map<String, String> valoresProducto(Producto p) {

        return Map.of(
                "nombre", p.getNombre(),
                "descripcion", p.getDescripcion(),
                "precio", p.getPrecio().toPlainString(),
                "stock", p.getStock().toString(),
                "imagen", p.getImagen() == null ? "" : p.getImagen(),
                "idCategoria", p.getCategoria().getIdCategoria().toString(),
                "stockOriginal", p.getStock().toString()
        );
    }

    // Envía el formulario con sus datos y categorías
    private void mostrarFormulario(HttpServletRequest request,
            HttpServletResponse response, Long id,
            Map<String, String> valores)
            throws ServletException, IOException {

        request.setAttribute("idProducto", id);
        request.setAttribute("valores", valores);
        request.setAttribute("categorias", categoriaDAO.listarTodas());

        request.getRequestDispatcher(
                "/WEB-INF/vistas/admin/formularioProducto.jsp")
                .forward(request, response);
    }

    // Regresa al listado después de una operación correcta.
    private void redirigir(HttpServletRequest request,
            HttpServletResponse response, String resultado)
            throws IOException {

        response.sendRedirect(request.getContextPath()
                + "/admin/productos?resultado=" + resultado);
    }

    private String parametro(HttpServletRequest request, String nombre) {

        String valor = request.getParameter(nombre);

        return valor == null ? "" : valor.strip();
    }

    private Long leerId(String valor) {

        try {

            long id = Long.parseLong(valor);

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Id incorrecto.");
        }
    }

    private int leerStock(String valor) {

        try {

            int stock = Integer.parseInt(valor);

            if (stock < 0) {
                throw new NumberFormatException();
            }

            return stock;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El stock debe ser un número entero NO negativo.");
        }
    }
}

