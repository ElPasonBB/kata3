package software.ulpgc.kata3;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.kata3.domain.model.Pokemon;
import software.ulpgc.kata3.domain.model.PokemonHeightReport;
import software.ulpgc.kata3.domain.operations.CalculateTotalHeightOperation;
import software.ulpgc.kata3.domain.operations.Operation;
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
            try {
                PokemonStorer store = new PokemonApiStorer("https://pokeapi.co/api/v2/pokemon?limit=20", 20, dataFetcher);
                List<Pokemon> pokemonList = store.load();
                SummarySerializer<PokemonHeightReport> serializer = new JsonSummarySerializer<>(gson, Path.of("data", "summary.json"));
                Operation<PokemonHeightReport> operation = new CalculateTotalHeightOperation(pokemonList);
                serializer.serialize(operation.execute());
            } catch (RuntimeException e) {
                System.out.println("Error al intentar recuperar los datos de la URL: " + e.getMessage());
            }
        }
    }
}
