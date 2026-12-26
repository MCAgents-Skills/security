package dev.example.keys;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

/** Calls the central server of the network. nginx ends TLS in front of it. */
public final class CentralClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final String url; // from config.yml, default https://central.example.com
    private final PrivateKey key; // Ed25519

    public CentralClient(String url, PrivateKey key) {
        this.url = url;
        this.key = key;
    }

    public HttpResponse<String> post(String path, String body) throws Exception {
        Signature signature = Signature.getInstance("Ed25519");
        signature.initSign(key);
        signature.update(body.getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + path))
                .header("X-Signature", Base64.getEncoder().encodeToString(signature.sign()))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
