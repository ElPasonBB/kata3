package software.ulpgc.kata3.domain.ports;

import software.ulpgc.kata3.domain.model.PokemonExperienceReport;

public interface SummarySerializer<T> {
    void serialize(T report);
}