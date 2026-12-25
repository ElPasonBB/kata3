package software.ulpgc.kata3.domain.ports;

public interface SummarySerializer<T> {
    void serialize(T report);
}
