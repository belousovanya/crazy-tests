import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

public class CheckActiveUsersTest {
    @TempDir
    Path directory;

    @Test
    public void userWithLastLogin30DaysAgoIsActive() {
        String lastLogin = LocalDate.now().minusDays(30).toString();

        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withLastLogin("alice", lastLogin)
                .when()
                .executeScript()
                .then()
                .containsUser("alice", lastLogin).hasUserCount(1);
    }

    @Test
    public void userWithLastLogin31DaysAgoIsNotActive() {
        LocalDate today = LocalDate.now();
        String lastLogin = today.minusDays(31).toString();

        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withLastLogin("alice", lastLogin)
                .withLogin("bob").withLastLogin("bob", today.toString())
                .when()
                .executeScript()
                .then()
                .doesNotContainUser("alice")
                .containsUser("bob", today.toString())
                .hasUserCount(1);
    }

    @Test
    public void bannedUserWithRecentLoginIsNotActive() {
        String today = LocalDate.now().toString();

        new TestScenario(directory)
                .given()
                .withLogin("bob")
                .withLastLogin("bob", today)
                .withBannedUser("bob")
                .withLogin("alice").withLastLogin("alice", today)
                .when()
                .executeScript()
                .then()
                .doesNotContainUser("bob")
                .containsUser("alice", today)
                .hasUserCount(1);
    }

    @Test
    void onlyListedRecentAndUnbannedUsersAreIncluded() {
        String today = LocalDate.now().toString();
        String recent = LocalDate.now().minusDays(29).toString();

        new TestScenario(directory)
                .given()
                .withLogin("alice").withLastLogin("alice", today)
                .withLogin("bob").withLastLogin("bob", recent)
                .withLogin("carol").withLastLogin("carol", today).withBannedUser("carol")
                .withLogin("dave").withLastLogin("dave", LocalDate.now().minusDays(31).toString())
                .withLastLogin("outsider", today)
                .when().executeScript()
                .then()
                .containsUser("alice", today)
                .containsUser("bob", recent)
                .hasUserCount(2);
    }

    @Test
    void missingLoginIsReported() {
        String today = LocalDate.now().toString();
        new TestScenario(directory)
                .given().withLogin("alice")
                .withLogin("bob").withLastLogin("bob", today)
                .when().executeScript()
                .then()
                .doesNotContainUser("alice")
                .reportsProblem("(нет|отсутствует|не найден|missing|no ).*(дат|данн|вход|login|alice)|дат.*отсутствует")
                .containsUser("bob", today)
                .hasUserCount(1);
    }

    @Test
    void invalidDateIsReported() {
        String today = LocalDate.now().toString();
        new TestScenario(directory)
                .given().withLogin("alice").withLastLogin("alice", "2025-13-35")
                .withLogin("bob").withLastLogin("bob", today)
                .when().executeScript()
                .then()
                .doesNotContainUser("alice")
                .reportsProblem("(некорректн|неверн|ошибка формата).*дат|дат.*(некорректн|неверн)|invalid date")
                .containsUser("bob", today)
                .hasUserCount(1);
    }

    @Test
    void malformedBanListIsReported() {
        new TestScenario(directory)
                .given().withBannedJson("[")
                .when().executeScript()
                .then().reportsProblem("parse error|invalid json|некорректный json|ошибка разбора json");
    }

    @Test
    void emptyFilesProduceOnlyHeader() {
        new TestScenario(directory)
                .given().withEmptyFiles()
                .when().executeScript()
                .then().hasUserCount(0);
    }

    @Test
    void missingUsersFileIsReported() {
        new TestScenario(directory)
                .given()
                .when().withUsersPath("missing.txt").executeScript()
                .then().containsError("Один из входных файлов не найден");
    }
}
