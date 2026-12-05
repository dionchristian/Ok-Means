package ok.means;

import java.io.IOException;
import java.io.PushbackReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

final class DatasetFiles {
    private DatasetFiles() {}

    static Dataset read(Path path, boolean header, int idColumn) throws IOException {
        if (!Files.isRegularFile(path)) {
            throw new IOException("Input is not a readable file: " + path);
        }
        Table table = new Table(header, idColumn);
        String filename = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
            readSpreadsheet(path, table);
        } else {
            readCsv(path, table);
        }
        return new Dataset(table.features, table.ids, table.data.toArray(double[][]::new));
    }

    private static void readCsv(Path path, Table table) throws IOException {
        CSVFormat format = CSVFormat.RFC4180.builder().setIgnoreEmptyLines(true).get();
        try (PushbackReader reader = new PushbackReader(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            int first = reader.read();
            if (first != -1 && first != '\uFEFF') {
                reader.unread(first);
            }
            try (CSVParser records = format.parse(reader)) {
                for (CSVRecord record : records) {
                    table.add(record.toList(), "CSV record " + record.getRecordNumber());
                }
            } catch (UncheckedIOException error) {
                throw new IOException("Invalid CSV: " + error.getCause().getMessage(), error.getCause());
            }
        }
    }

    private static void readSpreadsheet(Path path, Table table) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(path.toFile(), null, true)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new IOException("The workbook contains no sheets.");
            }
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            for (Row row : sheet) {
                List<String> values = new ArrayList<>();
                for (int col = 0; col < row.getLastCellNum(); col++) {
                    Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    boolean displayValue = (table.header && table.features.isEmpty()) || col == table.idColumn - 1;
                    values.add(cellText(cell, displayValue, formatter, evaluator));
                }
                while (!values.isEmpty() && values.get(values.size() - 1).isBlank()) {
                    values.remove(values.size() - 1);
                }
                table.add(values, "Spreadsheet row " + (row.getRowNum() + 1));
            }
        } catch (EncryptedDocumentException error) {
            throw new IOException("Save an unencrypted copy of the workbook before importing it.", error);
        }
    }

    private static String cellText(Cell cell, boolean displayValue, DataFormatter formatter,
                                   FormulaEvaluator evaluator) {
        if (cell == null) {
            return "";
        }
        if (!displayValue) {
            if (cell.getCellType() == CellType.NUMERIC) {
                return Double.toString(cell.getNumericCellValue());
            }
            if (cell.getCellType() == CellType.FORMULA) {
                var calculated = evaluator.evaluate(cell);
                if (calculated.getCellType() == CellType.NUMERIC) {
                    return Double.toString(calculated.getNumberValue());
                }
            }
        }
        return formatter.formatCellValue(cell, evaluator);
    }

    private static final class Table {
        final boolean header;
        final int idColumn;
        final List<String> features = new ArrayList<>();
        final List<String> ids = new ArrayList<>();
        final List<double[]> data = new ArrayList<>();
        private int width;

        Table(boolean header, int idColumn) {
            if (idColumn < 0) {
                throw new IllegalArgumentException("The ID column must be zero or a positive column number.");
            }
            this.header = header;
            this.idColumn = idColumn;
        }

        void add(List<String> cells, String location) {
            if (cells.isEmpty() || (cells.size() == 1 && cells.get(0).isBlank())) {
                return;
            }
            if (features.isEmpty()) {
                width = cells.size();
                if (idColumn > width || (idColumn == 1 && width == 1)) {
                    throw new IllegalArgumentException(location + " needs a valid ID column and at least one numeric feature.");
                }
                for (int col = 0; col < width; col++) {
                    if (col != idColumn - 1) {
                        String name = cells.get(col).strip();
                        features.add(header && !name.isEmpty() ? name : "feature_" + (col + 1));
                    }
                }
                if (header) {
                    return;
                }
            }
            if (cells.size() != width) {
                throw new IllegalArgumentException(location + " has " + cells.size() + " columns; expected " + width + ".");
            }
            double[] values = new double[features.size()];
            int feature = 0;
            for (int col = 0; col < width; col++) {
                if (col != idColumn - 1) {
                    values[feature++] = parseValue(cells.get(col), location, col + 1);
                }
            }
            String id = idColumn == 0 ? Integer.toString(data.size() + 1) : cells.get(idColumn - 1);
            ids.add(id);
            data.add(values);
        }

        private static double parseValue(String text, String location, int column) {
            try {
                double value = Double.parseDouble(text.strip());
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Report invalid or missing cells with their input location.
            }
            throw new IllegalArgumentException(location + ", column " + column + " must contain a finite number.");
        }
    }
}
