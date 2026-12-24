import com.google.gson.Gson;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestScenario {
    private final Path directory;
    private final List<String> users = new ArrayList<>();
    private final List<String> rows = new ArrayList<>(List.of("login,last_login"));
    private boolean emptyFiles;
    private int exitCode;
    private String output;
    private List<String> lines;
    private final List<String> banned = new ArrayList<>();
    private String bannedJson;
    private String usersPath = "users.txt";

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

    TestScenario withBannedUser(String login) {
        banned.add(login);
        return this;
    }

    TestScenario withBannedJson(String json) {
        bannedJson = json;
        return this;
    }

    TestScenario withLastLogin(String login, String date) {
        rows.add(login + "," + date);
        return this;
    }

    TestScenario withUsersPath(String path) {
        usersPath = path;
        return this;
    }

    TestScenario when() {
        return this;
    }

    TestScenario executeScript() {
        try {
            String json = bannedJson != null ? bannedJson : new Gson().toJson(banned);
            Files.write(directory.resolve("users.txt"), emptyFiles ? List.<String>of() : users);
            Files.write(directory.resolve("logins.csv"), emptyFiles ? List.<String>of() : rows);
            Files.writeString(directory.resolve("banned.json"), emptyFiles ? "" : json);

            String script = Path.of("check_active_users.sh").toAbsolutePath().toString();
            Process process = new ProcessBuilder("bash", script, usersPath, "logins.csv", "banned.json")
                    .directory(directory.toFile())
                    .redirectErrorStream(true)
                    .start();
            output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            exitCode = process.waitFor();
            Path result = directory.resolve("active_users.csv");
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
        assertNotNull(lines, "Нет файла active_users.csv");
        assertFalse(lines.isEmpty(), "Нет заголовка");
        assertEquals("login,last_login", lines.getFirst());
        return lines.subList(1, lines.size());
    }

    TestScenario containsUser(String login, String lastLogin) {
        assertTrue(records().contains(login + "," + lastLogin), "Ожидали " + login + ", получили " + lines);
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

    TestScenario reportsProblem() {
        assertTrue(output.lines().anyMatch(line -> !line.isBlank() && !line.contains("Готово")),
                "Ожидали диагностику, получили " + output);
        return this;
    }
}
