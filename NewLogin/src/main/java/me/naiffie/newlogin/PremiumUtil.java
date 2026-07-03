package me.naiffie.newlogin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Interroge l'API Mojang pour savoir si un pseudo correspond à un compte
 * premium, et récupère la texture de skin associée.
 *
 * Appels réseau bloquants : à utiliser uniquement depuis un contexte déjà
 * asynchrone (AsyncPlayerPreLoginEvent).
 */
public final class PremiumUtil {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private PremiumUtil() {
    }

    public record PremiumProfile(String uuid, String skinValue, String skinSignature) {
    }

    public static Optional<PremiumProfile> lookup(String username, Logger logger) {
        try {
            String uuid = fetchUuid(username, logger);
            if (uuid == null) {
                return Optional.empty();
            }
            return fetchProfile(uuid, logger);
        } catch (Exception e) {
            logger.log(Level.WARNING, "Erreur lors de la vérification premium de '" + username + "'", e);
            return Optional.empty();
        }
    }

    private static String fetchUuid(String username, Logger logger) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.mojang.com/users/profiles/minecraft/" + username))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() == 204 || response.statusCode() == 404) {
            return null; // pas de compte premium avec ce pseudo -> crack
        }
        if (response.statusCode() != 200) {
            logger.warning("Réponse inattendue de l'API Mojang (uuid) : " + response.statusCode());
            return null;
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        return json.has("id") ? json.get("id").getAsString() : null;
    }

    private static Optional<PremiumProfile> fetchProfile(String uuid, Logger logger) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            logger.warning("Réponse inattendue de l'API Mojang (profile) : " + response.statusCode());
            return Optional.of(new PremiumProfile(uuid, null, null));
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray properties = json.getAsJsonArray("properties");
        if (properties == null) {
            return Optional.of(new PremiumProfile(uuid, null, null));
        }

        for (var element : properties) {
            JsonObject prop = element.getAsJsonObject();
            if ("textures".equals(prop.get("name").getAsString())) {
                String value = prop.get("value").getAsString();
                String signature = prop.has("signature") ? prop.get("signature").getAsString() : null;
                return Optional.of(new PremiumProfile(uuid, value, signature));
            }
        }

        return Optional.of(new PremiumProfile(uuid, null, null));
    }
}