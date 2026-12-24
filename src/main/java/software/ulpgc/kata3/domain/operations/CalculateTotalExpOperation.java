package software.ulpgc.kata3.domain.operations;

import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.model.PokemonExperienceReport;

import java.util.List;

public class CalculateTotalExpOperation implements Operation<PokemonExperienceReport> {
    private final List<Pokemon> pokemonList;

    public CalculateTotalExpOperation(List<Pokemon> pokemonList) {
        this.pokemonList = pokemonList;
    }

    @Override
    public PokemonExperienceReport execute() {
        return new PokemonExperienceReport(pokemonList.stream().map(Pokemon::name).toList(),
                pokemonList.stream().mapToInt(Pokemon::base_experience).sum());
    }
}
