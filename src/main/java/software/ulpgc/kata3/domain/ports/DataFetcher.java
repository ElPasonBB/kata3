package software.ulpgc.kata3.domain.ports;

public interface DataFetcher {
    <T> T fetchResponse (String url, Class<T> tClass, int timeoutSeconds);
}
