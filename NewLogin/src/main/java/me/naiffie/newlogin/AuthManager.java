package me.naiffie.newlogin;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Garde en mémoire les joueurs authentifiés, ainsi que l'heure de leur
 * dernière déconnexion pour permettre une réauthentification automatique
 * s'ils reviennent avant la fin du délai configuré.
 */
public final class AuthManager {

    private final Set<UUID> authenticated = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastAuthQuitAt = new ConcurrentHashMap<>();

    public boolean isAuthenticated(UUID uuid) {
        return authenticated.contains(uuid);
    }

    public void setAuthenticated(UUID uuid) {
        authenticated.add(uuid);
        lastAuthQuitAt.remove(uuid);
    }

    /**
     * À appeler à la connexion. Si le joueur était authentifié et s'est
     * déconnecté il y a moins de {@code timeoutSeconds}, il est
     * réauthentifié automatiquement.
     *
     * @return true si le joueur a été réauthentifié automatiquement.
     */
    public boolean tryResumeSession(UUID uuid, long timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            lastAuthQuitAt.remove(uuid);
            return false;
        }

        Long quitAt = lastAuthQuitAt.remove(uuid);
        if (quitAt == null) {
            return false;
        }

        boolean withinTimeout = (System.currentTimeMillis() - quitAt) <= timeoutSeconds * 1000L;
        if (withinTimeout) {
            authenticated.add(uuid);
        }
        return withinTimeout;
    }

    public void forceUnauthenticate(UUID uuid) {
        authenticated.remove(uuid);
        lastAuthQuitAt.remove(uuid);
    }

    public void handleQuit(UUID uuid) {
        if (authenticated.remove(uuid)) {
            lastAuthQuitAt.put(uuid, System.currentTimeMillis());
        }
    }
}