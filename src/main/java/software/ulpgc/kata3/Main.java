package software.ulpgc.kata3;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.model.PokemonExperienceReport;
import software.ulpgc.kata3.domain.operations.CalculateTotalExpOperation;
import software.ulpgc.kata3.domain.ports.DataFetcher;
import software.ulpgc.kata3.domain.ports.PokemonStorer;
import software.ulpgc.kata3.domain.ports.SummarySerializer;
import software.ulpgc.kata3.infrastructure.adapters.PokemonApiStorer;
import software.ulpgc.kata3.infrastructure.adapters.HttpDataFetcher;
import software.ulpgc.kata3.infrastructure.adapters.JsonSummarySerializer;

import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build()) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            DataFetcher dataFetcher = new HttpDataFetcher(client, gson);
            PokemonStorer store = new PokemonApiStorer("https://pokeapi.co/api/v2/pokemon?limit=20", 20, dataFetcher);
            List<Pokemon> pokemonList = store.load();
            SummarySerializer<PokemonExperienceReport> serializer = new JsonSummarySerializer<>(gson, Path.of("data", "summary.json"));
            CalculateTotalExpOperation CalculateTotalExpOperation = new CalculateTotalExpOperation(pokemonList);
            serializer.serialize(CalculateTotalExpOperation.execute());
        }
    }
}
