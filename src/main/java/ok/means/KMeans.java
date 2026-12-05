package ok.means;

import java.util.Arrays;
import java.util.Random;

final class KMeans {
    private static final int MAX_ITERATIONS = 100;

    record Fit(int[] assignments, double[][] centers, double inertia) {}

    private KMeans() {}

    static Fit initialize(double[][] rows, int clusters, Random random) {
        double[][] centers = new double[clusters][];
        double[] distances = new double[rows.length];
        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        centers[0] = rows[random.nextInt(rows.length)].clone();
        for (int cluster = 1; cluster < clusters; cluster++) {
            double total = 0;
            int lastCandidate = 0;
            for (int row = 0; row < rows.length; row++) {
                distances[row] = Math.min(distances[row], squaredDistance(rows[row], centers[cluster - 1]));
                if (distances[row] > 0) {
                    total += distances[row];
                    lastCandidate = row;
                }
            }
            double sample = random.nextDouble() * total;
            int chosen = lastCandidate;
            for (int row = 0; row < rows.length; row++) {
                sample -= distances[row];
                if (sample < 0) {
                    chosen = row;
                    break;
                }
            }
            centers[cluster] = rows[chosen].clone();
        }
        return fit(rows, centers);
    }

    static Fit fit(double[][] rows, double[][] centers) {
        int clusters = centers.length;
        int[] assignments = new int[rows.length];
        double[] distances = new double[rows.length];
        int[] previous = new int[rows.length];
        Arrays.fill(previous, -1);
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            int[] counts = new int[clusters];
            for (int row = 0; row < rows.length; row++) {
                int nearest = 0;
                double shortest = squaredDistance(rows[row], centers[0]);
                for (int cluster = 1; cluster < clusters; cluster++) {
                    double distance = squaredDistance(rows[row], centers[cluster]);
                    if (distance < shortest) {
                        nearest = cluster;
                        shortest = distance;
                    }
                }
                assignments[row] = nearest;
                distances[row] = shortest;
                counts[nearest]++;
            }
            fillEmptyClusters(assignments, distances, counts);
            if (Arrays.equals(previous, assignments)) {
                break;
            }
            centers = new double[clusters][rows[0].length];
            for (int row = 0; row < rows.length; row++) {
                double[] center = centers[assignments[row]];
                for (int feature = 0; feature < center.length; feature++) {
                    center[feature] += rows[row][feature];
                }
            }
            for (int cluster = 0; cluster < clusters; cluster++) {
                for (int feature = 0; feature < centers[cluster].length; feature++) {
                    centers[cluster][feature] /= counts[cluster];
                }
            }
            System.arraycopy(assignments, 0, previous, 0, assignments.length);
        }
        double inertia = 0;
        for (int row = 0; row < rows.length; row++) {
            inertia += squaredDistance(rows[row], centers[assignments[row]]);
        }
        return new Fit(assignments, centers, inertia);
    }

    private static void fillEmptyClusters(int[] assignments, double[] distances, int[] counts) {
        for (int cluster = 0; cluster < counts.length; cluster++) {
            if (counts[cluster] != 0) {
                continue;
            }
            int farthest = -1;
            for (int row = 0; row < assignments.length; row++) {
                if (counts[assignments[row]] > 1 && (farthest < 0 || distances[row] > distances[farthest])) {
                    farthest = row;
                }
            }
            counts[assignments[farthest]]--;
            assignments[farthest] = cluster;
            counts[cluster]++;
        }
    }

    static double squaredDistance(double[] a, double[] b) {
        double squared = 0;
        for (int feature = 0; feature < a.length; feature++) {
            double delta = a[feature] - b[feature];
            squared += delta * delta;
        }
        return squared;
    }
}
