# OK-Means User Guide

## Table of Contents
1. [Introduction](#introduction)
2. [Installation](#installation)
3. [Getting Started](#getting-started)
4. [Input Data Format](#input-data-format)
5. [Running the Application](#running-the-application)
6. [Understanding Results](#understanding-results)
7. [Troubleshooting](#troubleshooting)

## Introduction

OK-Means is a Java application that performs optimized clustering of academic performance data using a combination of K-Means and Simulated Annealing algorithms. The application groups students based on their academic performance into categories such as "Kurang Baik", "Cukup", and "Baik".

## Installation

### Prerequisites
- Java 8 or higher
- NetBeans IDE (recommended) or any Java IDE

### Setup
1. Download or clone the repository
2. Open the project in NetBeans IDE
3. Ensure all required libraries are in the Library folder:
   - Apache POI (for Excel files)
   - JFreeChart (for visualization)
   - Jama (for matrix operations)
   - AbsoluteLayout (GUI layout)
4. Build the project

## Getting Started

### Understanding the Algorithm
The OK-Means algorithm combines two approaches:
- **K-Means**: Traditional clustering algorithm
- **Simulated Annealing**: Optimization technique to avoid local optima

This hybrid approach improves clustering quality by optimizing the cluster assignments.

### Key Components
- **Main Interface**: `halamanUtama.java` - GUI for file selection and execution
- **Clustering Engine**: `K_Means.java` - Core clustering implementation
- **Optimization**: `Simulated_Annealing.java` - Optimization using SA
- **Dimensionality Reduction**: `PCA.java` - For visualization purposes
- **Visualization**: `ScatterPlotExample.java` - Charts and graphs

## Input Data Format

The application accepts CSV files with numeric data. Each row represents a student and each column represents an academic attribute.

### Expected Format
```
Grade1,Grade2,Grade3,Attendance,Participation
85.5,78.0,92.3,95,88
72.1,65.4,78.9,80,75
...
```

### Notes
- All values must be numeric
- Missing values should be handled before input
- The first row can contain headers (ignored by the algorithm)
- Each column represents a feature/dimension for clustering

## Running the Application

### Step-by-step Instructions

1. **Launch the Application**
   - Run `Halaman.halamanUtama.main()` to start the GUI

2. **Select Input File**
   - Click "Browse" button
   - Choose a CSV file containing academic data
   - File path will appear in the input field

3. **Start Clustering**
   - Click "Mulai Cluster" button
   - Progress will be shown in the progress bar
   - Temperature indicator shows SA progress

4. **Monitor Progress**
   - Watch the progress bar for completion status
   - Temperature decreases as optimization proceeds
   - Visualizations update during the process

5. **View Results**
   - Check the generated scatter plots
   - Review `output.txt` for detailed results
   - Results show cluster assignments and outliers

## Understanding Results

### Output File (`output.txt`)
The application generates an `output.txt` file with:
- Cluster assignments for each student
- Classification (Kurang Baik, Cukup, Baik)
- Outlier identification
- Statistical information about clusters

### Visualization
- Different colors represent different clusters
- Black dots: Cluster centroids
- White dots: Outliers
- Labels show cluster names and percentages

### Cluster Quality Metrics
- Number of outliers (lower is generally better)
- Cluster compactness
- Separation between clusters

## Troubleshooting

### Common Issues

**Problem**: Application crashes when loading large files
**Solution**: Increase heap size in project properties

**Problem**: Poor clustering results
**Solution**: 
- Check data normalization
- Verify all values are numeric
- Consider preprocessing data to remove outliers

**Problem**: Slow performance
**Solution**: 
- Reduce dataset size temporarily
- Adjust SA parameters (cooling rate, max iterations)

### Error Messages
- "Pemilihan File Bermasalah" - File selection error, ensure file exists and is accessible
- Empty output file - Check input data format and ensure it contains numeric values

## Configuration Options

### Algorithm Parameters
- Number of clusters: Default is 3 (can be modified in K_Means.java)
- Maximum iterations: 100 (adjustable)
- Simulated Annealing parameters: Configurable in Simulated_Annealing.java

### Customization
You can modify:
- Number of clusters
- Distance calculation methods
- Outlier detection thresholds
- Visualization parameters

## Best Practices

- Preprocess data to handle missing values
- Normalize data if features have different scales
- Validate input format before running
- Monitor memory usage with large datasets
- Use appropriate number of clusters for your specific use case