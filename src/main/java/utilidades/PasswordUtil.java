package utilidades;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class PasswordUtil {

    private static final int ITERACIONES = 600000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    // Devuelve "salt:hash" en Base64
    public static String cifrar(String password) {

        byte[] salt = new byte[LONGITUD_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = derivar(password, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Comprueba una contraseña en texto plano contra el valor guardado "salt:hash"
    public static boolean verificar(String password, String almacenado) {

        if (password == null || almacenado == null) {
            return false;
        }

        String[] partes = almacenado.split(":");
        if (partes.length != 2) {
            return false;
        }

        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);
            byte[] hashCalculado = derivar(password, salt);

            // Comparación en tiempo constante
            return MessageDigest.isEqual(hashEsperado, hashCalculado);

        } catch (IllegalArgumentException e) {
            return false; // Base64 inválido
        }
    }

    private static byte[] derivar(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(), salt, ITERACIONES, LONGITUD_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }
}