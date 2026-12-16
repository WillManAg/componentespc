package seguridad;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter(filterName = "AdminFilter", urlPatterns = {
    "/admin/*"
})
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        UsuarioSesion usuario = SesionUtil.getUsuario(request);

        if (usuario == null) {
            SesionUtil.redirigirALogin(request, response);
            return;
        }

        if (!usuario.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permisos para acceder a esta zona");
            return;
        }

        chain.doFilter(request, response);
    }
}