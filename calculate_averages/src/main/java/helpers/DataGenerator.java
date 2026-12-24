package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Random;

import static java.nio.file.StandardOpenOption.*;

public class DataGenerator {
    private static final String[] USERS = {"alice", "bob", "charlie", "tom"};
    private static final String[] CATEGORIES = {"food", "transport", "beauty"};
    private final Random random = new Random();
    private final Path directory = createDir();

    private Path createDir() {
        try {
            Path target = Files.createDirectories(Path.of("target"));
            return Files.createTempDirectory(target, "scenario-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Path directory() {
        return directory;
    }

    private String generateRandomDate() {
        return LocalDate.of(2025, 1, 1).plusDays(random.nextInt(365)).toString();
    }

    private String record(String user, String date, String category, double amount) {
        return String.format(Locale.ROOT, "%s,%s,%s,%.2f%n", user, date, category, amount);
    }

    private String generateRecordString(int number) {
        StringBuilder rows = new StringBuilder("user,date,category,amount\n");
        for (int i = 0; i < number; i++) {
            String user = USERS[random.nextInt(USERS.length)];
            String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
            rows.append(record(user, generateRandomDate(), category, random.nextDouble(100, 2000)));
        }
        return rows.toString();
    }

    private void writeData(String data, boolean append) {
        try {
            Files.writeString(directory.resolve("transactions.csv"), data,
                    CREATE, WRITE, append ? APPEND : TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void generateRecords(int number) {
        writeData(generateRecordString(number), false);
    }

    public void withRecord(String user, String date, String category, double amount) {
        writeData(record(user, date, category, amount), true);
    }
}
