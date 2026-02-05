# OK-Means - Optimized K-Means Clustering Algorithm

## Overview

OK-Means is a Java-based clustering application that combines K-Means clustering with Simulated Annealing optimization to improve clustering performance for academic performance analysis of students. The project implements an optimized version of the traditional K-Means algorithm to better group student academic data.

## Features

- **K-Means Clustering**: Traditional K-Means algorithm implementation
- **Simulated Annealing Optimization**: Enhanced clustering through simulated annealing
- **PCA Dimensionality Reduction**: Principal Component Analysis for data visualization
- **Outlier Detection**: Automatic identification of outlier data points
- **Visual Representation**: Scatter plot visualization of clusters
- **Excel Integration**: Support for reading data from Excel files
- **File Export**: Results exported to text files with categorized groups

## Architecture

### Main Components

1. **K_Means Class**: Core K-Means clustering implementation
2. **Simulated_Annealing Class**: Optimization algorithm using simulated annealing
3. **OKMeans Class**: Main orchestrator combining clustering and optimization
4. **PCA Class**: Principal Component Analysis for dimensionality reduction
5. **halamanUtama Class**: Main GUI interface for user interaction
6. **Cluster Class**: Represents individual clusters with centroids and data points
7. **DataStore Class**: Data structure for storing individual data points

### Key Algorithms

- **K-Means Algorithm**: Groups data points into k clusters based on distance to centroids
- **Simulated Annealing**: Optimization technique to avoid local optima and find better cluster configurations
- **Principal Component Analysis (PCA)**: Reduces dimensionality for 2D visualization
- **Outlier Detection**: Identifies data points that don't fit well in any cluster

## Dependencies

The project uses the following external libraries:

- Apache POI (3.17) - For Excel file processing
- JFreeChart - For scatter plot visualization
- JCommon - Supporting library for JFreeChart
- Jama - Matrix manipulation library
- MySQL Connector - For database connectivity (optional)
- AbsoluteLayout - NetBeans GUI layout manager

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/dioncx/Ok-Means.git
   ```

2. Ensure Java 8 or higher is installed

3. Import the project into your IDE (NetBeans recommended)

4. Add the required JAR files from the `Library` folder to your classpath

5. Build and run the project

## Usage

1. Launch the application using `Halaman.halamanUtama`
2. Browse and select a CSV file containing student academic data
3. Click "Mulai Cluster" to begin the clustering process
4. Monitor the progress through the progress bar and temperature indicator
5. View the scatter plot visualization of clusters
6. Check the output.txt file for detailed clustering results

### Input Format

The application expects CSV files with numeric data. Each row represents a student and each column represents an academic attribute (grades, attendance, etc.).

### Output

Results are saved in `output.txt` with:
- Group classification (Kurang Baik, Cukup, Baik)
- Student information with cluster assignments
- Outlier identification

## Technical Details

### Clustering Process

1. **Initialization**: Random assignment of data points to initial clusters
2. **Iteration**: Calculate centroids and reassign points to nearest cluster
3. **Optimization**: Use simulated annealing to find optimal cluster configurations
4. **Outlier Detection**: Identify points that are far from cluster centroids
5. **Visualization**: Generate scatter plots using PCA-reduced dimensions

### Simulated Annealing Parameters

- Initial Temperature: 10000.0
- Cooling Rate (Alpha): 0.995
- Maximum Iterations: 1,000,000
- Minimum Temperature: 0.0001

### Energy Function

The energy function is based on the number of outliers detected, with lower outlier counts indicating better clustering solutions.

## Project Structure

```
OK-Means/
├── src/
│   ├── Halaman/          # GUI components
│   ├── ok/means/         # Core clustering algorithms
│   └── Penyimpanan/      # Data storage classes
├── Library/              # External JAR dependencies
├── dist/                 # Compiled JAR files
├── build/                # Build artifacts
├── nbproject/            # NetBeans project files
├── data*.txt             # Sample data files
└── output.txt            # Output results
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Authors

- **Dion Christian** - Initial work and implementation

## Acknowledgments

- Uses Apache POI for Excel file handling
- JFreeChart for visualization
- Jama for matrix operations
- Based on classical K-Means and Simulated Annealing algorithms