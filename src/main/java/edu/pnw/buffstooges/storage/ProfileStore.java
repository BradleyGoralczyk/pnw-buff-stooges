package edu.pnw.buffstooges.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import edu.pnw.buffstooges.model.MeasurementConverter;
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
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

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
                Profile profile = mapper.readValue(file.toFile(), Profile.class);
                if (profile.getId() == null) {
                    throw new IOException("Profile file is missing its identifier: " + file.getFileName());
                }
                migrateIfNeeded(profile, file);
                profiles.add(profile);
            }
        }
        return profiles;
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

    private Path fileFor(UUID id) {
        return directory.resolve(id + ".json");
    }

    private void migrateIfNeeded(Profile profile, Path file) throws IOException {
        if (profile.getDataVersion() == Profile.CURRENT_STORAGE_VERSION) return;
        if (profile.getDataVersion() != 1) {
            throw new IOException("Unsupported profile data version in " + file.getFileName());
        }
        try {
            if (profile.getPreferredUnits() == Profile.UnitPreference.IMPERIAL) {
                profile.setHeightCentimeters(MeasurementConverter.convertHeight(profile.getHeightCentimeters(),
                        Profile.UnitPreference.IMPERIAL, Profile.UnitPreference.METRIC));
                profile.setWeightKilograms(MeasurementConverter.convertWeight(profile.getWeightKilograms(),
                        Profile.UnitPreference.IMPERIAL, Profile.UnitPreference.METRIC));
            } else if (profile.getPreferredUnits() != Profile.UnitPreference.METRIC) {
                throw new IllegalArgumentException("Profile unit preference is missing.");
            }
            profile.setDataVersion(Profile.CURRENT_STORAGE_VERSION);
            save(profile);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Could not migrate profile " + file.getFileName() + ": "
                    + exception.getMessage(), exception);
        }
    }

    private static Path defaultDirectory() {
        String appData = System.getenv("APPDATA");
        Path base = appData == null || appData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".buff-stooges")
                : Path.of(appData, "BuffStooges");
        return base.resolve("profiles");
    }
}
