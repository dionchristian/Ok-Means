package ok.means;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

final class Report {
    private Report() {}

    static String summary(Dataset data, Clustering.Options options, Clustering.Result result) {
        StringBuilder text = new StringBuilder();
        text.append(String.format(Locale.ROOT, "%d rows, %d features, %d clusters%n%s, seed %d%n",
                data.values().length, data.features().size(), options.clusters(), options.method(), options.seed()));
        text.append(String.format(Locale.ROOT, "Standardized inertia: %.8g (initial: %.8g)%n",
                result.inertia(), result.initialInertia()));
        for (int cluster = 0; cluster < result.counts().length; cluster++) {
            text.append(String.format(Locale.ROOT, "%n%s: %d rows%n", result.labels()[cluster], result.counts()[cluster]));
            for (int feature = 0; feature < data.features().size(); feature++) {
                text.append(String.format(Locale.ROOT, "  %s: %.8g%n", data.features().get(feature),
                        result.centers()[cluster][feature]));
            }
        }
        return text.toString();
    }

    static void write(Path path, Dataset data, Clustering.Result result) throws IOException {
        // CREATE_NEW protects existing files, including the input, even if the path is an alias.
        Writer destination = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        try (destination; CSVPrinter csv = CSVFormat.RFC4180.print(destination)) {
            List<String> header = new ArrayList<>(List.of("id", "cluster", "label", "outlier"));
            header.addAll(data.features());
            csv.printRecord(header);
            for (int row = 0; row < data.values().length; row++) {
                int cluster = result.assignments()[row];
                csv.print(data.ids().get(row));
                csv.print(cluster + 1);
                csv.print(result.labels()[cluster]);
                csv.print(result.outliers()[row]);
                for (double value : data.values()[row]) {
                    csv.print(value);
                }
                csv.println();
            }
        } catch (IOException error) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }
    }
}
