package ok.means;

/** Stores the transform so centers can also be reported in the input units. */
record Standardization(double[][] values, double[] scales, double[] means, double[] deviations) {
    static Standardization from(double[][] values) {
        int features = values[0].length;
        double[][] standardized = new double[values.length][features];
        double[] scales = new double[features];
        double[] means = new double[features];
        double[] deviations = new double[features];
        for (int feature = 0; feature < features; feature++) {
            for (double[] row : values) {
                scales[feature] = Math.max(scales[feature], Math.abs(row[feature]));
            }
            if (scales[feature] == 0) {
                continue;
            }
            // Scale first to keep the mean and variance finite even for very large inputs.
            double first = values[0][feature] / scales[feature];
            double sum = 0;
            for (double[] row : values) {
                sum += row[feature] / scales[feature] - first;
            }
            means[feature] = first + sum / values.length;
            double squared = 0;
            for (int row = 0; row < values.length; row++) {
                double centered = values[row][feature] / scales[feature] - means[feature];
                standardized[row][feature] = centered;
                squared += centered * centered;
            }
            deviations[feature] = Math.sqrt(squared / values.length);
            if (deviations[feature] > 0) {
                for (double[] row : standardized) {
                    row[feature] /= deviations[feature];
                }
            } else {
                for (double[] row : standardized) {
                    row[feature] = 0;
                }
            }
        }
        return new Standardization(standardized, scales, means, deviations);
    }

    double[][] restore(double[][] centers) {
        double[][] restored = new double[centers.length][scales.length];
        for (int cluster = 0; cluster < centers.length; cluster++) {
            for (int feature = 0; feature < scales.length; feature++) {
                double scaled = centers[cluster][feature] * deviations[feature] + means[feature];
                restored[cluster][feature] = Math.max(-1, Math.min(1, scaled)) * scales[feature];
            }
        }
        return restored;
    }
}
