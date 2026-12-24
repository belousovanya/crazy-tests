package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataGenerator {
    private final List<String> logins = new ArrayList<>();
    private final List<String> rows = new ArrayList<>();
    private boolean empty;

    public DataGenerator(String header) {
        rows.add(header);
    }

    public void addLogin(String login) {
        logins.add(login);
    }

    public void addRow(String login, String value) {
        rows.add(login + "," + value);
    }

    public void useEmptyFiles() {
        empty = true;
    }

    public void write(Path directory, String csvFile, String jsonFile, String json) {
        try {
            Files.write(directory.resolve("users.txt"), empty ? List.<String>of() : logins);
            Files.write(directory.resolve(csvFile), empty ? List.<String>of() : rows);
            Files.writeString(directory.resolve(jsonFile), empty ? "" : json);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
