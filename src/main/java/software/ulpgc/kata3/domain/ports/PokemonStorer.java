package software.ulpgc.kata3.domain.ports;

import software.ulpgc.kata3.domain.model.Pokemon;

import java.util.List;

public interface PokemonStorer {
    List<Pokemon> load();
}
