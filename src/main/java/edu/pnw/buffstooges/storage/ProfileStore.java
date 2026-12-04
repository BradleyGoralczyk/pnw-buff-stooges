package edu.pnw.buffstooges.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import edu.pnw.buffstooges.model.Profile;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** Stores each profile and all of its owned data in one local JSON file. */
public class ProfileStore {
    private final Path directory;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public ProfileStore() {
        this(defaultDirectory());
    }

    public ProfileStore(Path directory) {
        this.directory = directory;
    }

    public List<Profile> loadAll() throws IOException {
        Files.createDirectories(directory);
        List<Profile> profiles = new ArrayList<>();
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString())).toList()) {
                Integer dataVersion = readDataVersion(file);
                if (dataVersion == null || dataVersion != Profile.CURRENT_STORAGE_VERSION) {
                    continue;
                }
                Profile profile = mapper.readValue(file.toFile(), Profile.class);
                if (profile.getId() == null) {
                    throw new IOException("Profile file is missing its identifier: " + file.getFileName());
                }
                profiles.add(profile);
            }
        }
        return profiles;
    }

    private Integer readDataVersion(Path file) throws IOException {
        try (JsonParser parser = mapper.getFactory().createParser(file.toFile())) {
            if (parser.nextToken() != JsonToken.START_OBJECT) {
                throw new IOException("Profile file is not a JSON object: " + file.getFileName());
            }
            while (parser.nextToken() != JsonToken.END_OBJECT) {
                String fieldName = parser.currentName();
                JsonToken valueToken = parser.nextToken();
                if (valueToken == null) {
                    break;
                }
                if ("dataVersion".equals(fieldName)) {
                    return valueToken == JsonToken.VALUE_NUMBER_INT ? parser.getIntValue() : null;
                }
                parser.skipChildren();
            }
            return null;
        }
    }

    public void save(Profile profile) throws IOException {
        Files.createDirectories(directory);
        Path destination = fileFor(profile.getId());
        Path temporary = Files.createTempFile(directory, profile.getId().toString(), ".tmp");
        try {
            mapper.writeValue(temporary.toFile(), profile);
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public void delete(Profile profile) throws IOException {
        Files.deleteIfExists(fileFor(profile.getId()));
    }

    public void exportProfile(Profile profile, Path destination) throws IOException {
        if (profile == null) {
            throw new IllegalArgumentException("A profile is required.");
        }
        destination = destination.toAbsolutePath();
        Path parent = destination.toAbsolutePath().getParent();
        if (parent == null) {
            throw new IOException("The export destination does not have a parent folder.");
        }
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "profile-export-", ".tmp");
        try {
            mapper.writeValue(temporary.toFile(), profile);
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public Profile importProfile(Path source) throws IOException {
        Integer dataVersion = readDataVersion(source);
        if (dataVersion == null || dataVersion != Profile.CURRENT_STORAGE_VERSION) {
            throw new IOException("This profile file uses an unsupported or missing data format.");
        }
        Profile imported = mapper.readValue(source.toFile(), Profile.class);
        if (imported.getId() == null) {
            throw new IOException("Profile file is missing its identifier.");
        }
        if (imported.getName() == null || imported.getName().isBlank()) {
            throw new IOException("Profile file is missing a name.");
        }
        if (imported.getSex() == null) {
            throw new IOException("Profile file is missing its sex.");
        }
        if (imported.getPreferredUnits() == null) {
            throw new IOException("Profile file is missing its unit preference.");
        }
        if (!Double.isFinite(imported.getHeightCentimeters()) || imported.getHeightCentimeters() <= 0) {
            throw new IOException("Profile file has an invalid height.");
        }
        if (!Double.isFinite(imported.getWeightKilograms()) || imported.getWeightKilograms() <= 0) {
            throw new IOException("Profile file has an invalid weight.");
        }
        imported.setId(UUID.randomUUID());
        save(imported);
        return imported;
    }

    private Path fileFor(UUID id) {
        return directory.resolve(id + ".json");
    }

    private static Path defaultDirectory() {
        String appData = System.getenv("APPDATA");
        Path base = appData == null || appData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".buff-stooges")
                : Path.of(appData, "BuffStooges");
        return base.resolve("profiles");
    }
}
