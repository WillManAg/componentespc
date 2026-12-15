/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author william.marin
 */

import dao.ProductoDAO;
import dao.CategoriaDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/catalogo")
public class CatalogoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        ProductoDAO productoDAO = new ProductoDAO();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        String nombre = parametro(request, "nombre");
        String categoria = parametro(request, "idCategoria");
        String minimo = parametro(request, "precioMin");
        String maximo = parametro(request, "precioMax");
        String disponibilidad = parametro(request, "disponibilidad");

        Long idCategoria = null;
        BigDecimal precioMin = null;
        BigDecimal precioMax = null;
        Boolean conStock = null;

        String error = null;

        // para convertir y validar los parámetros recibidos
        try {

            if (!categoria.isEmpty()) {
                idCategoria = Long.valueOf(categoria);

                if (idCategoria <= 0) {
                    throw new IllegalArgumentException();
                }
            }

            precioMin = leerPrecio(minimo);
            precioMax = leerPrecio(maximo);

            if (precioMin != null && precioMax != null
                    && precioMin.compareTo(precioMax) > 0) {

                throw new IllegalArgumentException();
            }

            switch (disponibilidad) {

                case "", "todos" -> conStock = null;
                case "disponible" -> conStock = true;
                case "agotado" -> conStock = false;

                default -> throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            error = "Comprueba los filtros seleccionados y el rango de los precios.";
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }

        // Recuperamos los productos que cumplen con los filtros si son válidos.
        if (error == null) {

            request.setAttribute("productos", productoDAO.buscar(
                    nombre, idCategoria, precioMin, precioMax, conStock));

        } else {

            request.setAttribute("productos", List.of());
            request.setAttribute("error", error);
        }

        // Recuperamos las categorías para el formulario
        request.setAttribute("categorias", categoriaDAO.listarTodas());

        // Conservamos los filtros seleccionados.
        request.setAttribute("nombre", nombre);
        request.setAttribute("idCategoria", idCategoria);
        request.setAttribute("precioMin", minimo);
        request.setAttribute("precioMax", maximo);
        request.setAttribute("disponibilidad", disponibilidad);

        // Envia toda la información a la vista
        request.getRequestDispatcher("/WEB-INF/vistas/tienda/catalogo.jsp")
                .forward(request, response);
    }

    // Para evitar los null
    private String parametro(HttpServletRequest request, String nombre) {

        String valor = request.getParameter(nombre);

        return valor == null ? "" : valor.strip();
    }

    // Poner bien el formato del precio y lo comprueba
    private BigDecimal leerPrecio(String valor) {

        if (valor.isEmpty()) {
            return null;
        }

        if (!valor.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException();
        }

        return new BigDecimal(valor);
    }
}
