package me.naiffie.newlogin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Retient, le temps d'une session, quels joueurs ont été identifiés
 * comme premium lors de leur pré-connexion.
 */
public final class PremiumRegistry {

    private final Set<UUID> premiumPlayers = ConcurrentHashMap.newKeySet();

    public void markPremium(UUID uuid) {
        premiumPlayers.add(uuid);
    }

    public void clear(UUID uuid) {
        premiumPlayers.remove(uuid);
    }

    public boolean isPremium(UUID uuid) {
        return premiumPlayers.contains(uuid);
    }
}