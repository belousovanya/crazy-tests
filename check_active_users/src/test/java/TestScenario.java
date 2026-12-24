import com.google.gson.Gson;
import helpers.DataGenerator;
import helpers.ResultAnalyser;
import helpers.ScriptRunner;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

class TestScenario {
    private final Path directory;
    private final DataGenerator data = new DataGenerator("login,last_login");
    private ScriptRunner.Result result;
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
        data.addLogin(login);
        return this;
    }

    TestScenario withEmptyFiles() {
        data.useEmptyFiles();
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
        data.addRow(login, date);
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
        String json = bannedJson != null ? bannedJson : new Gson().toJson(banned);
        data.write(directory, "logins.csv", "banned.json", json);
        result = ScriptRunner.run(directory, "check_active_users.sh", usersPath, "logins.csv", "banned.json");
        return this;
    }

    ResultAnalyser then() {
        return new ResultAnalyser(result, directory.resolve("active_users.csv"), "login,last_login");
    }
}
