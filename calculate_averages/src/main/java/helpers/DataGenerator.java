package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Random;

import static java.nio.file.StandardOpenOption.APPEND;

public class DataGenerator {
    private static final String[] USERS = {"alice", "bob", "charlie", "tom"};
    private static final String[] CATEGORIES = {"food", "transport", "beauty"};
    private final Random random = new Random();
    private final Path directory;

    public DataGenerator(Path directory) {
        this.directory = directory;
    }

    private String generateRandomDate() {
        return LocalDate.of(2025, 1, 1).plusDays(random.nextInt(365)).toString();
    }

    private String record(String user, String date, String category, double amount) {
        return String.format(Locale.ROOT, "%s,%s,%s,%.2f%n", user, date, category, amount);
    }

    public void generateRecords(int number) {
        try (var writer = Files.newBufferedWriter(directory.resolve("transactions.csv"))) {
            writer.write("user,date,category,amount\n");
            for (int i = 0; i < number; i++) {
                String user = USERS[random.nextInt(USERS.length)];
                String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
                writer.write(record(user, generateRandomDate(), category, random.nextDouble(100, 2000)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void withRecord(String user, String date, String category, double amount) {
        try {
            Files.writeString(directory.resolve("transactions.csv"), record(user, date, category, amount), APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
