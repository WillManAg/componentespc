package seguridad;

import java.io.Serializable;

public class UsuarioSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idUsuario;
    private final String nomUsuario;
    private final String nombre;
    private final String rol;

    public UsuarioSesion(Long idUsuario, String nomUsuario, String nombre, String rol) {
        this.idUsuario = idUsuario;
        this.nomUsuario = nomUsuario;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long getIdUsuario() { return idUsuario; }
    public String getNomUsuario() { return nomUsuario; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }

    public boolean isAdmin() {
        return SesionUtil.ROL_ADMIN.equals(rol);
    }
}
