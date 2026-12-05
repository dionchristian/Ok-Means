# User guide

## Prepare a file

Use a UTF-8 CSV or the first worksheet of an Excel workbook. Give each row the same columns and each feature a finite numeric value. Add a header if you want descriptive feature names. A separate ID column can contain text or numbers. The program uses it in the export and excludes it from clustering. With no ID column, IDs are sequential from 1. Excel identifiers use their cell display format.

The file below has a header and uses column 1 for IDs.

```csv
student_id,math,reading
S01,93,90
S02,66,74
S03,48,51
```

Blank rows are skipped. Missing features, invalid numbers, and inconsistent column counts produce an import error. The number of clusters can range from one to the number of distinct feature rows after scaling.

## Run the desktop app

Start `java -jar target/ok-means.jar` on a computer with a graphical desktop. Browse to the input file, set the header and ID controls, and choose a method and cluster count. **Extra trials** sets the search budget for annealing and random restarts. **Seed** makes runs repeatable with the same data, row order, and settings.

Click **Run clustering**. The summary shows the cluster sizes and feature means. The plot shows feature data projected onto the first two principal components, with outliers displayed as a separate series. For a single feature, points are plotted along the horizontal axis.

Use **Export assignments** to save the output as a new CSV. The columns are `id`, a 1-based `cluster` number, `label`, `outlier`, and the original feature values. Existing files are protected from overwriting.

## Run without a desktop

```sh
java -jar target/ok-means.jar examples/student-scores.csv \
  --header --id-column 1 --clusters 3 --method anneal --steps 50 \
  --seed 42 --output assignments.csv
```

The app returns a nonzero exit status on input or export errors. Run with `--help` for all arguments.

The optional `--academic-labels` setting ranks three clusters by the average of their standardized feature means and adds `Kurang Baik`, `Cukup`, and `Baik` to the appropriate groups. Clusters with tied scores keep their numeric labels. Use this only when higher values are better for every feature.
