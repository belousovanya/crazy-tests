import java.nio.file.Path;

public class TestScenario {
    private final DataGenerator dataGenerator;
    private final ScriptRunner scriptRunner;
    private final ResultAnalyzer resultAnalyzer;

    public TestScenario(Path directory) {
        dataGenerator = new DataGenerator(directory);
        scriptRunner = new ScriptRunner(directory);
        resultAnalyzer = new ResultAnalyzer(scriptRunner);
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
        System.out.println("Checking results");
        return this;
    }

    public TestScenario containsRecord(String user, String month, double averageAmount) {
        resultAnalyzer.containsRecord(user, month, averageAmount);
        return this;
    }

    public TestScenario containsError(String error) {
        resultAnalyzer.containsError(error);
        return this;
    }

    public TestScenario executedWithinSeconds(int maxSeconds) {
        resultAnalyzer.executedWithinSeconds(maxSeconds);
        return this;
    }
}
