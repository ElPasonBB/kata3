package software.ulpgc.kata3.infrastructure.adapters;

import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.ports.DataFetcher;
import software.ulpgc.kata3.domain.ports.PokemonStorer;
import software.ulpgc.kata3.infrastructure.adapters.dtos.PokemonListResponseDto;

import java.util.List;

public class PokemonApiStorer implements PokemonStorer {
    private final String url;
    private final int requestTimeout;
    private final DataFetcher dataFetcher;

    public PokemonApiStorer(String url, int requestTimeout, DataFetcher dataFetcher) {
        this.url = url;
        this.requestTimeout = requestTimeout;
        this.dataFetcher = dataFetcher;
    }

    @Override
    public List<Pokemon> load() {
        PokemonListResponseDto data = dataFetcher.fetchResponse(url, PokemonListResponseDto.class, requestTimeout);
        return data.results().stream()
                .map(p -> dataFetcher.fetchResponse(p.url(), Pokemon.class, requestTimeout))
                .toList();
    }
}
