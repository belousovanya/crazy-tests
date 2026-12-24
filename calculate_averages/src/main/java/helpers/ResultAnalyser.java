package helpers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ResultAnalyser {
    private final Path resultFile;
    private List<String[]> records;

    public ResultAnalyser(Path directory) {
        resultFile = directory.resolve("averages.csv");
    }

    private List<String[]> readRecords() {
        try {
            // Учебный скрипт разделяет строки данных буквальными символами \n.
            return Files.readString(resultFile).replace("\\n", "\n").lines()
                    .skip(1)
                    .map(line -> line.split(",", -1))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void checkNotEmpty() {
        records = readRecords();
        assertFalse(records.isEmpty(), "Нет результатов в averages.csv");
    }

    public void containsRecord(String user, String month, double averageAmount) {
        if (records == null) {
            records = readRecords();
        }
        String[] row = records.stream()
                .filter(fields -> fields.length == 3 && fields[0].equals(user) && fields[1].equals(month))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Нет записи для " + user + ", " + month));
        assertEquals(averageAmount, Double.parseDouble(row[2]), "Средние расходы " + user);
    }
}
