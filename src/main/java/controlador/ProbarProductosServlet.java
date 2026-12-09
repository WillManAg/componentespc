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
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/probarProductos")
public class ProbarProductosServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request,
                        HttpServletResponse response)
            throws IOException {
        
        response.setContentType("text/plain;charset=UTF-8");
        
        ProductoDAO dao = new ProductoDAO();
        List<Producto> productos = dao.listarTodos();
        
        PrintWriter out = response.getWriter();
        
        out.println("Total de productos: " + productos.size());
        out.println();
        
        // Imprimir todos los productos y su cat
        for (Producto p : productos) {

            out.println(p.getIdProducto() + " - "
                    + p.getNombre() + " | "
                    + p.getCategoria().getNombre() + " | "
                    + p.getPrecio() + " euros | Stock: "
                    + p.getStock());
        }

        // comprobación de busqueda de producto existente
        if (!productos.isEmpty()) {

            Producto encontrado = dao.buscarPorId(
                    productos.getFirst().getIdProducto());

            out.println();
            out.println("Producto encontrado: "
                    + encontrado.getNombre());
        }

        // comprobación de busqueda de producto inexistente
        out.println("ID inexistente: " + dao.buscarPorId(-1L));
        
    }
    
}
