package controlador;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import seguridad.SesionUtil;
import servicio.UsuarioService;
import servicio.ValidacionException;

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/registro.jsp";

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

        try {
            usuarioService.registrar(
                    request.getParameter("nomUsuario"),
                    request.getParameter("correo"),
                    request.getParameter("nombre"),
                    request.getParameter("apellidos"),
                    request.getParameter("dirUsuario"),
                    request.getParameter("telefono"),
                    request.getParameter("password"),
                    request.getParameter("confirmacion"));

            response.sendRedirect(request.getContextPath() + "/login?registrado=1");

        } catch (ValidacionException e) {
            request.setAttribute("errores", e.getErrores());
            for (String campo : new String[]{"nomUsuario", "correo", "nombre",
                "apellidos", "dirUsuario", "telefono"}) {
                request.setAttribute("v_" + campo, request.getParameter(campo));
            }
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.getRequestDispatcher(VISTA).forward(request, response);

        } catch (RuntimeException e) {
            getServletContext().log("Error al registrar un usuario", e);
            request.setAttribute("errorGeneral",
                    "No se pudo completar el registro. Inténtalo de nuevo más tarde.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.getRequestDispatcher(VISTA).forward(request, response);
        }
    }
}