package servicio;

import java.util.Collections;
import java.util.Map;

public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    private final Map<String, String> errores;

    public ValidacionException(Map<String, String> errores) {
        super("Datos de registro no válidos: " + errores);
        this.errores = Collections.unmodifiableMap(errores);
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}