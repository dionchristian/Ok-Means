# OK-Means Algorithm Documentation

## Introduction

OK-Means (Optimized K-Means) is an enhanced clustering algorithm that combines traditional K-Means clustering with Simulated Annealing optimization to improve the quality of clustering results, particularly for academic performance analysis of students.

## Background

Traditional K-Means clustering suffers from several limitations:
- Sensitivity to initial cluster centers
- Tendency to converge to local optima
- Difficulty in determining optimal number of clusters
- Poor handling of outliers

The OK-Means algorithm addresses these issues by incorporating Simulated Annealing optimization to find better cluster configurations.

## Algorithm Components

### 1. K-Means Implementation

The K-Means component implements the classic Lloyd's algorithm:

```java
void clustering() {
    // Initialize random cluster centers
    // Assign data points to nearest cluster
    // Recalculate cluster centers
    // Repeat until convergence or max iterations
}
```

Key features:
- Calculates Euclidean distances between data points and cluster centroids
- Updates cluster membership based on minimum distance
- Computes new centroids as mean of assigned points
- Includes outlier detection based on distance thresholds

### 2. Simulated Annealing Optimization

The Simulated Annealing component optimizes the clustering process:

```java
do {
    // Generate new solution
    solusiBerikutnya = kemungkinanSolusiBerikutnya(solusi);
    energiSolusiBerikutnya = hitungEnergi(solusiBerikutnya);
    
    // Accept or reject new solution based on probability
    if (acceptNewSolution()) {
        solusi = solusiBerikutnya;
        energi = energiSolusiBerikutnya;
    }
    
    // Cool down temperature
    suhuSekarang = suhuSekarang * alpha;
} while (condition);
```

Parameters:
- Initial Temperature: 10000.0
- Cooling Rate (α): 0.995
- Maximum Iterations: 1,000,000
- Minimum Temperature: 0.0001

### 3. Energy Function

The energy function is the within-cluster Sum of Squared Errors (SSE):
```
Energy = sum over clusters k, sum over points x in C_k of ||x - mean_k||^2
```

Lower energy indicates tighter, better-separated clusters.

### 4. Outlier Detection

Outliers are identified using the formula:
```
If distance(data_point, cluster_mean) > 2 * StandardDeviation(cluster)
Then mark as outlier
```

## PCA Integration

Principal Component Analysis is used to reduce high-dimensional data to 2D for visualization:

1. Compute covariance matrix of the data
2. Perform eigenvalue decomposition
3. Select top 2 principal components
4. Transform data to 2D space for plotting

## Implementation Details

### Data Structures

- **DataStore**: Stores individual data points with ID, values, and status
- **Cluster**: Contains cluster information including centroid and member points
- **DataSender**: Coordinates data flow between components

### Key Methods

#### K_Means Class
- `start()`: Main entry point for clustering
- `clustering()`: Performs the clustering iteration
- `updateCluster()`: Checks for and performs cluster updates
- `hitungJarak()`: Calculates Euclidean distance between points
- `nilaiStandardDeviation()`: Computes standard deviation for outlier detection
- `tandaiOutlier()`: Marks outliers based on distance criteria

#### Simulated_Annealing Class
- `start()`: Main SA loop implementation
- `buatSolusiAwal()`: Creates initial solution
- `kemungkinanSolusiBerikutnya()`: Generates new candidate solution
- `hitungEnergi()`: Computes energy of a solution
- `mulaiScatterPlot()`: Initiates visualization

#### PCA Class
- `getDominantComponents()`: Retrieves principal components
- `getCovariance()`: Computes covariance matrix
- `getMeanAdjusted()`: Adjusts data by mean subtraction

## Visualization

The algorithm provides scatter plot visualization using JFreeChart:
- Different colors represent different clusters
- Black dots represent cluster centroids
- White dots represent outliers
- Labels show percentage of data in each cluster

## Performance Considerations

- The algorithm uses a stopping condition based on temperature threshold
- Large datasets may require adjustment of cooling rate and maximum iterations
- Memory usage increases with number of clusters and data points
- PCA computation can be intensive for high-dimensional data

## Use Cases

The OK-Means algorithm is particularly effective for:
- Academic performance analysis and grouping students
- Customer segmentation
- Market research clustering
- Any scenario where traditional K-Means fails due to poor initialization

## Future Improvements

Potential enhancements include:
- Dynamic cluster number determination
- Alternative distance metrics
- Parallel processing support
- Better visualization options
- Performance optimization for large datasets