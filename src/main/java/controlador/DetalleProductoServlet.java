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
import modelo.Producto;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@WebServlet("/producto")
public class DetalleProductoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        ProductoDAO productoDAO = new ProductoDAO();

        Long id;

        // lee y valida el id
        try {

            id = Long.valueOf(request.getParameter("id"));

            if (id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identificador de producto incorrecto.");

            return;
        }

        // Busca el producto por su id en la bd
        Producto producto = productoDAO.buscarPorId(id);

        if (producto == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "El producto no existe.");

            return;
        }

        // Envia el producto  a la via
        request.setAttribute("producto", producto);

        request.getRequestDispatcher(
                "/WEB-INF/vistas/tienda/detalleProducto.jsp")
                .forward(request, response);
    }
}
