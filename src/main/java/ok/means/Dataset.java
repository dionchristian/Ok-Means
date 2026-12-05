package ok.means;

import java.util.List;

record Dataset(List<String> features, List<String> ids, double[][] values) {
    Dataset {
        features = List.copyOf(features);
        ids = List.copyOf(ids);
        if (values.length == 0) {
            throw new IllegalArgumentException("Input contains no data rows.");
        }
        if (features.isEmpty() || ids.size() != values.length) {
            throw new IllegalArgumentException("Expected numeric features and one ID per row.");
        }
        for (double[] row : values) {
            if (row.length != features.size()) {
                throw new IllegalArgumentException("All rows must have the same number of features.");
            }
            for (double value : row) {
                if (!Double.isFinite(value)) {
                    throw new IllegalArgumentException("All features must be finite numbers.");
                }
            }
        }
    }
}
