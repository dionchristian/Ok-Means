package ok.means;

import java.nio.DoubleBuffer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

final class Clustering {
    enum Method {
        KMEANS("K-means"),
        ANNEAL("Simulated annealing"),
        RESTARTS("Random restarts");

        private final String label;

        Method(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    record Options(int clusters, Method method, int steps, long seed, boolean ranked) {
        Options {
            if (clusters < 1) {
                throw new IllegalArgumentException("Choose at least one cluster.");
            }
            if (steps < 0) {
                throw new IllegalArgumentException("The number of additional trials cannot be negative.");
            }
            if (ranked && clusters != 3) {
                throw new IllegalArgumentException("Academic labels require exactly three clusters.");
            }
        }
    }

    record Result(int[] assignments, double[][] centers, String[] labels, boolean[] outliers,
                  int[] counts, double initialInertia, double inertia, double[][] standardized) {}

    private Clustering() {}

    static Result run(Dataset data, Options options) {
        Standardization scaling = Standardization.from(data.values());
        double[][] rows = scaling.values();
        Set<DoubleBuffer> distinct = new HashSet<>();
        for (double[] row : rows) {
            distinct.add(DoubleBuffer.wrap(row));
        }
        int clusters = options.clusters();
        if (clusters > distinct.size()) {
            throw new IllegalArgumentException("Choose at most " + distinct.size() + " clusters for this data.");
        }

        Random random = new Random(options.seed());
        KMeans.Fit initial = KMeans.initialize(rows, clusters, random);
        KMeans.Fit best = initial;
        KMeans.Fit current = initial;
        double temperature = initial.inertia() / Math.max(1, clusters);
        for (int step = 0; step < options.steps() && options.method() != Method.KMEANS && best.inertia() > 0; step++) {
            KMeans.Fit candidate;
            if (options.method() == Method.ANNEAL) {
                double[][] neighbors = current.centers().clone();
                // Replace one center and refine all centers with Lloyd's algorithm.
                neighbors[random.nextInt(clusters)] = rows[random.nextInt(rows.length)];
                candidate = KMeans.fit(rows, neighbors);
                double increase = candidate.inertia() - current.inertia();
                if (increase <= 0 || random.nextDouble() < Math.exp(-increase / temperature)) {
                    current = candidate;
                }
                temperature *= 0.95;
            } else {
                candidate = KMeans.initialize(rows, clusters, random);
            }
            if (candidate.inertia() < best.inertia()) {
                best = candidate;
            }
        }

        int[] counts = new int[clusters];
        for (int cluster : best.assignments()) {
            counts[cluster]++;
        }
        return new Result(best.assignments(), scaling.restore(best.centers()), labels(best.centers(), options.ranked()),
                outliers(rows, best, counts), counts, initial.inertia(), best.inertia(), rows);
    }

    private static String[] labels(double[][] centers, boolean ranked) {
        String[] labels = new String[centers.length];
        if (!ranked) {
            for (int cluster = 0; cluster < labels.length; cluster++) {
                labels[cluster] = "Cluster " + (cluster + 1);
            }
            return labels;
        }

        double[] scores = new double[centers.length];
        for (int cluster = 0; cluster < centers.length; cluster++) {
            scores[cluster] = Arrays.stream(centers[cluster]).average().orElseThrow();
        }
        String[] academicLabels = {"Kurang Baik", "Cukup", "Baik"};
        for (int cluster = 0; cluster < labels.length; cluster++) {
            int rank = 0;
            boolean tied = false;
            for (int other = 0; other < scores.length; other++) {
                if (other != cluster && scores[other] == scores[cluster]) {
                    tied = true;
                }
                if (scores[other] < scores[cluster]) {
                    rank++;
                }
            }
            labels[cluster] = tied ? "Cluster " + (cluster + 1) : academicLabels[rank];
        }
        return labels;
    }

    private static boolean[] outliers(double[][] rows, KMeans.Fit fit, int[] counts) {
        double[] means = new double[counts.length];
        double[] deviations = new double[counts.length];
        double[] distances = new double[rows.length];
        for (int row = 0; row < rows.length; row++) {
            int cluster = fit.assignments()[row];
            distances[row] = Math.sqrt(KMeans.squaredDistance(rows[row], fit.centers()[cluster]));
            means[cluster] += distances[row] / counts[cluster];
        }
        for (int row = 0; row < rows.length; row++) {
            int cluster = fit.assignments()[row];
            double delta = distances[row] - means[cluster];
            deviations[cluster] += delta * delta / counts[cluster];
        }
        boolean[] outliers = new boolean[rows.length];
        for (int row = 0; row < rows.length; row++) {
            int cluster = fit.assignments()[row];
            outliers[row] = counts[cluster] > 2 && distances[row] > means[cluster] + 2 * Math.sqrt(deviations[cluster]);
        }
        return outliers;
    }
}
