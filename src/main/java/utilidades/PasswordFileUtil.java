package utilidades;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda los hashes de las contraseñas en un fichero externo, fuera de la
 * base de datos y fuera de la carpeta de la aplicación web.
 *
 * Formato: una línea por usuario -> id_usuario:salt:hash
 *
 * Ruta del fichero (por orden de prioridad):
 *   1. propiedad de sistema  -Dcomponentespc.passwords=/ruta/passwords.txt
 *   2. variable de entorno   COMPONENTESPC_PASSWORDS
 *   3. por defecto           ~/.componentespc/passwords.txt
 */
public final class PasswordFileUtil {

    private static final Object CERROJO = new Object();

    private PasswordFileUtil() {
    }

    public static Path ruta() {
        String ruta = System.getProperty("componentespc.passwords");
        if (ruta == null || ruta.isBlank()) {
            ruta = System.getenv("COMPONENTESPC_PASSWORDS");
        }
        if (ruta == null || ruta.isBlank()) {
            return Paths.get(System.getProperty("user.home"), ".componentespc", "passwords.txt");
        }
        return Paths.get(ruta);
    }

    /** Guarda (o sustituye) el hash "salt:hash" del usuario. */
    public static void guardar(long idUsuario, String hash) {
        synchronized (CERROJO) {
            List<String> lineas = leerSin(idUsuario);
            lineas.add(idUsuario + ":" + hash);
            escribir(lineas);
        }
    }

    /** Devuelve el hash "salt:hash" del usuario o null si no existe. */
    public static String obtener(long idUsuario) {
        synchronized (CERROJO) {
            String prefijo = idUsuario + ":";
            for (String linea : leerTodas()) {
                if (linea.startsWith(prefijo)) {
                    return linea.substring(prefijo.length());
                }
            }
            return null;
        }
    }

    /** Borra el hash del usuario (si existe). */
    public static void eliminar(long idUsuario) {
        synchronized (CERROJO) {
            escribir(leerSin(idUsuario));
        }
    }

    private static List<String> leerSin(long idUsuario) {
        String prefijo = idUsuario + ":";
        List<String> resultado = new ArrayList<>();
        for (String linea : leerTodas()) {
            if (!linea.startsWith(prefijo)) {
                resultado.add(linea);
            }
        }
        return resultado;
    }

    private static List<String> leerTodas() {
        Path fichero = ruta();
        try {
            if (!Files.exists(fichero)) {
                return new ArrayList<>();
            }
            List<String> lineas = new ArrayList<>();
            for (String linea : Files.readAllLines(fichero, StandardCharsets.UTF_8)) {
                if (!linea.isBlank()) {
                    lineas.add(linea);
                }
            }
            return lineas;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el fichero de contraseñas", e);
        }
    }

    /** Escritura atómica: se escribe un temporal y se renombra, así nunca queda a medias. */
    private static void escribir(List<String> lineas) {
        Path fichero = ruta().toAbsolutePath();
        try {
            Path carpeta = fichero.getParent();
            Files.createDirectories(carpeta);

            Path temporal = Files.createTempFile(carpeta, "passwords", ".tmp");
            try {
                Files.write(temporal, lineas, StandardCharsets.UTF_8);
                soloPropietario(temporal);
                try {
                    Files.move(temporal, fichero,
                            StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporal, fichero, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporal);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir el fichero de contraseñas", e);
        }
    }

    /** En Linux/Mac, solo el propietario puede leerlo (600). En Windows se ignora. */
    private static void soloPropietario(Path fichero) {
        try {
            Files.setPosixFilePermissions(fichero, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException | IOException e) {
            // Sistema de ficheros sin permisos POSIX: no pasa nada
        }
    }
}