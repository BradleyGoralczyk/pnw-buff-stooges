package edu.pnw.buffstooges.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import edu.pnw.buffstooges.model.Exercise;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Stores exercises shared by all profiles in the application data directory. */
public class GlobalExerciseStore {
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public GlobalExerciseStore() {
        String appData = System.getenv("APPDATA");
        Path base = appData == null || appData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".buff-stooges")
                : Path.of(appData, "BuffStooges");
        this.file = base.resolve("custom-exercises.json");
    }

    public GlobalExerciseStore(Path file) { this.file = file; }

    public List<Exercise> load() throws IOException {
        if (!Files.exists(file)) return List.of();
        return mapper.readValue(file.toFile(), new TypeReference<>() { });
    }

    public void add(Exercise exercise) throws IOException {
        List<Exercise> exercises = new ArrayList<>(load());
        exercises.add(exercise);
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "exercises-", ".tmp");
        try {
            mapper.writeValue(temporary.toFile(), exercises);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
