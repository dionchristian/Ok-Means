package ok.means;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Cluster mean, centroid selection, and distance calculation.
 */
public class ClusterTest {

    @Test
    public void testHitungMeansAndCentroidSelectsClosestPoint() {
        Cluster cluster = new Cluster();
        cluster.means = new double[2];
        double[][] pts = {{0.0, 0.0}, {5.0, 5.0}, {10.0, 10.0}};
        for (int i = 0; i < pts.length; i++) {
            DataStore item = new DataStore();
            item.nomor = i + 1;
            item.id = String.valueOf(i + 1);
            item.isi = pts[i];
            cluster.daftarCData.add(item);
        }

        cluster.hitungMeans();
        cluster.hitungCentroid();

        assertEquals(5.0, cluster.means[0], 1e-9);
        assertEquals(5.0, cluster.means[1], 1e-9);
        assertNotNull("Centroid should not be null", cluster.centroid);
        assertEquals("Centroid should be middle point #2, not last point #3", 2, cluster.centroid.nomor);
        assertEquals(5.0, cluster.centroid.isi[0], 1e-9);
        assertEquals(5.0, cluster.centroid.isi[1], 1e-9);
        assertEquals("Default DataStore.status should be empty string", "", cluster.centroid.status);
    }

    @Test
    public void testHitungCentroidOnEmptyClusterClearsCentroid() {
        Cluster cluster = new Cluster();
        cluster.means = new double[]{0.0, 0.0};
        DataStore stale = new DataStore();
        stale.nomor = 1;
        stale.isi = new double[]{1.0, 2.0};
        cluster.centroid = stale;

        cluster.hitungCentroid();

        assertNull("Empty cluster should clear centroid to null", cluster.centroid);
    }

    @Test
    public void testHitungJarakEuclidean() {
        Cluster cluster = new Cluster();
        cluster.means = new double[]{0.0, 0.0};

        assertEquals(5.0, cluster.hitungJarak(new double[]{3.0, 4.0}), 1e-9);
    }
}
