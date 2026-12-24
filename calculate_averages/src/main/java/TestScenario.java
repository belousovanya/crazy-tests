import helpers.DataGenerator;
import helpers.ResultAnalyser;
import helpers.ScriptRunner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class TestScenario {
    private final DataGenerator dataGenerator = new DataGenerator();
    private final ScriptRunner scriptRunner = new ScriptRunner(dataGenerator.directory());
    private ResultAnalyser resultAnalyser;

    // given - подготовка данных
    public TestScenario given() {
        System.out.println("Initializing data");
        return this;
    }

    public TestScenario generateRecords(int number) {
        dataGenerator.generateRecords(number);
        return this;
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
        resultAnalyser = new ResultAnalyser(dataGenerator.directory());
        return this;
    }

    public TestScenario containsRecord(String user, String month, double averageAmount) {
        assertEquals(0, scriptRunner.getExitCode(), scriptRunner.getErrorMessage());
        resultAnalyser.containsRecord(user, month, averageAmount);
        return this;
    }

    public TestScenario containsError(String error) {
        assertNotEquals(0, scriptRunner.getExitCode());
        assertEquals(error, scriptRunner.getErrorMessage());
        return this;
    }
}
