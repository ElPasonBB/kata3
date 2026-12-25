package software.ulpgc.kata3.domain.operations;

import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.model.PokemonHeightReport;

import java.util.List;

public class CalculateTotalHeightOperation implements Operation<PokemonHeightReport> {
    private final List<Pokemon> pokemonList;

    public CalculateTotalHeightOperation(List<Pokemon> pokemonList) {
        this.pokemonList = pokemonList;
    }

    @Override
    public PokemonHeightReport execute() {
        return new PokemonHeightReport(pokemonList.stream().map(Pokemon::name).toList(),
                pokemonList.stream().mapToInt(Pokemon::height).sum());
    }
}
