# Algorithm notes

## Clustering objective

Ok-Means standardizes each feature by its mean and population standard deviation. Constant features contribute zero to distance. It minimizes **inertia**, the sum of squared Euclidean distances from rows to their assigned cluster means in standardized space. Lower inertia measures compactness in this space. It does not measure predictive value, student performance, or external clustering accuracy.

All methods start with the same seeded K-means++ initialization and Lloyd's assignment and mean-update steps. If a cluster empties, it receives the farthest eligible point from a cluster that can spare one. A single fit stops when assignments stabilize or after 100 iterations. Reported cluster means are converted back to their original feature units.

| Method | Search |
| --- | --- |
| `kmeans` | Return the initial K-means++ fit. |
| `restarts` | Fit from a new K-means++ initialization on each additional trial and retain the lowest-inertia fit. |
| `anneal` | Replace one randomly selected center in the current fit with a random input point, then refine with Lloyd's algorithm. Always accept a fit with lower or equal inertia as the new current state. Accept uphill moves with probability `exp(-increase / temperature)`. |

Annealing starts with temperature `initial inertia / k` and multiplies it by `0.95` after each trial. It exports the lowest-inertia fit seen across the initial fit and all trials. A zero-inertia fit ends the search early for either multi-trial method.

## Outliers and visualization

A point is flagged if its distance from its assigned mean exceeds its cluster's mean distance by more than two population standard deviations. Clusters with fewer than three points are skipped. This descriptive flag has no effect on the fit.

The desktop view projects standardized rows onto the two leading covariance eigenvectors using JAMA. PCA changes only the displayed coordinates. For one feature, the view places the standardized values along the first axis.

## Compare the methods

Use the same input, cluster count, seed, and preprocessing. For annealing versus random restarts, use the same number of extra trials. A common trial count means the same number of allowed fits, while runtime can differ. For example:

```sh
for method in kmeans restarts anneal; do
  java -jar target/ok-means.jar examples/student-scores.csv \
    --header --id-column 1 --clusters 3 --seed 42 --method "$method" --steps 50
done
```

On your own data, repeat across several seeds and compare final inertia and runtime. Use independent evidence if your application needs conclusions about cluster quality. The example verifies the workflow and illustrates these comparisons. It cannot establish a general advantage for annealing.
