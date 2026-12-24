package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class ScriptRunner {
    private static final Path SCRIPT_PATH = Path.of("calculate_averages.sh").toAbsolutePath();
    private final Path directory;
    private long elapsedNanos;
    private int exitCode;
    private String output;

    public ScriptRunner(Path directory) {
        this.directory = directory;
    }

    public void executeScript() {
        runScript("transactions.csv");
    }

    public void executeScript(String filePath) {
        runScript(filePath);
    }

    private void runScript(String filePath) {
        ProcessBuilder builder = new ProcessBuilder("bash", SCRIPT_PATH.toString(), filePath)
                .directory(directory.toFile())
                .redirectErrorStream(true);
        builder.environment().put("LC_ALL", "C");
        try {
            long start = System.nanoTime();
            Process process = builder.start();
            output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            exitCode = process.waitFor();
            elapsedNanos = System.nanoTime() - start;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Запуск скрипта прерван", e);
        }
    }

    public java.time.Duration executionTime() {
        return java.time.Duration.ofNanos(elapsedNanos);
    }

    public int getExitCode() {
        return exitCode;
    }

    public String getErrorMessage() {
        return output.stripTrailing();
    }
}
