package ok.means;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.Locale;
import javax.swing.SwingUtilities;

public final class Main {
    private static final String HELP = """
            Ok-Means clusters numeric columns from CSV, XLS, or XLSX.
            Run with no arguments to open the desktop app.

            java -jar ok-means.jar INPUT [OPTIONS]
              --header              First row contains column names
              --id-column N         Exclude column N from clustering and use it as the row ID (1-based)
              --clusters N          Number of clusters (default 3)
              --method METHOD       kmeans, anneal, or restarts (default anneal)
              --steps N             Additional trials for anneal/restarts (default 50)
              --seed N              Random seed (default 42)
              --academic-labels     Rank exactly three clusters. Use when higher inputs are better.
              --output FILE.csv     Write row assignments to a new file
              --help                Show this help
            """;

    private Main() {}

    public static void main(String[] args) {
        if (args.length == 0 && !GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> new Desktop().setVisible(true));
            return;
        }
        int status = run(args, System.out, System.err);
        if (status != 0) {
            System.exit(status);
        }
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0 || (args.length == 1 && args[0].equals("--help"))) {
            out.print(HELP);
            return 0;
        }
        try {
            Path input = null;
            Path output = null;
            boolean header = false;
            boolean ranked = false;
            int idColumn = 0;
            int clusters = 3;
            int steps = 50;
            long seed = 42;
            Clustering.Method method = Clustering.Method.ANNEAL;
            for (int index = 0; index < args.length; index++) {
                String argument = args[index];
                switch (argument) {
                    case "--header" -> header = true;
                    case "--academic-labels" -> ranked = true;
                    case "--clusters" -> clusters = integer(value(args, ++index, argument), argument);
                    case "--steps" -> steps = integer(value(args, ++index, argument), argument);
                    case "--id-column" -> {
                        idColumn = integer(value(args, ++index, argument), argument);
                        if (idColumn < 1) {
                            throw new IllegalArgumentException("--id-column must be at least 1.");
                        }
                    }
                    case "--seed" -> seed = number(value(args, ++index, argument), argument);
                    case "--method" -> method = parseMethod(value(args, ++index, argument));
                    case "--output" -> output = Path.of(value(args, ++index, argument));
                    default -> {
                        if (argument.startsWith("--") || input != null) {
                            throw new IllegalArgumentException("Unexpected argument: " + argument);
                        }
                        input = Path.of(argument);
                    }
                }
            }
            if (input == null) {
                throw new IllegalArgumentException("An input file is required. See --help.");
            }
            Clustering.Options options = new Clustering.Options(clusters, method, steps, seed, ranked);
            Dataset data = DatasetFiles.read(input, header, idColumn);
            Clustering.Result result = Clustering.run(data, options);
            if (output != null) {
                Report.write(output, data, result);
                out.println("Assignments written to " + output);
            }
            out.print(Report.summary(data, options, result));
            return 0;
        } catch (FileAlreadyExistsException error) {
            err.println("File already exists: " + error.getFile());
        } catch (IllegalArgumentException | IOException error) {
            err.println("Ok-Means: " + error.getMessage());
        }
        return 1;
    }

    private static Clustering.Method parseMethod(String value) {
        try {
            return Clustering.Method.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("--method must be kmeans, anneal, or restarts.");
        }
    }

    private static String value(String[] args, int index, String option) {
        if (index == args.length || args[index].startsWith("--")) {
            throw new IllegalArgumentException("Missing value for " + option + ".");
        }
        return args[index];
    }

    private static long number(String value, String option) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(option + " requires an integer.");
        }
    }

    private static int integer(String value, String option) {
        try {
            return Math.toIntExact(number(value, option));
        } catch (ArithmeticException error) {
            throw new IllegalArgumentException(option + " is outside the supported integer range.");
        }
    }
}
