import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResultAnalyzer {
    private final ScriptRunner scriptRunner;

    public ResultAnalyzer(ScriptRunner scriptRunner) {
        this.scriptRunner = scriptRunner;
    }

    public void containsRecord(String user, String month, double averageAmount) {
        checkScriptSucceeded();

        String expectedLine = user + "," + month + "," + String.format(Locale.US, "%.1f", averageAmount);
        List<String> actualLines = readResultFile();

        assertTrue(actualLines.contains(expectedLine),
                "Нет строки: " + expectedLine + "\nВ файле: " + actualLines);
    }

    public void containsError(String error) {
        assertNotEquals(0, scriptRunner.getExitCode(), "Скрипт должен был завершиться с ошибкой");
        assertTrue(scriptRunner.getOutput().contains(error),
                "Нет ошибки: " + error + "\nСкрипт вывел: " + scriptRunner.getOutput());
    }

    public void executedWithinSeconds(int maxSeconds) {
        checkScriptSucceeded();

        long actualMillis = scriptRunner.getExecutionTimeMillis();
        assertTrue(actualMillis <= maxSeconds * 1000L,
                "Ожидали не больше " + maxSeconds + " с, а скрипт работал " + actualMillis + " мс");
    }

    private void checkScriptSucceeded() {
        assertEquals(0, scriptRunner.getExitCode(),
                "Скрипт завершился с ошибкой: " + scriptRunner.getOutput());
    }

    private List<String> readResultFile() {
        try {
            return Files.readAllLines(scriptRunner.resultFile());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать файл " + ScriptRunner.RESULT_FILE_PATH, e);
        }
    }
}
