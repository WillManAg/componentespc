package controlador;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import seguridad.SesionUtil;
import servicio.UsuarioService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/login.jsp";

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SesionUtil.getUsuario(request) != null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nomUsuario = request.getParameter("nomUsuario");
        String password = request.getParameter("password");

        try {
            Usuario usuario = usuarioService.autenticar(nomUsuario, password);

            if (usuario == null) {
                request.setAttribute("error", "Usuario o contraseña incorrectos.");
                request.setAttribute("v_nomUsuario", nomUsuario);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                request.getRequestDispatcher(VISTA).forward(request, response);
                return;
            }

            String destino = SesionUtil.iniciarSesion(request, usuario);
            response.sendRedirect(request.getContextPath() + (destino != null ? destino : "/"));

        } catch (RuntimeException e) {
            getServletContext().log("Error al iniciar sesión", e);
            request.setAttribute("error", "No se pudo iniciar sesión. Inténtalo de nuevo más tarde.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.getRequestDispatcher(VISTA).forward(request, response);
        }
    }
}