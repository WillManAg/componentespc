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
import modelo.Producto;
import java.math.BigDecimal;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/probarCrudProductos")
public class ProbarCrudProductosServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain;charset=UTF-8");

        PrintWriter out = response.getWriter();

        ProductoDAO productoDAO = new ProductoDAO();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        // Prueba del CREATE
        Producto producto = new Producto();

        producto.setNombre("Producto de prueba del CRUD");
        producto.setDescripcion("Prueba temporal");
        producto.setPrecio(new BigDecimal("19.99"));
        producto.setStock(5);
        producto.setImagen("prueba.png");
        producto.setCategoria(categoriaDAO.listarTodas().getFirst());

        Long id = productoDAO.crear(producto);

        out.println("CREATE - ID generado: " + id);

        // Prueba del READ
        Producto encontrado = productoDAO.buscarPorId(id);

        out.println("READ - Nombre: " + encontrado.getNombre());

        // Prueba del UPDATE
        producto.setNombre("Producto modificado");
        producto.setPrecio(new BigDecimal("29.99"));

        boolean modificado = productoDAO.modificar(id, producto, 5);

        out.println("UPDATE - Correcto: " + modificado);
        out.println("Nuevo precio: "
                + productoDAO.buscarPorId(id).getPrecio());

        // prueba del DELETE
        boolean eliminado = productoDAO.eliminar(id);

        out.println("DELETE - Correcto: " + eliminado);

        // prueba final
        out.println("Producto eliminado: "
                + productoDAO.buscarPorId(id));
    }
}
