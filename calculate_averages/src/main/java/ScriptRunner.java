import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class ScriptRunner {
    public static final String RESULT_FILE_PATH = "averages.csv";

    private static final String SCRIPT_PATH = "calculate_averages.sh";

    private final Path directory;

    public ScriptRunner(Path directory) {
        this.directory = directory;
    }

    public Path resultFile() {
        return directory.resolve(RESULT_FILE_PATH);
    }

    private int exitCode;
    private String output;
    private long executionTimeMillis;

    public void executeScript() {
        executeScript(DataGenerator.FILE_PATH);
    }

    public void executeScript(String filePath) {
        try {
            ProcessBuilder builder = new ProcessBuilder("bash", Path.of(SCRIPT_PATH).toAbsolutePath().toString(), filePath);
            builder.directory(directory.toFile());
            builder.environment().put("LC_ALL", "C");
            builder.redirectErrorStream(true);

            long start = System.nanoTime();
            Process process = builder.start();
            output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            exitCode = process.waitFor();
            executionTimeMillis = Math.ceilDiv(System.nanoTime() - start, 1_000_000L);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Не удалось запустить скрипт " + SCRIPT_PATH, e);
        }
    }

    public int getExitCode() {
        return exitCode;
    }

    public String getOutput() {
        return output;
    }

    public long getExecutionTimeMillis() {
        return executionTimeMillis;
    }
}
