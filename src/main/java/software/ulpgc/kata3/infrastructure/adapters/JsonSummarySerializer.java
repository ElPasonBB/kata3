package software.ulpgc.kata3.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.kata3.domain.model.PokemonExperienceReport;
import software.ulpgc.kata3.domain.ports.SummarySerializer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonSummarySerializer<T> implements SummarySerializer<T> {
    private final Gson gson;
    private final Path path;

    public JsonSummarySerializer(Gson gson, Path path) {
        this.gson = gson;
        this.path = path;
    }

    @Override
    public void serialize(T report) {
        String json = gson.toJson(report);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir en el fichero " + path, e);
        }
    }
}
