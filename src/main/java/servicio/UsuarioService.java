package servicio;

import UsuarioDAO.UsuarioDAO;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import modelo.Usuario;
import org.hibernate.exception.ConstraintViolationException;
import seguridad.SesionUtil;

public class UsuarioService {

    private static final Pattern PATRON_USUARIO = Pattern.compile("^[A-Za-z0-9_.-]{3,50}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9+()\\-\\s]{6,25}$");

    private static final int PASSWORD_MIN = 8;
    private static final int PASSWORD_MAX = 128;

    private final UsuarioDAO dao;

    public UsuarioService() {
        this(new UsuarioDAO());
    }

    public UsuarioService(UsuarioDAO dao) {
        this.dao = dao;
    }

    /** Valida y registra al usuario con rol CLIENTE (el rol nunca viene del formulario). */
    public Usuario registrar(String nomUsuario, String correo, String nombre,
            String apellidos, String direccion, String telefono,
            String password, String confirmacion) throws ValidacionException {

        nomUsuario = limpiar(nomUsuario);
        correo = limpiar(correo).toLowerCase(Locale.ROOT);
        nombre = limpiar(nombre);
        apellidos = limpiar(apellidos);
        direccion = limpiar(direccion);
        telefono = limpiar(telefono);
        password = password == null ? "" : password;
        confirmacion = confirmacion == null ? "" : confirmacion;

        Map<String, String> errores = new LinkedHashMap<>();

        if (!PATRON_USUARIO.matcher(nomUsuario).matches()) {
            errores.put("nomUsuario", "Entre 3 y 50 caracteres: letras, números, punto, guion y guion bajo.");
        }
        if (correo.length() > 254 || !PATRON_CORREO.matcher(correo).matches()) {
            errores.put("correo", "Introduce un correo válido (máximo 254 caracteres).");
        }
        if (nombre.isEmpty() || nombre.length() > 80) {
            errores.put("nombre", "El nombre es obligatorio (máximo 80 caracteres).");
        }
        if (apellidos.isEmpty() || apellidos.length() > 120) {
            errores.put("apellidos", "Los apellidos son obligatorios (máximo 120 caracteres).");
        }
        if (direccion.isEmpty() || direccion.length() > 255) {
            errores.put("dirUsuario", "La dirección es obligatoria (máximo 255 caracteres).");
        }
        if (!telefono.isEmpty() && !PATRON_TELEFONO.matcher(telefono).matches()) {
            errores.put("telefono", "Teléfono no válido (6-25 caracteres: números, +, ( ), espacios y guiones).");
        }
        if (password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX
                || !password.chars().anyMatch(Character::isLetter)
                || !password.chars().anyMatch(Character::isDigit)) {
            errores.put("password", "Entre " + PASSWORD_MIN + " y " + PASSWORD_MAX
                    + " caracteres, con al menos una letra y un número.");
        } else if (!password.equals(confirmacion)) {
            errores.put("confirmacion", "Las contraseñas no coinciden.");
        }

        if (!errores.containsKey("nomUsuario") && dao.buscarPorUsuario(nomUsuario) != null) {
            errores.put("nomUsuario", "Ese nombre de usuario ya está en uso.");
        }
        if (!errores.containsKey("correo") && dao.buscarPorCorreo(correo) != null) {
            errores.put("correo", "Ya existe una cuenta con ese correo.");
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        Usuario usuario = new Usuario();
        usuario.setNomUsuario(nomUsuario);
        usuario.setCorreo(correo);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setDirUsuario(direccion);
        usuario.setTelefono(telefono.isEmpty() ? null : telefono);
        usuario.setPassword(password);          // texto plano: el DAO lo cifra
        usuario.setRol(SesionUtil.ROL_CLIENTE);

        try {
            dao.guardar(usuario);
        } catch (ConstraintViolationException e) {
            Map<String, String> duplicado = new LinkedHashMap<>();
            duplicado.put("nomUsuario", "El usuario o el correo ya están registrados.");
            throw new ValidacionException(duplicado);
        }

        return usuario;
    }

    /** Devuelve el Usuario si las credenciales son correctas; null si no. */
    public Usuario autenticar(String nomUsuario, String password) {
        nomUsuario = limpiar(nomUsuario);
        if (nomUsuario.isEmpty() || password == null || password.isEmpty()
                || nomUsuario.length() > 50 || password.length() > PASSWORD_MAX) {
            return null;
        }
        return dao.autenticar(nomUsuario, password);
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}