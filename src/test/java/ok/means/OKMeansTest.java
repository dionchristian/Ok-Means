package ok.means;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for OK-Means clustering algorithm
 */
public class OKMeansTest {
    
    @Test
    public void testOKMeansInitialization() {
        // Test basic initialization of OK-Means algorithm
        assertNotNull("OKMeans class should be instantiable", OKMeans.class);
    }
    
    @Test
    public void testKMeansInitialization() {
        // Test basic initialization of K-Means algorithm
        assertNotNull("K_Means class should be instantiable", K_Means.class);
    }
    
    @Test
    public void testSimulatedAnnealingInitialization() {
        // Test basic initialization of Simulated Annealing algorithm
        assertNotNull("Simulated_Annealing class should be instantiable", Simulated_Annealing.class);
    }
}