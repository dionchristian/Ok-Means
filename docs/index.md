# OK-Means Documentation

Welcome to the OK-Means (Optimized K-Means) clustering algorithm documentation. This project combines K-Means clustering with Simulated Annealing optimization to improve academic performance analysis.

## Table of Contents

1. [Overview](#overview)
2. [Features](#features)
3. [Architecture](#architecture)
4. [Installation](#installation)
5. [Usage](#usage)
6. [Algorithms](#algorithms)
7. [API Reference](#api-reference)
8. [Examples](#examples)
9. [FAQ](#faq)

## Overview

OK-Means is a Java-based clustering application designed to analyze academic performance data. It combines traditional K-Means clustering with Simulated Annealing optimization to avoid local optima and achieve better clustering results.

The application is particularly useful for:
- Grouping students based on academic performance
- Educational data mining
- Performance analysis and categorization
- Outlier detection in academic datasets

## Features

- **Enhanced K-Means**: Combines traditional K-Means with Simulated Annealing optimization
- **Dimensionality Reduction**: Uses PCA for 2D visualization of high-dimensional data
- **Outlier Detection**: Automatically identifies data points that don't fit well in clusters
- **Visual Analytics**: Scatter plot visualization of clustering results
- **Excel/CSV Support**: Reads data from common spreadsheet formats
- **Academic Performance Categorization**: Groups students into performance categories

## Architecture

The system consists of several interconnected modules:

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   GUI Layer     │───▶│  Control Layer   │───▶│  Algorithm Layer│
│ (halamanUtama)  │    │  (DataSender)    │    │ (K_Means, SA)   │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌─────────────────┐
                       │  Data Layer     │
                       │ (DataStore)     │
                       └─────────────────┘
```

### Core Components

- **K_Means**: Implements the core K-Means clustering algorithm
- **Simulated_Annealing**: Provides optimization using simulated annealing
- **PCA**: Performs principal component analysis for dimensionality reduction
- **DataSender**: Manages data flow between components
- **halamanUtama**: Main GUI interface

## Installation

### Prerequisites

- Java 8 or higher
- Maven (recommended) or Ant build system

### Quick Setup

1. Clone the repository
2. Install dependencies (see pom.xml)
3. Build the project
4. Run the main class: `Halaman.halamanUtama`

## Usage

### Basic Usage

1. Launch the application
2. Select an input file (CSV format)
3. Click "Mulai Cluster" to start the clustering process
4. Monitor progress via the progress bar
5. View results in the scatter plot and output.txt file

### Input Data Format

The application expects numeric data in CSV format:
```
Math,Science,English,History
85.5,78.0,92.3,88.1
72.1,65.4,78.9,75.2
...
```

### Output Interpretation

- `output.txt`: Contains detailed clustering results
- Scatter plot: Visual representation of clusters
- Performance categories: "Kurang Baik", "Cukup", "Baik"

## Algorithms

### K-Means Algorithm

The traditional K-Means algorithm is enhanced with:
- Better initialization strategies
- Outlier detection mechanisms
- Convergence optimization

### Simulated Annealing

Optimization parameters:
- Initial temperature: 10000.0
- Cooling rate: 0.995
- Max iterations: 1,000,000

### Principal Component Analysis

Used for:
- Dimensionality reduction
- Data visualization
- Feature extraction

## API Reference

For detailed API documentation, refer to the JavaDoc comments in the source code.

## Examples

See the example data files in the root directory for sample input formats.

## FAQ

### Q: What is the difference between OK-Means and traditional K-Means?
A: OK-Means incorporates Simulated Annealing optimization to avoid local optima and find better cluster configurations.

### Q: How do I determine the optimal number of clusters?
A: The default is 3 clusters, but this can be adjusted in the K_Means class based on your specific requirements.

### Q: What types of data work best with this algorithm?
A: Numeric academic performance data works best. Ensure all values are properly normalized for optimal results.