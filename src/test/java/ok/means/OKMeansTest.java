package ok.means;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.apache.commons.csv.CSVFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OKMeansTest {
    @TempDir
    Path temp;

    @Test
    void assignsAcademicLabelsToTheRightClustersAndUsesMeanCenters() {
        Dataset data = dataset(new double[][] {{101}, {1}, {51}, {103}, {3}, {53}});
        var options = new Clustering.Options(3, Clustering.Method.KMEANS, 0, 9, true);
        var result = Clustering.run(data, options);
        String[] expected = {"Baik", "Kurang Baik", "Cukup", "Baik", "Kurang Baik", "Cukup"};
        for (int row = 0; row < expected.length; row++) {
            assertEquals(expected[row], result.labels()[result.assignments()[row]]);
        }
        assertArrayEquals(new double[] {2, 52, 102},
                Arrays.stream(result.centers()).mapToDouble(center -> center[0]).sorted().toArray(), 1e-12);
        assertEquals(6, Arrays.stream(result.counts()).sum());
    }

    @Test
    void returnsTheBestSeenFitAndKeepsItReproducible() {
        Dataset data = dataset(new double[][] {{0}, {1}, {8}, {10}, {20}, {21}, {22}, {23}, {25}, {30}, {31}, {40}});
        long seedWithRoomToImprove = IntStream.range(0, 100).filter(seed -> {
            var fit = Clustering.run(data, new Clustering.Options(3, Clustering.Method.ANNEAL, 50, seed, false));
            return fit.inertia() < fit.initialInertia() - 1e-8;
        }).findFirst().orElseThrow();
        var options = new Clustering.Options(3, Clustering.Method.ANNEAL, 50, seedWithRoomToImprove, false);
        var result = Clustering.run(data, options);
        var repeated = Clustering.run(data, options);
        var baseline = Clustering.run(data, new Clustering.Options(3, Clustering.Method.KMEANS, 50,
                seedWithRoomToImprove, false));
        var restarts = Clustering.run(data, new Clustering.Options(3, Clustering.Method.RESTARTS, 50,
                seedWithRoomToImprove, false));

        assertEquals(baseline.inertia(), result.initialInertia());
        assertEquals(baseline.inertia(), restarts.initialInertia());
        assertTrue(result.inertia() < baseline.inertia());
        assertTrue(restarts.inertia() <= baseline.inertia());
        assertEquals(result.inertia(), repeated.inertia());
        assertArrayEquals(result.assignments(), repeated.assignments());
        Standardization scale = Standardization.from(data.values());
        double assignedInertia = 0;
        for (int cluster = 0; cluster < 3; cluster++) {
            int clusterIndex = cluster;
            var rows = IntStream.range(0, data.values().length)
                    .filter(row -> result.assignments()[row] == clusterIndex).toArray();
            double center = Arrays.stream(rows).mapToDouble(row -> scale.values()[row][0]).average().orElseThrow();
            for (int row : rows) {
                assignedInertia += Math.pow(scale.values()[row][0] - center, 2);
            }
        }
        assertEquals(result.inertia(), assignedInertia, 1e-12);
    }

    @Test
    void reseedsEmptyClustersAndRejectsMoreClustersThanDistinctRows() {
        double[][] rows = {{0}, {0}, {4}, {5}};
        var fit = KMeans.fit(rows, new double[][] {{0}, {0}, {0}});
        assertArrayEquals(new double[] {0, 4, 5},
                Arrays.stream(fit.centers()).mapToDouble(center -> center[0]).sorted().toArray(), 1e-12);
        assertEquals(0, fit.inertia());
        assertThrows(IllegalArgumentException.class, () -> Clustering.run(dataset(rows),
                new Clustering.Options(4, Clustering.Method.KMEANS, 0, 42, false)));
    }

    @Test
    void keepsOneRowAndLargeValuesFinite() {
        var result = Clustering.run(dataset(new double[][] {{7}}),
                new Clustering.Options(1, Clustering.Method.ANNEAL, 50, 42, false));
        assertEquals(7, result.centers()[0][0]);
        assertArrayEquals(new double[] {0, 0}, PcaProjection.project(result.standardized())[0]);
        var scaled = Standardization.from(new double[][] {{Double.MAX_VALUE}, {-Double.MAX_VALUE}});
        assertArrayEquals(new double[] {1}, scaled.values()[0]);
        assertArrayEquals(new double[] {-1}, scaled.values()[1]);
    }

    @Test
    void flagsDistanceOutliersWithoutChangingTheirAssignments() {
        var result = Clustering.run(dataset(new double[][] {{0}, {0}, {0}, {0}, {0}, {0}, {30}}),
                new Clustering.Options(1, Clustering.Method.KMEANS, 0, 42, false));
        assertArrayEquals(new int[] {7}, result.counts());
        assertArrayEquals(new boolean[] {false, false, false, false, false, false, true}, result.outliers());
    }

    @Test
    void keepsBothComponentsWhenEigenvaluesTie() {
        double[][] rows = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        double[][] projected = PcaProjection.project(rows);
        for (int row = 0; row < rows.length; row++) {
            assertEquals(1, KMeans.squaredDistance(projected[row], new double[2]), 1e-12);
        }
        assertEquals(2, KMeans.squaredDistance(projected[0], projected[2]), 1e-12);
    }

    @Test
    void readsQuotedUtf8CsvAndExportsAssignmentsInInputOrder() throws Exception {
        Path source = temp.resolve("data.csv");
        Files.writeString(source, "\uFEFFid,score,attendance\r\n\"D, 01\",9,90\r\nD02,1,20\r\nD03,5,53\r\n");
        Dataset data = DatasetFiles.read(source, true, 1);
        assertEquals(List.of("score", "attendance"), data.features());
        assertEquals(List.of("D, 01", "D02", "D03"), data.ids());
        var result = Clustering.run(data, new Clustering.Options(3, Clustering.Method.ANNEAL, 50, 42, true));
        Path report = temp.resolve("report.csv");
        Report.write(report, data, result);
        try (var reader = Files.newBufferedReader(report);
             var csv = CSVFormat.RFC4180.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
            var records = csv.getRecords();
            assertEquals("D, 01", records.get(0).get("id"));
            assertEquals("Baik", records.get(0).get("label"));
            assertEquals("Kurang Baik", records.get(1).get("label"));
            assertEquals("Cukup", records.get(2).get("label"));
        }
        String original = Files.readString(source);
        assertThrows(java.nio.file.FileAlreadyExistsException.class, () -> Report.write(source, data, result));
        assertEquals(original, Files.readString(source));
    }

    @ParameterizedTest
    @ValueSource(strings = {"xls", "xlsx"})
    void readsFirstSheetAndPreservesNumericPrecisionAndFormattedIds(String extension) throws Exception {
        Path source = temp.resolve("input." + extension);
        try (Workbook workbook = extension.equals("xls") ? new HSSFWorkbook() : new XSSFWorkbook();
             var file = Files.newOutputStream(source)) {
            if (workbook instanceof HSSFWorkbook hssf) {
                hssf.createInformationProperties();
            }
            var sheet = workbook.createSheet();
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("id");
            header.createCell(1).setCellValue("score");
            header.createCell(2).setCellValue("calculated");
            var row = sheet.createRow(2);
            var id = row.createCell(0);
            id.setCellValue(7);
            var idStyle = workbook.createCellStyle();
            idStyle.setDataFormat(workbook.createDataFormat().getFormat("000"));
            id.setCellStyle(idStyle);
            var score = row.createCell(1);
            score.setCellValue(0.123456);
            var scoreStyle = workbook.createCellStyle();
            scoreStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
            score.setCellStyle(scoreStyle);
            row.createCell(2).setCellFormula("B3*2");
            workbook.createSheet("Ignored").createRow(0).createCell(0).setCellValue("ignore");
            workbook.write(file);
        }
        Dataset dataset = DatasetFiles.read(source, true, 1);
        assertEquals(List.of("007"), dataset.ids());
        assertArrayEquals(new double[] {0.123456, 0.246912}, dataset.values()[0], 1e-12);
    }

    @Test
    void givesUsefulErrorsForMissingValuesAndCliArguments() throws Exception {
        Path source = temp.resolve("bad.csv");
        Files.writeString(source, "x,y\n2,NaN\n");
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        try (var log = new PrintStream(errors, true, StandardCharsets.UTF_8)) {
            assertEquals(1, Main.run(new String[] {source.toString(), "--header"}, log, log));
            assertEquals(1, Main.run(new String[] {"--clusters", "--header"}, log, log));
        }
        String messages = errors.toString(StandardCharsets.UTF_8);
        assertTrue(messages.contains("CSV record 2, column 2 must contain a finite number"));
        assertTrue(messages.contains("Missing value for --clusters"));
    }

    private static Dataset dataset(double[][] values) {
        return new Dataset(List.of("score"),
                IntStream.range(0, values.length).mapToObj(Integer::toString).toList(), values);
    }
}
