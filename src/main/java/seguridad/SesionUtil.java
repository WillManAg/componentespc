package seguridad;

import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Usuario;

public final class SesionUtil {

    public static final String ATRIBUTO_USUARIO = "usuarioSesion";
    public static final String ATRIBUTO_DESTINO = "destinoTrasLogin";

    public static final String ROL_ADMIN = "ADMINISTRADOR";
    public static final String ROL_CLIENTE = "CLIENTE";

    private SesionUtil() {
    }

    /** Devuelve el usuario logueado o null. No crea sesión si no existe. */
    public static UsuarioSesion getUsuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(ATRIBUTO_USUARIO);
        return (valor instanceof UsuarioSesion) ? (UsuarioSesion) valor : null;
    }

    /**
     * Inicia sesión. Cambia el id de sesión (evita "session fixation")
     * conservando lo que hubiera en ella (p. ej. el carrito).
     * Devuelve la página a la que volver tras el login, o null.
     */
    public static String iniciarSesion(HttpServletRequest request, Usuario usuario) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            sesion = request.getSession(true);
        } else {
            request.changeSessionId();
        }

        String destino = (String) sesion.getAttribute(ATRIBUTO_DESTINO);
        sesion.removeAttribute(ATRIBUTO_DESTINO);

      sesion.setAttribute(ATRIBUTO_USUARIO, new UsuarioSesion(
                usuario.getIdUsuario(),
                usuario.getNomUsuario(),
                usuario.getNombre(),
                usuario.getRol()));

        sesion.setAttribute("idUsuario", usuario.getIdUsuario());
        sesion.setAttribute("rol", usuario.getRol());
        sesion.setAttribute("csrf.Token", java.util.UUID.randomUUID().toString());

        return esRutaInternaSegura(destino) ? destino : null;
    }

    public static void cerrarSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

   
    public static void redirigirALogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String ruta = request.getRequestURI().substring(request.getContextPath().length());
            if (request.getQueryString() != null) {
                ruta += "?" + request.getQueryString();
            }
            request.getSession(true).setAttribute(ATRIBUTO_DESTINO, ruta);
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }

    /** Solo rutas internas ("/algo") */
    private static boolean esRutaInternaSegura(String ruta) {
        return ruta != null
                && ruta.startsWith("/")
                && !ruta.startsWith("//")
                && !ruta.startsWith("/\\")
                && ruta.indexOf('\r') < 0
                && ruta.indexOf('\n') < 0;
    }
}