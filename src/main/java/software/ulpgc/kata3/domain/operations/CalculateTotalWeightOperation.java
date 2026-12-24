package software.ulpgc.kata3.domain.operations;

import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.model.PokemonWeightReport;

import java.util.List;

public class CalculateTotalWeightOperation implements Operation<PokemonWeightReport> {
    private final List<Pokemon> pokemonList;

    public CalculateTotalWeightOperation(List<Pokemon> pokemonList) {
        this.pokemonList = pokemonList;
    }

    @Override
    public PokemonWeightReport execute() {
        return new PokemonWeightReport(pokemonList.stream().map(Pokemon::name).toList(),
                pokemonList.stream().mapToInt(Pokemon::weight).sum());
    }
}
