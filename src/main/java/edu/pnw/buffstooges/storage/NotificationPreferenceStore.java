package edu.pnw.buffstooges.storage;

import edu.pnw.buffstooges.model.NotificationPreference;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Persists notification choices separately so profile JSON remains at its existing version. */
public final class NotificationPreferenceStore {
    private final Path directory;

    public NotificationPreferenceStore(Path profileDirectory) {
        this.directory = profileDirectory.resolve("notification-preferences");
    }

    public NotificationPreference load(UUID profileId) throws IOException {
        Path file = fileFor(profileId);
        if (!Files.exists(file)) return NotificationPreference.DESKTOP;
        try {
            return NotificationPreference.valueOf(Files.readString(file).trim());
        } catch (IllegalArgumentException exception) {
            return NotificationPreference.DESKTOP;
        }
    }

    public void save(UUID profileId, NotificationPreference preference) throws IOException {
        Files.createDirectories(directory);
        Path destination = fileFor(profileId);
        Path temporary = Files.createTempFile(directory, profileId.toString(), ".tmp");
        try {
            Files.writeString(temporary, preference.name());
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public void delete(UUID profileId) throws IOException {
        Files.deleteIfExists(fileFor(profileId));
    }

    private Path fileFor(UUID profileId) {
        return directory.resolve(profileId + ".txt");
    }
}
