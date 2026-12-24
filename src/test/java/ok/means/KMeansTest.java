package ok.means;

import Penyimpanan.DataSender;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import javax.imageio.ImageIO;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 * Unit tests for K_Means clustering, empty-cluster rescue, outliers, and helpers.
 */
public class KMeansTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testClusteringConvergesOnSeparatedClusters() {
        double[][] data = {
            {0.0, 0.0}, {1.0, 0.0}, {0.0, 1.0}, {1.0, 1.0},
            {50.0, 50.0}, {51.0, 50.0}, {50.0, 51.0}, {51.0, 51.0},
            {100.0, 100.0}, {101.0, 100.0}, {100.0, 101.0}, {101.0, 101.0}
        };
        DataSender ds = new DataSender();
        ds.data = data;

        K_Means km = new K_Means();
        km.setDataReceiver(ds);
        km.runWithInitialMeans(new double[][]{{0.0, 0.0}, {2.0, 2.0}, {55.0, 55.0}});

        double[][] sortedMeans = new double[3][2];
        double expectedSSE = 0.0;
        for (int k = 0; k < 3; k++) {
            Cluster cluster = km.listCluster[k];
            assertEquals("Each cluster should contain 4 points", 4, cluster.daftarCData.size());
            assertNotNull("Each non-empty cluster must have a centroid", cluster.centroid);

            // Verify centroid is indeed a member achieving minimum distance to cluster mean
            double centroidDist = km.hitungJarak(cluster.centroid.isi, cluster.means);
            for (DataStore item : cluster.daftarCData) {
                double d = km.hitungJarak(item.isi, cluster.means);
                assertTrue("Centroid should be closest point to mean", centroidDist <= d + 1e-9);
                expectedSSE += d * d;
            }
            sortedMeans[k] = Arrays.copyOf(cluster.means, 2);
        }

        Arrays.sort(sortedMeans, (a, b) -> Double.compare(a[0], b[0]));
        assertEquals(0.5, sortedMeans[0][0], 1e-9);
        assertEquals(0.5, sortedMeans[0][1], 1e-9);
        assertEquals(50.5, sortedMeans[1][0], 1e-9);
        assertEquals(50.5, sortedMeans[1][1], 1e-9);
        assertEquals(100.5, sortedMeans[2][0], 1e-9);
        assertEquals(100.5, sortedMeans[2][1], 1e-9);
        assertEquals(expectedSSE, km.hitungSSE(), 1e-9);
    }

    @Test
    public void testEmptyClusterRescue() {
        double[][] data = {
            {0.0, 0.0}, {1.0, 0.0}, {0.0, 1.0},
            {50.0, 50.0}, {51.0, 50.0}, {50.0, 51.0}
        };
        DataSender ds = new DataSender();
        ds.data = data;

        K_Means km = new K_Means();
        km.setDataReceiver(ds);
        km.runWithInitialMeans(new double[][]{{0.0, 0.0}, {50.0, 50.0}, {10000.0, 10000.0}});

        int totalPoints = 0;
        for (Cluster cluster : km.listCluster) {
            assertFalse("No cluster should remain empty after rescue", cluster.daftarCData.isEmpty());
            assertNotNull("Rescued cluster must have a centroid", cluster.centroid);
            totalPoints += cluster.daftarCData.size();
        }
        assertEquals(data.length, totalPoints);
    }

    @Test
    public void testOutlierDetectionUsesTwoSigmaThreshold() {
        K_Means km = new K_Means();
        Cluster c = new Cluster();
        c.nomor = 0;
        c.means = new double[2];
        Random rng = new Random(42);
        double[][] pts = new double[21][2];
        for (int i = 0; i < 20; i++) {
            pts[i][0] = (i % 5) - 2.0 + 0.1 * rng.nextGaussian();
            pts[i][1] = (i / 5) - 1.5 + 0.1 * rng.nextGaussian();
        }
        pts[20][0] = 50.0;
        pts[20][1] = 50.0;

        for (int i = 0; i < pts.length; i++) {
            DataStore item = new DataStore();
            item.nomor = i + 1;
            item.id = "P" + (i + 1);
            item.isi = pts[i];
            c.daftarCData.add(item);
        }
        c.hitungMeans();
        c.hitungCentroid();

        km.jumlahAtribut = 2;
        km.listCluster = new Cluster[]{c};
        km.tandaiOutlier();

        assertEquals("Only the single far point should be flagged", 1, km.outlier.daftarCData.size());
        assertEquals(21, km.outlier.daftarCData.get(0).nomor);
        assertEquals("0", km.outlier.daftarCData.get(0).status);
        for (int i = 0; i < 20; i++) {
            assertEquals("Normal point #" + (i + 1) + " should not be flagged", "", c.daftarCData.get(i).status);
        }
    }

    @Test
    public void testPerDimensionStandardDeviationMatchesAnalyticalValues() {
        double[][] pts = {{1.0, 10.0}, {2.0, 20.0}, {3.0, 30.0}, {4.0, 40.0}};
        Cluster c = new Cluster();
        c.nomor = 0;
        c.means = new double[2];
        for (int i = 0; i < pts.length; i++) {
            DataStore item = new DataStore();
            item.nomor = i + 1;
            item.isi = pts[i];
            c.daftarCData.add(item);
        }
        c.hitungMeans();

        Cluster empty = new Cluster();
        empty.nomor = 1;
        empty.means = new double[2];

        K_Means km = new K_Means();
        km.jumlahAtribut = 2;
        km.listCluster = new Cluster[]{c, empty};

        double[] actualStd = km.nilaiStandardDeviation(0, true);
        for (int col = 0; col < 2; col++) {
            double mean = 0.0;
            for (double[] p : pts) {
                mean += p[col];
            }
            mean /= pts.length;
            double var = 0.0;
            for (double[] p : pts) {
                var += (p[col] - mean) * (p[col] - mean);
            }
            double expectedStd = Math.sqrt(var / pts.length);
            assertEquals(expectedStd, actualStd[col], 1e-9);
        }

        double[] emptyStd = km.nilaiStandardDeviation(1, true);
        assertArrayEquals(new double[]{0.0, 0.0}, emptyStd, 1e-12);
    }

    @Test
    public void testInitDataPopulatesDaftarNamaAndFallbackIds() {
        double[][] data = {{1.0, 2.0}, {3.0, 4.0}, {5.0, 6.0}};

        DataSender withNames = new DataSender();
        withNames.data = data;
        withNames.daftarNama = new String[]{"NIM101", "NIM102", "NIM103"};
        K_Means kmNamed = new K_Means();
        kmNamed.setDataReceiver(withNames);
        kmNamed.initData();
        assertEquals("NIM101", kmNamed.daftarData.get(0).id);
        assertEquals("NIM102", kmNamed.daftarData.get(1).id);
        assertEquals("NIM103", kmNamed.daftarData.get(2).id);

        DataSender withoutNames = new DataSender();
        withoutNames.data = data;
        withoutNames.daftarNama = null;
        K_Means kmFallback = new K_Means();
        kmFallback.setDataReceiver(withoutNames);
        kmFallback.initData();
        assertEquals("1", kmFallback.daftarData.get(0).id);
        assertEquals("2", kmFallback.daftarData.get(1).id);
        assertEquals("3", kmFallback.daftarData.get(2).id);
    }

    @Test
    public void testGetMinMaxHandlesAllNegativeValues() {
        K_Means km = new K_Means();
        double[][] values = {{-10.0, -5.0}, {-2.0, -8.0}};

        assertArrayEquals(new double[]{-10.0, -2.0}, km.getMinMax(values, 0), 1e-9);
        assertArrayEquals(new double[]{-8.0, -5.0}, km.getMinMax(values, 1), 1e-9);
    }

    @Test
    public void testStartHandlesOneDimensionalData() {
        DataSender ds = new DataSender();
        ds.data = new double[][]{{1.0}, {2.0}, {10.0}, {11.0}, {50.0}, {51.0}};

        K_Means km = new K_Means();
        km.setDataReceiver(ds);
        km.start();

        assertNotNull(ds.afterPCA);
        assertEquals(6, ds.afterPCA.length);
        assertEquals(1, ds.afterPCA[0].length);
    }

    @Test
    public void testCetakGambarWritesValidPngInHeadlessMode() throws IOException {
        DataSender ds = new DataSender();
        ds.data = new double[][]{
            {0.0, 0.0}, {1.0, 1.0}, {2.0, 0.0},
            {50.0, 50.0}, {51.0, 50.0}, {50.0, 52.0},
            {100.0, 95.0}, {102.0, 98.0}, {99.0, 100.0}
        };

        K_Means km = new K_Means();
        km.setDataReceiver(ds);
        km.start();

        File outDir = tempFolder.newFolder("Gambar");
        BufferedImage rendered = km.cetakGambar(0, outDir);
        assertNotNull(rendered);

        File savedFile = new File(outDir, "saved0.png");
        assertTrue("Expected PNG file at " + savedFile.getPath(), savedFile.isFile());

        BufferedImage readBack = ImageIO.read(savedFile);
        assertNotNull("Saved PNG should be readable", readBack);
        assertTrue("Rendered image width should be positive", readBack.getWidth() > 0);
        assertTrue("Rendered image height should be positive", readBack.getHeight() > 0);
        assertFalse("Must not create literal Windows path file in repo root",
                new File("Gambar\\saved0.png").exists());
    }
}
