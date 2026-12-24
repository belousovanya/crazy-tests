import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

public class CalculateAverageTest {
    @TempDir
    Path directory;

    @Test
    public void calculatingAverageWithTwoUsersAndOneRecordWorksCorrectly() {
        new TestScenario(directory)
                .given()
                .generateRecords(0)
                .withRecord("user1", "2025-01-01", "transport", 800.0)
                .withRecord("user2", "2025-01-02", "food", 100.0)
                .when()
                .executeScript()
                .then()
                .containsRecord("user1", "ALL", 800.0)
                .containsRecord("user2", "ALL", 100.0);
    }

    @Test
    public void calculatingAverageWithInvalidDateLeadsToInvalidDateError() {
        new TestScenario(directory)
                .given()
                .generateRecords(0)
                .withRecord("user1", "invalid-date", "transport", 800.0)
                .when()
                .executeScript()
                .then()
                .containsError("❌ Обнаружена неверная дата. Завершаем.");
    }

    @Test
    public void calculatingAverageWithNonExistingFileLeadsToFileNotFoundError() {
        String nonExistingFile = "non-existing-file.csv";

        new TestScenario(directory)
                .given()
                .generateRecords(1)
                .when()
                .executeScript(nonExistingFile)
                .then()
                .containsError("Файл не найден: " + nonExistingFile);
    }

    @Test
    public void calculatingAverageFor10ThousandLinesTakesNoMoreThan1Second() {
        new TestScenario(directory)
                .given()
                .generateFileWithLines(10_000)
                .when()
                .executeScript()
                .then()
                .executedWithinSeconds(1);
    }

    @Test
    public void calculatingAverageFor100ThousandLinesTakesNoMoreThan5Seconds() {
        new TestScenario(directory)
                .given()
                .generateFileWithLines(100_000)
                .when()
                .executeScript()
                .then()
                .executedWithinSeconds(5);
    }

    @Test
    public void calculatingAverageFor1MillionLinesTakesNoMoreThan20Seconds() {
        new TestScenario(directory)
                .given()
                .generateFileWithLines(1_000_000)
                .when()
                .executeScript()
                .then()
                .executedWithinSeconds(20);
    }
}
