import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class DataGenerator {
    public static final String FILE_PATH = "transactions.csv";

    private static final String HEADER = "user,date,category,amount";
    private static final List<String> CATEGORIES = List.of("food", "transport", "health", "fun");

    private final Random random = new Random(42);
    private final Path path;

    public DataGenerator(Path directory) {
        path = directory.resolve(FILE_PATH);
        append(HEADER);
    }

    public void withRecord(String user, String date, String category, double amount) {
        append(user + "," + date + "," + category + "," + amount);
    }

    private void append(String line) {
        try {
            Files.write(path, List.of(line), java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public void generateRecords(int number) {
        LocalDate start = LocalDate.of(2025, 1, 1);
        try (var writer = Files.newBufferedWriter(path, java.nio.file.StandardOpenOption.APPEND)) {
            for (int i = 0; i < number; i++) {
                String user = "user" + random.nextInt(1, 101);
                LocalDate date = start.plusDays(random.nextInt(365));
                String category = CATEGORIES.get(random.nextInt(CATEGORIES.size()));
                writer.write(user + "," + date + "," + category + "," + random.nextInt(1, 1001));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
