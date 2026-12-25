package software.ulpgc.kata3.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import software.ulpgc.kata3.domain.ports.DataFetcher;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

public class HttpDataFetcher implements DataFetcher {
    private static final int HTTP_OK = 200;
    private final HttpClient client;
    private final Gson gson;

    public HttpDataFetcher(HttpClient client, Gson gson) {
        this.client = client;
        this.gson = gson;
    }

    @Override
    public <T> T fetchResponse(String url, Class<T> tClass, int timeoutSeconds) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Error al abrir la uRL " + url);
        }

        Duration timeout = Duration.ofSeconds(timeoutSeconds);
        HttpRequest request = HttpRequest.newBuilder().uri(uri).timeout(timeout).GET().build();
        HttpResponse<String> response;
        T data;
        try {
            response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != HTTP_OK) {
                throw new RuntimeException("Error al realizar la solicitud HTTP: " + response.statusCode());
            }
            data = this.gson.fromJson(response.body(), tClass);
        } catch (HttpTimeoutException e) {
            throw new RuntimeException("Tiempo de espera agotado para la URL " + url, e);
        } catch (JsonSyntaxException e ) {
            throw new RuntimeException("JSON no válido en la URL " + url, e);
        } catch (InterruptedException e) {
            throw new RuntimeException("Petición HTTP a " + url + " interrumpida", e);
        } catch (ConnectException e) {
            throw new RuntimeException("Error de conexión a la URL " + url, e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return data;
    }
}
