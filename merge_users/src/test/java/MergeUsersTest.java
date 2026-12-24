import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

public class MergeUsersTest {
    @TempDir
    Path directory;

    @Test
    public void mergingTwoUsersWithFullDataWorksCorrectly() {
        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withName("alice", "Alice Smith")
                .withEmail("alice", "alice@example.com")
                .withLogin("bob")
                .withName("bob", "Bob Johnson")
                .withEmail("bob", "bob@example.com")
                .when()
                .executeScript()
                .then()
                .containsUser("alice", "Alice Smith", "alice@example.com")
                .containsUser("bob", "Bob Johnson", "bob@example.com")
                .hasUserCount(2);
    }

    @Test
    public void mergingUserWithoutEmailLeadsToSkippedUserWarning() {
        new TestScenario(directory)
                .given()
                .withLogin("bob")
                .withName("bob", "Bob Johnson")
                .withLogin("alice")
                .withName("alice", "Alice Smith")
                .withEmail("alice", "alice@example.com")
                .when()
                .executeScript()
                .then()
                .doesNotContainUser("bob")
                .containsWarning("Пропущен пользователь bob: нет имени или email")
                .containsUser("alice", "Alice Smith", "alice@example.com")
                .hasUserCount(1);
    }

    @Test
    public void mergingUsersWithNonExistingFileLeadsToFileNotFoundError() {
        String nonExistingFile = "non-existing-file.csv";

        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withName("alice", "Alice Smith")
                .when()
                .withCsvPath(nonExistingFile)
                .executeScript()
                .then()
                .containsError("Один из входных файлов не найден");
    }

    @Test
    void missingNameDoesNotPreventMergingOtherUsers() {
        new TestScenario(directory)
                .given()
                .withLogin("bob")
                .withEmail("bob", "bob@example.com")
                .withLogin("alice")
                .withName("alice", "Alice Smith")
                .withEmail("alice", "alice@example.com")
                .when().executeScript()
                .then()
                .containsWarning("Пропущен пользователь bob: нет имени или email")
                .doesNotContainUser("bob")
                .containsUser("alice", "Alice Smith", "alice@example.com")
                .hasUserCount(1);
    }

    @Test
    void duplicateLoginAndUnlistedUserProduceOneRecord() {
        new TestScenario(directory)
                .given()
                .withLogin("alice")
                .withLogin("alice")
                .withName("alice", "Alice Smith")
                .withEmail("alice", "alice@example.com")
                .withName("bob", "Bob Johnson")
                .withEmail("bob", "bob@example.com")
                .when().executeScript()
                .then()
                .containsUser("alice", "Alice Smith", "alice@example.com")
                .hasUserCount(1);
    }

    @Test
    void emptyFilesProduceOnlyHeader() {
        new TestScenario(directory)
                .given().withEmptyFiles()
                .when().executeScript()
                .then().hasUserCount(0);
    }
}
