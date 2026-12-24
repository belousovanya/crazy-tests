import com.google.gson.Gson;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TestScenario {
    private final Path directory;
    private final List<String> users = new ArrayList<>();
    private final List<String> rows = new ArrayList<>(List.of("login,email"));
    private boolean emptyFiles;
    private int exitCode;
    private String output;
    private List<String> lines;
    private final Map<String, String> names = new HashMap<>();
    private String csvPath = "users.csv";

    TestScenario(Path directory) {
        this.directory = directory;
    }

    TestScenario given() {
        return this;
    }

    TestScenario withLogin(String login) {
        users.add(login);
        return this;
    }

    TestScenario withEmptyFiles() {
        emptyFiles = true;
        return this;
    }

    TestScenario withName(String login, String name) {
        names.put(login, name);
        return this;
    }

    TestScenario withEmail(String login, String email) {
        rows.add(login + "," + email);
        return this;
    }

    TestScenario withCsvPath(String path) {
        csvPath = path;
        return this;
    }

    TestScenario when() {
        return this;
    }

    TestScenario executeScript() {
        try {
            String json = new Gson().toJson(names);
            Files.write(directory.resolve("users.txt"), emptyFiles ? List.<String>of() : users);
            Files.write(directory.resolve("users.csv"), emptyFiles ? List.<String>of() : rows);
            Files.writeString(directory.resolve("users.json"), emptyFiles ? "" : json);

            String script = Path.of("merge_users.sh").toAbsolutePath().toString();
            Process process = new ProcessBuilder("bash", script, "users.txt", "users.json", csvPath)
                    .directory(directory.toFile())
                    .redirectErrorStream(true)
                    .start();
            output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            exitCode = process.waitFor();
            Path result = directory.resolve("full_users.csv");
            if (Files.exists(result)) {
                lines = Files.readAllLines(result);
            }
            return this;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    TestScenario then() {
        return this;
    }

    private List<String> records() {
        assertEquals(0, exitCode, output);
        assertNotNull(lines, "Нет файла full_users.csv");
        assertFalse(lines.isEmpty(), "Нет заголовка");
        assertEquals("login,name,email", lines.getFirst());
        return lines.subList(1, lines.size());
    }

    TestScenario containsUser(String login, String name, String email) {
        assertTrue(records().contains(login + "," + name + "," + email), "Ожидали " + login + ", получили " + lines);
        return this;
    }

    TestScenario doesNotContainUser(String login) {
        assertTrue(records().stream().noneMatch(row -> row.startsWith(login + ",")), lines.toString());
        return this;
    }

    TestScenario hasUserCount(int expected) {
        assertEquals(expected, records().size(), lines.toString());
        return this;
    }

    TestScenario containsError(String message) {
        assertNotEquals(0, exitCode, output);
        assertTrue(output.contains(message), output);
        return this;
    }

    TestScenario containsWarning(String message) {
        assertTrue(output.contains(message), output);
        return this;
    }
}
