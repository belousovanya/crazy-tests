import com.google.gson.Gson;
import helpers.DataGenerator;
import helpers.ResultAnalyser;
import helpers.ScriptRunner;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

class TestScenario {
    private final Path directory;
    private final DataGenerator data = new DataGenerator("login,email");
    private ScriptRunner.Result result;
    private final Map<String, String> names = new HashMap<>();
    private String csvPath = "users.csv";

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

    TestScenario withName(String login, String name) {
        names.put(login, name);
        return this;
    }

    TestScenario withEmail(String login, String email) {
        data.addRow(login, email);
        return this;
    }

    TestScenario withCsvPath(String path) {
        csvPath = path;
        return this;
    }

    TestScenario when() {
        return this;
    }

    TestScenario executeScript() {
        data.write(directory, "users.csv", "users.json", new Gson().toJson(names));
        result = ScriptRunner.run(directory, "merge_users.sh", "users.txt", "users.json", csvPath);
        return this;
    }

    ResultAnalyser then() {
        return new ResultAnalyser(result, directory.resolve("full_users.csv"), "login,name,email");
    }
}
