package ok.means;

import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for PCA eigenvector extraction, sorting, and edge cases.
 */
public class PCATest {

    @Test
    public void testEigenvectorsSatisfyEigenEquationAndCaptureDominantVariance() {
        Random rng = new Random(123);
        double[][] tilted = new double[40][2];
        for (int i = 0; i < tilted.length; i++) {
            double x = i - 20.0;
            tilted[i][0] = x;
            tilted[i][1] = 2.0 * x + 0.1 * rng.nextGaussian();
        }

        PCA pca = new PCA(tilted);
        double[] means = new double[2];
        double[][] cov = PCA.getCovariance(tilted, means);
        List<PCA.PrincipleComponent> comps = pca.getDominantComponents(2);

        assertEquals(2, comps.size());
        assertTrue("Components should be sorted descending by eigenvalue",
                comps.get(0).eigenValue >= comps.get(1).eigenValue);

        double totalVar = 0.0;
        for (PCA.PrincipleComponent pc : comps) {
            totalVar += pc.eigenValue;
            for (int r = 0; r < 2; r++) {
                double lhs = 0.0;
                for (int col = 0; col < 2; col++) {
                    lhs += cov[r][col] * pc.eigenVector[col];
                }
                double rhs = pc.eigenValue * pc.eigenVector[r];
                assertEquals("Eigen equation Sigma*v = lambda*v failed on row " + r, rhs, lhs, 1e-9);
            }
        }

        double pc1Ratio = comps.get(0).eigenValue / totalVar;
        assertTrue("PC1 should explain >95% variance, got " + pc1Ratio, pc1Ratio > 0.95);
    }

    @Test
    public void testEqualEigenvaluesArePreserved() {
        double[][] square = {{0.0, 0.0}, {0.0, 10.0}, {10.0, 0.0}, {10.0, 10.0}};
        PCA pca = new PCA(square);

        List<PCA.PrincipleComponent> comps = pca.getDominantComponents(2);

        assertEquals("Equal eigenvalues must not be deduplicated", 2, comps.size());
        assertEquals(comps.get(0).eigenValue, comps.get(1).eigenValue, 1e-9);
    }

    @Test
    public void testSingleRowCovarianceReturnsZero() {
        double[][] single = {{1.0, 2.0}};
        double[][] cov = PCA.getCovariance(single, null);

        assertEquals(0.0, cov[0][0], 1e-12);
        assertEquals(0.0, cov[0][1], 1e-12);
        assertEquals(0.0, cov[1][0], 1e-12);
        assertEquals(0.0, cov[1][1], 1e-12);
    }

    @Test
    public void testPrincipleComponentToStringDoesNotNeedExternalLib() {
        PCA.PrincipleComponent pc = new PCA.PrincipleComponent(3.14159, new double[]{0.6, 0.8});
        String text = pc.toString();

        assertNotNull(text);
        assertTrue("toString should include eigenvalue", text.contains("eigenvalue"));
        assertTrue("toString should include eigenvector", text.contains("eigenvector"));
    }
}
