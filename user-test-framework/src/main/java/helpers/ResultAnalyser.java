package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ResultAnalyser {
    private final ScriptRunner.Result result;
    private final Path file;
    private final String header;
    private List<String> rows;

    public ResultAnalyser(ScriptRunner.Result result, Path file, String header) {
        this.result = result;
        this.file = file;
        this.header = header;
    }

    private List<String> records() {
        assertEquals(0, result.exitCode(), result.output());
        if (rows == null) {
            try {
                List<String> lines = Files.readAllLines(file);
                assertFalse(lines.isEmpty(), "Нет заголовка в " + file);
                assertEquals(header, lines.getFirst());
                rows = lines.subList(1, lines.size());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return rows;
    }

    public ResultAnalyser containsUser(String... fields) {
        String expected = String.join(",", fields);
        assertTrue(records().contains(expected), "Нет записи " + expected + " в " + rows);
        return this;
    }

    public ResultAnalyser doesNotContainUser(String login) {
        assertTrue(records().stream().noneMatch(row -> row.startsWith(login + ",")), rows.toString());
        return this;
    }

    public ResultAnalyser hasUserCount(int expected) {
        assertEquals(expected, records().size(), rows.toString());
        return this;
    }

    public ResultAnalyser containsError(String message) {
        assertNotEquals(0, result.exitCode(), result.output());
        return containsMessage(message);
    }

    public ResultAnalyser containsWarning(String message) {
        assertEquals(0, result.exitCode(), result.output());
        return containsMessage(message);
    }

    public ResultAnalyser reportsProblem(String pattern) {
        assertTrue(result.output().lines().anyMatch(line -> line.matches("(?iu).*(" + pattern + ").*")),
                "Нет сообщения о проблеме. Вывод скрипта: " + result.output());
        return this;
    }

    private ResultAnalyser containsMessage(String message) {
        assertTrue(result.output().contains(message), "Ожидали " + message + ", получили " + result.output());
        return this;
    }
}
