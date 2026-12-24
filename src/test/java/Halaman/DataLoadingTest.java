package Halaman;

import Penyimpanan.DataSender;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import ok.means.OKMeans;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 * Headless unit and integration tests for CSV and Excel (.xls) file loading.
 */
public class DataLoadingTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testLoadCsvHeaderlessAndWithHeaderBomBlankLines() throws IOException {
        File plain = tempFolder.newFile("plain.csv");
        Files.writeString(plain.toPath(), "10,20,30\n40,50,60\n", StandardCharsets.UTF_8);

        DataSender dsPlain = new DataSender();
        halamanUtama.loadFile(plain, dsPlain);
        assertNull(dsPlain.daftarNama);
        assertEquals(2, dsPlain.data.length);
        assertArrayEquals(new double[]{10.0, 20.0, 30.0}, dsPlain.data[0], 1e-9);
        assertArrayEquals(new double[]{40.0, 50.0, 60.0}, dsPlain.data[1], 1e-9);

        File withHeader = tempFolder.newFile("header.csv");
        Files.writeString(withHeader.toPath(),
                "\uFEFFA, B, C\n\n 1.5 , 2.5 , 3.5 \n  \n 4.0 , 5.0 , 6.0 \n\n",
                StandardCharsets.UTF_8);

        DataSender dsHeader = new DataSender();
        halamanUtama.loadFile(withHeader, dsHeader);
        assertNull(dsHeader.daftarNama);
        assertEquals(2, dsHeader.data.length);
        assertArrayEquals(new double[]{1.5, 2.5, 3.5}, dsHeader.data[0], 1e-9);
        assertArrayEquals(new double[]{4.0, 5.0, 6.0}, dsHeader.data[1], 1e-9);
    }

    @Test(expected = IOException.class)
    public void testLoadCsvRejectsInconsistentColumns() throws IOException {
        File bad = tempFolder.newFile("bad.csv");
        Files.writeString(bad.toPath(), "1,2,3\n4,5\n6,7,8\n", StandardCharsets.UTF_8);

        DataSender ds = new DataSender();
        halamanUtama.loadFile(bad, ds);
    }

    @Test
    public void testLoadExcelHandlesNumericAndStringIdsWithHeader() throws IOException {
        File xls = tempFolder.newFile("sample.xls");
        try (HSSFWorkbook wb = new HSSFWorkbook(); FileOutputStream fos = new FileOutputStream(xls)) {
            HSSFSheet sheet = wb.createSheet("Sheet1");
            HSSFRow header = sheet.createRow(0);
            header.createCell(0).setCellValue("NIM");
            header.createCell(1).setCellValue("IPA");
            header.createCell(2).setCellValue("IPS");

            // Row 1 intentionally left blank

            HSSFRow r1 = sheet.createRow(2);
            r1.createCell(0).setCellValue(3411141001d);
            r1.createCell(1).setCellValue(80.0);
            r1.createCell(2).setCellValue(90.0);

            HSSFRow r2 = sheet.createRow(3);
            r2.createCell(0).setCellValue("NIM-002");
            r2.createCell(1).setCellValue(70.5);
            r2.createCell(2).setCellValue(85.5);

            wb.write(fos);
        }

        DataSender ds = new DataSender();
        halamanUtama.loadFile(xls, ds);

        assertEquals(2, ds.data.length);
        assertArrayEquals(new String[]{"3411141001", "NIM-002"}, ds.daftarNama);
        assertArrayEquals(new double[]{80.0, 90.0}, ds.data[0], 1e-9);
        assertArrayEquals(new double[]{70.5, 85.5}, ds.data[1], 1e-9);
    }

    @Test
    public void testLoadRealPengelompokanXlsAndRunOKMeans() throws IOException {
        File xls = new File("Pengelompokan.xls");
        assertTrue("Expected sample file Pengelompokan.xls in repo root", xls.exists());

        DataSender ds = new DataSender();
        halamanUtama.loadFile(xls, ds);

        assertEquals(300, ds.data.length);
        assertEquals(3, ds.data[0].length);
        assertEquals("3411141001", ds.daftarNama[0]);
        assertEquals("3411141300", ds.daftarNama[299]);

        File outFile = tempFolder.newFile("output_xls.txt");
        new OKMeans(ds, outFile);

        String output = Files.readString(outFile.toPath(), StandardCharsets.UTF_8);
        assertFalse("output must not contain 'null'", output.contains("null"));
        assertTrue("output should contain NIM 3411141001", output.contains("3411141001"));
        assertTrue("output should contain NIM 3411141300", output.contains("3411141300"));
    }

    @Test
    public void testLoadRealData3CsvResetsStaleDaftarNama() throws IOException {
        File xls = new File("Pengelompokan.xls");
        File csv = new File("data3.txt");
        assertTrue(xls.exists());
        assertTrue(csv.exists());

        DataSender ds = new DataSender();
        halamanUtama.loadFile(xls, ds);
        assertNotNull(ds.daftarNama);

        halamanUtama.loadFile(csv, ds);
        assertEquals(300, ds.data.length);
        assertEquals(3, ds.data[0].length);
        assertNull("Loading CSV after Excel must clear stale daftarNama", ds.daftarNama);
    }

    @Test
    public void testLoadFileRejectsUnsupportedXlsxExtension() throws IOException {
        File xlsx = tempFolder.newFile("unsupported.xlsx");
        Files.writeString(xlsx.toPath(), "placeholder", StandardCharsets.UTF_8);

        DataSender ds = new DataSender();
        try {
            halamanUtama.loadFile(xlsx, ds);
            fail("Expected IOException for .xlsx file");
        } catch (IOException ex) {
            assertTrue("Error message should mention .xlsx, got: " + ex.getMessage(),
                    ex.getMessage().toLowerCase().contains(".xlsx"));
        }
    }
}
