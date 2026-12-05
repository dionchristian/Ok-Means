package ok.means;

import Jama.Matrix;

/** Projects standardized rows onto the two highest-variance covariance directions. */
final class PcaProjection {
    private PcaProjection() {}

    static double[][] project(double[][] rows) {
        int features = rows[0].length;
        double[][] projection = new double[rows.length][2];
        if (features == 1) {
            for (int row = 0; row < rows.length; row++) {
                projection[row][0] = rows[row][0];
            }
            return projection;
        }

        // The inputs are already mean-centered. Scaling the covariance matrix uniformly
        // leaves its eigenvectors unchanged, including for a dataset of one row.
        double[][] covariance = new double[features][features];
        for (int first = 0; first < features; first++) {
            for (int second = first; second < features; second++) {
                double sum = 0;
                for (double[] row : rows) {
                    sum += row[first] * row[second];
                }
                covariance[first][second] = sum / rows.length;
                covariance[second][first] = covariance[first][second];
            }
        }

        // JAMA sorts the eigenvalues of symmetric matrices in ascending order.
        double[][] vectors = new Matrix(covariance).eig().getV().getArray();
        for (int row = 0; row < rows.length; row++) {
            for (int feature = 0; feature < features; feature++) {
                projection[row][0] += rows[row][feature] * vectors[feature][features - 1];
                projection[row][1] += rows[row][feature] * vectors[feature][features - 2];
            }
        }
        return projection;
    }
}
