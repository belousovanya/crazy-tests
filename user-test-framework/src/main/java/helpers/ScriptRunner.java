package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class ScriptRunner {
    public record Result(int exitCode, String output) {}

    public static Result run(Path directory, String script, String first, String second, String third) {
        ProcessBuilder builder = new ProcessBuilder("bash", Path.of(script).toAbsolutePath().toString(),
                first, second, third).directory(directory.toFile()).redirectErrorStream(true);
        try {
            Process process = builder.start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            return new Result(process.waitFor(), output);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Запуск прерван", e);
        }
    }
}
