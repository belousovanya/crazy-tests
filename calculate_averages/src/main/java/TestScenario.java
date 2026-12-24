import helpers.DataGenerator;
import helpers.ResultAnalyser;
import helpers.ScriptRunner;

import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class TestScenario {
    private final DataGenerator dataGenerator;
    private final ScriptRunner scriptRunner;
    private final Path directory;
    private ResultAnalyser resultAnalyser;

    public TestScenario(Path directory) {
        this.directory = directory;
        dataGenerator = new DataGenerator(directory);
        scriptRunner = new ScriptRunner(directory);
    }

    // given - подготовка данных
    public TestScenario given() {
        System.out.println("Initializing data");
        return this;
    }

    public TestScenario generateRecords(int number) {
        dataGenerator.generateRecords(number);
        return this;
    }

    public TestScenario generateFileWithLines(int totalLines) {
        if (totalLines < 1) {
            throw new IllegalArgumentException("CSV должен содержать заголовок");
        }
        return generateRecords(totalLines - 1);
    }

    public TestScenario withRecord(String user, String date, String category, double amount) {
        dataGenerator.withRecord(user, date, category, amount);
        return this;
    }

    // when - запуск скрипта
    public TestScenario when() {
        System.out.println("Executing actions");
        return this;
    }

    public TestScenario executeScript() {
        scriptRunner.executeScript();
        return this;
    }

    public TestScenario executeScript(String filePath) {
        scriptRunner.executeScript(filePath);
        return this;
    }

    // then - проверка результата
    public TestScenario then() {
        resultAnalyser = new ResultAnalyser(directory);
        return this;
    }

    public TestScenario containsRecord(String user, String month, double averageAmount) {
        assertEquals(0, scriptRunner.getExitCode(), scriptRunner.getErrorMessage());
        resultAnalyser.containsRecord(user, month, averageAmount);
        return this;
    }

    public TestScenario executedWithinSeconds(int seconds) {
        assertEquals(0, scriptRunner.getExitCode(), scriptRunner.getErrorMessage());
        Duration elapsed = scriptRunner.executionTime();
        System.out.println("Время работы скрипта " + elapsed.toMillis() + " мс при лимите " + seconds + " с");
        assertTrue(elapsed.compareTo(Duration.ofSeconds(seconds)) <= 0,
                "Лимит " + seconds + " с, фактически " + elapsed.toMillis() + " мс");
        resultAnalyser.checkNotEmpty();
        return this;
    }

    public TestScenario containsError(String error) {
        assertNotEquals(0, scriptRunner.getExitCode());
        assertEquals(error, scriptRunner.getErrorMessage());
        return this;
    }
}
