package server.utils;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password , String salt){
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String salted = password + salt ;
            byte[] hash = digest.digest(salted.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Hashing error" , e);
        }
    }

}
