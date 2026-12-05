# Ok-Means

Ok-Means is a Java desktop and command-line app for exploring clusters in numeric tabular data. It began as Dion Christian's solo undergraduate thesis project in 2018, using student academic performance as its case study.

Import CSV or Excel data, compare K-means with simulated annealing or random restarts, and export each row's cluster assignment. The desktop app also shows a two-dimensional PCA plot and cluster means in the original units.

## Quick start

Install a JDK 17 or later and Maven 3.9 or later. From this repository, run:

```sh
mvn clean verify
java -jar target/ok-means.jar
```

The JAR contains the app and its dependencies. To run a prebuilt copy, only Java 17 or later is required. Successful [GitHub Actions builds](https://github.com/dionchristian/Ok-Means/actions/workflows/build.yml) also attach the JAR as a build artifact.

To try the desktop app, open `examples/student-scores.csv`, enable **First row is a header**, set **ID column** to `1`, and click **Run clustering**. The example contains fictional scores. **Export assignments** saves a CSV.

For the same analysis from a terminal:

```sh
java -jar target/ok-means.jar examples/student-scores.csv --header --id-column 1 --output assignments.csv
```

Use `--help` to see all options. The program prints cluster sizes, means, and inertia. Omit `--output` to print the summary without writing a file.

## Input and results

- Use a UTF-8, comma-separated file or the first worksheet in an `.xls` or `.xlsx` workbook. Legacy comma-separated `.txt` inputs also work.
- After excluding the optional ID column, every column must contain finite numbers. Fill or remove rows with missing feature values before importing. Set the header and ID options to match the file.
- Clustering standardizes each feature and uses neutral cluster labels by default. For three clusters, **Rank three clusters by score** or `--academic-labels` adds the original Indonesian labels where ranks are distinct. Use this only when higher values in every feature represent better performance.
- Cluster assignments and outlier flags describe patterns in the input. The sample workflow is exploratory and should not determine real student decisions.

See the [user guide](USER_GUIDE.md) for import and export details and the [algorithm notes](ALGORITHM.md) for reproducible comparisons. The earlier NetBeans project and artifacts are historical. Maven builds the maintained app from `src/main/java`.

[MIT License](LICENSE)
