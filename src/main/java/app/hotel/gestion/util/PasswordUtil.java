package app.hotel.gestion.util;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
// Clase para cifrar y descifrar las contrasenhas
// de la base de datos mediante SHA-256
public class PasswordUtil {
    private static final String algoritmoCifrado = "SHA-256";
    // Metodo para hashear las contraseñas
    public static String hashear(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance(algoritmoCifrado);
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        }
        catch (NoSuchAlgorithmException e){
            System.err.println("El algoritmo " + algoritmoCifrado + "no existe o no se reconoce");
        }
        return null;
    }
    // Metodo para comparar la contraseña insertada con la de la base de datos
    public static boolean verificar(String password, String hashAlmacenado) {
        return hashear(password).equals(hashAlmacenado);
    }
}