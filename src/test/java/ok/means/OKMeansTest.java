package ok.means;

import Penyimpanan.DataSender;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Random;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 * Integration and regression tests for Simulated_Annealing and OKMeans.
 */
public class OKMeansTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private static double computeClusterSSE(Cluster[] clusters) {
        double sse = 0.0;
        for (Cluster c : clusters) {
            for (DataStore d : c.daftarCData) {
                for (int j = 0; j < d.isi.length; j++) {
                    double diff = d.isi[j] - c.means[j];
                    sse += diff * diff;
                }
            }
        }
        return sse;
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(needle, idx)) != -1) {
            count++;
            idx += needle.length();
        }
        return count;
    }

    @Test
    public void testSimulatedAnnealingNeighborDoesNotMutateInput() {
        Random rng = new Random(7);
        double[][] data = new double[30][2];
        double[][] centers = {{0.0, 0.0}, {10.0, 10.0}, {100.0, 5.0}};
        for (int c = 0; c < 3; c++) {
            for (int i = 0; i < 10; i++) {
                data[c * 10 + i][0] = centers[c][0] + 0.5 * rng.nextGaussian();
                data[c * 10 + i][1] = centers[c][1] + 0.5 * rng.nextGaussian();
            }
        }

        DataSender ds = new DataSender();
        ds.data = data;

        Simulated_Annealing sa = new Simulated_Annealing();
        sa.setDataReceiver(ds);
        sa.computeFeatureBounds();
        sa.buatSolusiAwal();
        sa.energiSolusiAwal();

        double[][] beforeMeans = new double[3][];
        int[] beforeSizes = new int[3];
        for (int k = 0; k < 3; k++) {
            beforeMeans[k] = Arrays.copyOf(sa.solusi.listCluster[k].means, 2);
            beforeSizes[k] = sa.solusi.listCluster[k].daftarCData.size();
        }

        K_Means neighbor = sa.kemungkinanSolusiBerikutnya(sa.solusi);

        assertNotSame("Neighbor must be a fresh K_Means instance", sa.solusi, neighbor);
        for (int k = 0; k < 3; k++) {
            assertArrayEquals("Neighbor generation must not mutate input means",
                    beforeMeans[k], sa.solusi.listCluster[k].means, 0.0);
            assertEquals("Neighbor generation must not mutate input cluster members",
                    beforeSizes[k], sa.solusi.listCluster[k].daftarCData.size());
        }
    }

    @Test
    public void testSimulatedAnnealingFindsGlobalOptimumAndAppliesBestToDataStore() {
        Random rng = new Random(7);
        double[][] trap = new double[45][2];
        double[][] centers = {{0.0, 0.0}, {0.0, 10.0}, {100.0, 5.0}};
        for (int c = 0; c < 3; c++) {
            for (int i = 0; i < 15; i++) {
                trap[c * 15 + i][0] = centers[c][0] + 0.5 * rng.nextGaussian();
                trap[c * 15 + i][1] = centers[c][1] + 0.5 * rng.nextGaussian();
            }
        }

        DataSender ds = new DataSender();
        ds.data = trap;

        Simulated_Annealing sa = new Simulated_Annealing();
        sa.setDataReceiver(ds);
        sa.start();

        assertSame("dataStore.listCluster should reference solusiTerbaik",
                sa.solusiTerbaik.listCluster, ds.listCluster);
        assertSame("dataStore.outlier should reference solusiTerbaik",
                sa.solusiTerbaik.outlier, ds.outlier);
        assertEquals(sa.energiTerbaik, computeClusterSSE(ds.listCluster), 1e-9);

        double[][] found = new double[3][2];
        for (int k = 0; k < 3; k++) {
            assertEquals(15, ds.listCluster[k].daftarCData.size());
            found[k] = Arrays.copyOf(ds.listCluster[k].means, 2);
        }
        Arrays.sort(found, (a, b) -> {
            int cx = Double.compare(Math.round(a[0] / 10.0), Math.round(b[0] / 10.0));
            return cx != 0 ? cx : Double.compare(a[1], b[1]);
        });

        assertEquals(0.0, found[0][0], 0.8);
        assertEquals(0.0, found[0][1], 0.8);
        assertEquals(0.0, found[1][0], 0.8);
        assertEquals(10.0, found[1][1], 0.8);
        assertEquals(100.0, found[2][0], 0.8);
        assertEquals(5.0, found[2][1], 0.8);
    }

    @Test
    public void testOKMeansRanksClustersPreservesIdsAndHandlesFiveAttributes() throws IOException {
        Random rng = new Random(99);
        int total = 46;
        double[][] data = new double[total][5];
        String[] names = new String[total];
        double[] centers = {10.0, 50.0, 90.0};
        for (int c = 0; c < 3; c++) {
            for (int i = 0; i < 15; i++) {
                int idx = c * 15 + i;
                names[idx] = String.format("NIM%03d", idx + 1);
                for (int d = 0; d < 5; d++) {
                    data[idx][d] = centers[c] + 0.5 * rng.nextGaussian();
                }
            }
        }
        names[45] = "NIM999";
        Arrays.fill(data[45], 125.0);

        DataSender ds = new DataSender();
        ds.data = data;
        ds.daftarNama = names;

        File outFile = tempFolder.newFile("output.txt");
        new OKMeans(ds, outFile);

        String output = Files.readString(outFile.toPath(), StandardCharsets.UTF_8);
        assertFalse("output.txt must not contain 'null'", output.contains("null"));

        int idxKurang = output.indexOf("Kelompok Kurang Baik");
        int idxCukup = output.indexOf("Kelompok Cukup");
        int idxBaik = output.indexOf("Kelompok Baik");
        assertTrue("Group headings must appear in ascending order",
                idxKurang >= 0 && idxCukup > idxKurang && idxBaik > idxCukup);

        String kurangSection = output.substring(idxKurang, idxCukup);
        String cukupSection = output.substring(idxCukup, idxBaik);
        String baikSection = output.substring(idxBaik);

        assertTrue("Kurang Baik should contain NIM001 (~10)", kurangSection.contains("NIM001"));
        assertTrue("Cukup should contain NIM016 (~50)", cukupSection.contains("NIM016"));
        assertTrue("Baik should contain NIM031 (~90)", baikSection.contains("NIM031"));

        long outlierLines = Arrays.stream(output.split("\n"))
                .filter(l -> l.endsWith("Outlier"))
                .count();
        assertEquals("Only NIM999 should be flagged as Outlier", 1L, outlierLines);
        assertTrue("NIM999 line must end with Outlier",
                Arrays.stream(output.split("\n"))
                        .anyMatch(l -> l.contains("NIM999") && l.endsWith("Outlier")));
    }

    @Test
    public void testOKMeansUsesFallbackIdsWhenDaftarNamaIsNull() throws IOException {
        DataSender ds = new DataSender();
        ds.data = new double[][]{
            {10.0, 10.0}, {11.0, 11.0}, {12.0, 12.0},
            {50.0, 50.0}, {51.0, 51.0}, {52.0, 52.0},
            {90.0, 90.0}, {91.0, 91.0}, {92.0, 92.0}
        };
        ds.daftarNama = null;

        File outFile = tempFolder.newFile("output_fallback.txt");
        new OKMeans(ds, outFile);

        String output = Files.readString(outFile.toPath(), StandardCharsets.UTF_8);
        assertFalse("output must not contain 'NIM : null'", output.contains("NIM : null"));
        assertTrue("output should contain fallback 1-based id 'NIM : 1'", output.contains("NIM : 1 "));
    }

    @Test
    public void testOKMeansHandlesTiedClusterMeansAndZeroVarianceData() throws IOException {
        double[][] identical = new double[9][2];
        for (double[] row : identical) {
            row[0] = 50.0;
            row[1] = 50.0;
        }
        DataSender ds = new DataSender();
        ds.data = identical;

        File outFile = tempFolder.newFile("output_tied.txt");
        new OKMeans(ds, outFile);

        String output = Files.readString(outFile.toPath(), StandardCharsets.UTF_8);
        assertEquals("Kelompok Kurang Baik should appear exactly once",
                1, countOccurrences(output, "Kelompok Kurang Baik"));
        assertEquals("Kelompok Cukup should appear exactly once",
                1, countOccurrences(output, "Kelompok Cukup"));
        assertEquals("Kelompok Baik should appear exactly once",
                1, countOccurrences(output, "Kelompok Baik"));
    }
}