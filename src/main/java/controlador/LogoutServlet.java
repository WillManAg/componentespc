package controlador;

import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import seguridad.SesionUtil;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        HttpSession sesion = request.getSession(false);

        if (sesion == null || SesionUtil.getUsuario(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Valida el token de seguridad
        Object token = sesion.getAttribute("csrfToken");

        if (!(token instanceof String csrf)
                || csrf.isBlank()
                || !csrf.equals(request.getParameter("csrfToken"))) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        SesionUtil.cerrarSesion(request);

        response.sendRedirect(
                request.getContextPath() + "/login?salida=1");
    }
}