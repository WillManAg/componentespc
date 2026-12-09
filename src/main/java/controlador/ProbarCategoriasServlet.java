package controlador;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author william.marin
 */

import dao.CategoriaDAO;
import modelo.Categoria;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/probarCategorias")
public class ProbarCategoriasServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain;charset=UTF-8");

        CategoriaDAO dao = new CategoriaDAO();
        List<Categoria> categorias = dao.listarTodas();

        PrintWriter out = response.getWriter();

        out.println("Total de categorias: " + categorias.size());
        out.println();

        for (Categoria categoria : categorias) {
            out.println(categoria.getIdCategoria()
                    + " - " + categoria.getNombre());
        }

        // Para comprobar que funciona la busqueda por id
        if (!categorias.isEmpty()) {
            Categoria encontrada = dao.buscarPorId(
                    categorias.getFirst().getIdCategoria());

            out.println();
            out.println("Categoria encontrada: "
                    + encontrada.getNombre());
        }

        out.println("ID inexistente: " + dao.buscarPorId(-1L));
    }
}
