# OK-Means — Optimized K-Means Clustering

> **Ever run into a problem where you've grouped everything neatly, yet inside a group there are still a few data points that just don't fit in?**
>
> **That's an outlier.**

Now imagine a second headache right next to it: you run K-Means twice on the exact same dataset and get **two completely different groupings**—just because the random starting points got stuck in a bad neighborhood.

**OK-Means** (*Optimized K-Means*) is a Java desktop application built to tackle both problems for **student academic performance analysis**. It pairs **K-Means clustering** with **Simulated Annealing** to escape bad local optima, flags statistical misfits with **2σ outlier detection**, projects high-dimensional scores down to 2D with **PCA**, plots the result with **JFreeChart**, and exports ranked performance tiers (*Kurang Baik*, *Cukup*, *Baik*) straight to `output.txt`.

---

## Why Plain K-Means Isn't Enough

Standard K-Means is fast, simple, and famous—but it comes with two blind spots:

### 1. The Misfit Inside a "Correct" Group (Outliers)
K-Means *must* assign every single data point to its nearest cluster. There is no "none of the above" bucket.

Take a real run on the bundled 300-student dataset (`data3.txt` / `Pengelompokan.xls`). Three clear performance tiers emerge with average scores around **22.26**, **50.28**, and **66.30**. Everything looks tidy—until you look closer:

- Student #184 scored **`[4.0, 48.0, 58.0]`** — pulled into *Kurang Baik*, even though two of their scores sit near the middle tier.
- Student #264 scored **`[95.0, 100.0, 7.0]`** — aced two metrics and bombed the third, landing awkwardly inside *Cukup*.
- Student #173 scored **`[34.0, 100.0, 4.0]`** — swung wildly between extremes, buried inside *Baik*.

Without outlier detection, those lopsided profiles vanish into the crowd. OK-Means catches them automatically whenever a point lands more than **2 standard deviations** from its cluster's mean—flagging **3 genuine outliers out of 300** (1%) instead of pretending every student is average for their group.

### 2. The Local-Optimum Trap
Because K-Means only moves centroids downhill from their random starting spots, an unlucky initialization can split one natural group in half while merging two separate groups together—and stop there forever.

OK-Means wraps K-Means in **Simulated Annealing**, letting the optimizer occasionally accept a slightly worse move while "temperature" is high so it can hop out of poor valleys, then gradually cooling down to lock in the tightest clustering (lowest within-cluster Sum of Squared Errors, or **SSE**).

---

## How It Works

```mermaid
flowchart LR
    A["CSV / TXT / Excel (.xls)"] --> B["Simulated Annealing + K-Means (Minimize SSE)"]
    B --> C["2σ Outlier Detection"]
    C --> D["PCA (2D Projection)"]
    D --> E["Scatter Plot (JFreeChart)"]
    C --> F["Ranked Export (output.txt)"]
```

1. **K-Means with Forgy Seeding & Empty-Cluster Rescue** ([`K_Means`](src/main/java/ok/means/K_Means.java), [`Cluster`](src/main/java/ok/means/Cluster.java))
   - Picks `k = 3` distinct initial seed points via partial Fisher-Yates shuffle.
   - Assigns each student to the nearest cluster mean (Euclidean distance) and recalculates both the cluster `means` and the closest representative member point (`centroid`).
   - If a cluster ever runs empty (while `N >= k`), rescues it by pulling in the farthest point from a cluster with more than one member.

2. **Simulated Annealing Optimization** ([`Simulated_Annealing`](src/main/java/ok/means/Simulated_Annealing.java))
   - Starts at `T0 = 10000.0`, cools geometrically by `alpha = 0.995`, and stops at `Tmin = 0.0001` (or `maksIterasi = 1,000,000`) — roughly **3,675 iterations**.
   - **Neighbor generation**: Deep-copies the current cluster means (never mutating the active solution), then either perturbs one cluster's mean with log-temperature-scaled Gaussian noise clamped to feature bounds, or occasionally re-seeds it to a random data point at high temperature.
   - **Scale-invariant acceptance**: Uses the Metropolis criterion scaled to the dataset's initial energy (`SSE`), so the cooling schedule behaves consistently whether your values are in `[0, 1]`, `[0, 100]`, or `[0, 1,000,000]`.
   - **Energy function**: Within-cluster Sum of Squared Errors (SSE), minimizing `sum_k sum_{x in C_k} ||x - mean_k||^2`.
   - Persists the true best solution (`solusiTerbaik`) back to `DataSender` after cooling completes—not merely the last visited candidate.

3. **2σ Outlier Detection** ([`K_Means.tandaiOutlier`](src/main/java/ok/means/K_Means.java))
   - For each cluster `i`, computes the cluster's population standard deviation of Euclidean distances to its mean (`stdDev_i`).
   - Flags any point with `distance(x, mean_i) > 2.0 * stdDev_i` as an `Outlier` and records it in `dataStore.outlier`.

4. **PCA 2D Projection & Visualization** ([`PCA`](src/main/java/ok/means/PCA.java), [`ScatterPlotExample`](src/main/java/ok/means/ScatterPlotExample.java))
   - Builds the sample covariance matrix (safely returning `0.0` for single-row inputs), extracts **column** eigenvectors from Jama's `EigenvalueDecomposition`, preserves duplicate eigenvalues via `List` sorting, and projects data into at most 2 principal components (`Math.min(2, numComponents)`).
   - Displays an interactive JFreeChart scatter plot with cluster centroids, outliers, and cluster percentages using EDT-safe snapshots (automatically skipped in headless mode).
   - Also provides [`K_Means.cetakGambar(int, File)`](src/main/java/ok/means/K_Means.java) to export a padded, cross-platform PNG even when mean-centered PCA coordinates are negative.

5. **Automatic Performance Tier Ranking** ([`OKMeans`](src/main/java/ok/means/OKMeans.java))
   - Sorts clusters by ascending average attribute mean using index sorting (`Integer[] clusterOrder`) so labels never drift due to in-place array aliasing:
     - Lowest mean → **Kelompok Kurang Baik**
     - Middle mean → **Kelompok Cukup**
     - Highest mean → **Kelompok Baik**
   - Works with any number of numeric attributes (not hardcoded to 3) and exports UTF-8 results to `output.txt` (or a custom `File` via `new OKMeans(dataStore, outputFile)`).

---

## Quick Start

### Prerequisites
- **Java 11** or higher
- **Apache Maven** 3.x

### Clone, Test, Build, and Run

```bash
git clone https://github.com/dionchristian/Ok-Means.git
cd Ok-Means

# Run all 26 unit and integration tests (headless)
mvn test

# Build the self-contained shaded JAR
mvn package

# Launch the desktop GUI
java -jar target/ok-means-1.0.0.jar
```

### Using the GUI
1. Click **Browse** (opens in your current working directory, filtered to `.csv`, `.txt`, and `.xls`).
2. Pick a dataset—try the bundled `Pengelompokan.xls` (with NIMs) or `data3.txt` (numeric only).
3. Click **Mulai Cluster**.
4. Watch the progress bar and temperature indicator while Simulated Annealing cools.
5. Inspect the JFreeChart scatter plot windows as improved solutions are discovered.
6. Open `output.txt` in the working directory for the ranked student groups and flagged outliers.

---

## Input Formats & Bundled Sample Data

| Format | Structure | Notes |
| --- | --- | --- |
| **CSV / TXT** (`.csv`, `.txt`) | Numeric columns separated by commas (`attr1,attr2,...`) | UTF-8; strips optional BOM; skips blank lines and optional header row; validates consistent column counts; uses 1-based row numbers as IDs. |
| **Excel 97–2003** (`.xls`) | Column 0 = student ID / NIM, Columns `1..N` = numeric attributes | Skips blank rows and optional header row; handles both numeric NIMs (e.g. `3411141001`) and text IDs via Apache POI `DataFormatter`. |

> **Note:** OOXML `.xlsx` files are explicitly rejected with a clear error message—save as `.xls`, `.csv`, or `.txt`.

### Sample Files in This Repository
| File | Description |
| --- | --- |
| `Pengelompokan.xls` / `Pengelompokan 2.xls` | 300 student records with NIMs (`3411141001`–`3411141300`) and 3 numeric score attributes |
| `data3.txt` | The same 300 × 3 numeric student score matrix without NIMs |
| `data1.txt` | 299 × 2 numeric sample dataset |
| `data2.txt` | 80 × 2 compact 2D clustering sample |
| `data.txt` | 4,999 × 2 larger 2D coordinate dataset |
| `Test Data.xlsx` / `Weka data2.arff` | Reference datasets (not directly loaded by the GUI) |

---

## Example Output (`output.txt`)

Running OK-Means on `data3.txt` (300 rows, 3 attributes, no `daftarNama` provided) produces ranked groups with fallback 1-based IDs and tags outliers inline:

```text
Kelompok Kurang Baik 
Mahasiswa dengan NIM : 6 dengan isi : [20.0, 0.0, 6.0]
Mahasiswa dengan NIM : 8 dengan isi : [28.0, 9.0, 19.0]
Mahasiswa dengan NIM : 10 dengan isi : [17.0, 27.0, 27.0]
Mahasiswa dengan NIM : 20 dengan isi : [27.0, 6.0, 9.0]
...
Mahasiswa dengan NIM : 184 dengan isi : [4.0, 48.0, 58.0] Outlier

Kelompok Cukup 
...
Mahasiswa dengan NIM : 264 dengan isi : [95.0, 100.0, 7.0] Outlier

Kelompok Baik 
...
Mahasiswa dengan NIM : 173 dengan isi : [34.0, 100.0, 4.0] Outlier
```

When loading `Pengelompokan.xls`, real student NIMs (`3411141001`–`3411141300`) are printed directly instead of row numbers.

---

## Project Structure

```text
Ok-Means/
├── src/
│   ├── main/java/
│   │   ├── Halaman/
│   │   │   ├── halamanUtama.java       # Swing GUI + CSV/.xls loaders + SwingWorker
│   │   │   └── halamanUtama.form       # NetBeans form definition
│   │   ├── Penyimpanan/
│   │   │   └── DataSender.java         # Shared data transfer object
│   │   └── ok/means/
│   │       ├── OKMeans.java            # Orchestrator, cluster ranking, output.txt export
│   │       ├── Simulated_Annealing.java# SA optimizer, neighbor perturbation, SSE energy
│   │       ├── K_Means.java            # K-Means, empty-cluster rescue, 2σ outliers, PNG export
│   │       ├── Cluster.java            # Cluster mean & closest-member centroid calculation
│   │       ├── DataStore.java          # Individual data point model
│   │       ├── PCA.java                # Covariance & column-eigenvector PCA via Jama
│   │       └── ScatterPlotExample.java # JFreeChart 2D scatter plot frame
│   └── test/java/
│       ├── Halaman/
│       │   └── DataLoadingTest.java    # 6 CSV & .xls loading tests
│       └── ok/means/
│           ├── ClusterTest.java        # 3 mean/centroid/distance tests
│           ├── PCATest.java            # 4 eigen equation & edge-case tests
│           ├── KMeansTest.java         # 8 clustering, rescue, outlier, stdDev & PNG tests
│           └── OKMeansTest.java        # 5 SA & end-to-end OKMeans tests
├── docs/                               # Additional project docs
├── pom.xml                             # Maven build, compiler release 11, shade config
└── data*.txt / Pengelompokan*.xls      # Sample datasets
```

---

## Testing

The test suite runs headless via Maven Surefire (`-Djava.awt.headless=true`) and writes temporary outputs inside JUnit `TemporaryFolder` directories so your working tree stays clean:

- **`ClusterTest`** (3): closest-point centroid selection, empty-cluster reset, Euclidean distance.
- **`PCATest`** (4): $\Sigma v = \lambda v$ verification, descending order, duplicate eigenvalue preservation, single-row covariance guard, `toString()`.
- **`KMeansTest`** (8): convergence & SSE, empty-cluster rescue, 2σ outlier detection, per-dimension standard deviation, `daftarNama` / fallback IDs, negative `getMinMax`, 1D PCA clamping, headless PNG export via `cetakGambar`.
- **`OKMeansTest`** (5): SA neighbor non-mutation, global-optimum recovery on a local-optimum trap + `solusiTerbaik` persistence, 5-attribute end-to-end ranking & outlier tagging, fallback IDs, zero-variance / tied-mean edge case.
- **`DataLoadingTest`** (6): headerless & BOM/header/blank-line CSV, inconsistent-column rejection, synthetic `.xls` with numeric/string IDs, real `Pengelompokan.xls` end-to-end with `OKMeans`, stale `daftarNama` reset when switching from `.xls` to CSV, `.xlsx` rejection.

---

## Dependencies

All dependencies are managed in [`pom.xml`](pom.xml) (Java 11 bytecode via `--release 11`):

- **Apache POI** (`3.17`) — Reading legacy Excel (`.xls`) workbooks
- **JFreeChart** (`1.0.19`, with JCommon `1.0.23`) — Interactive scatter plot visualization
- **Jama** (`1.0.3`) — Matrix covariance and eigenvalue decomposition for PCA
- **JUnit 4** (`4.13.2`, test scope) — Unit and integration testing

---

## Further Documentation

- [ALGORITHM.md](ALGORITHM.md) — Detailed breakdown of the clustering, SA, outlier, and PCA math
- [USER_GUIDE.md](USER_GUIDE.md) — Step-by-step usage guide
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup and contribution guidelines
- [CHANGELOG.md](CHANGELOG.md) — Release history
- [LICENSE](LICENSE) — MIT License

---

## Author & License

- **Dion Christian** — Original author & implementation

Licensed under the [MIT License](LICENSE).