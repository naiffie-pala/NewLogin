package me.naiffie.newlogin;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hachage à sens unique des mots de passe.
 * Le mot de passe en clair n'est JAMAIS stocké, ni même gardé en mémoire
 * plus longtemps que le temps de le hacher : impossible pour qui que ce
 * soit (admin inclus) de le retrouver à partir du fichier de données.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        // Coût 12 : bon compromis sécurité / performance pour un serveur MC.
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean matches(String plainPassword, String storedHash) {
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            // Hash corrompu / format invalide
            return false;
        }
    }
}