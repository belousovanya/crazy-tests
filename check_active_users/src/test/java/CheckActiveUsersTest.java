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
                .containsUser("alice", lastLogin);
    }

    @Test
    public void userWithLastLogin31DaysAgoIsNotActive() {
        String lastLogin = LocalDate.now().minusDays(31).toString();

        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withLastLogin("alice", lastLogin)
                .when()
                .executeScript()
                .then()
                .doesNotContainUser("alice");
    }

    @Test
    public void bannedUserWithRecentLoginIsNotActive() {
        String today = LocalDate.now().toString();

        new TestScenario(directory)
                .given()
                .withLogin("bob")
                .withLastLogin("bob", today)
                .withBannedUser("bob")
                .when()
                .executeScript()
                .then()
                .doesNotContainUser("bob");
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
        new TestScenario(directory)
                .given().withLogin("alice")
                .when().executeScript()
                .then().doesNotContainUser("alice").reportsProblem();
    }

    @Test
    void invalidDateIsReported() {
        new TestScenario(directory)
                .given().withLogin("alice").withLastLogin("alice", "2025-13-35")
                .when().executeScript()
                .then().doesNotContainUser("alice").reportsProblem();
    }

    @Test
    void malformedBanListIsReported() {
        new TestScenario(directory)
                .given().withBannedJson("[")
                .when().executeScript()
                .then().reportsProblem();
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
