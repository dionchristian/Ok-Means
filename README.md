# OK-Means — Optimized K-Means Clustering with Outlier Detection

> **Ever run into a problem where you've grouped everything neatly, yet inside a group there are still a few data points that just don't fit in?**
>
> **That's an outlier.**

A customer who buys only once a year but spends more than everyone else combined. A sensor that reads normal humidity and normal pressure but an impossible temperature. A transaction that's sorted with "everyday purchases" but happens at 3 AM from a new country. A student who aces two exams and gets 4% on the third.

Each of these *belongs* to a group on paper, but something about it is off. Standard clustering won't tell you that. It quietly puts the point in the nearest group and moves on.

Clustering has a second, quieter problem too: run K-Means twice on the **same data** and you can get **two different answers**, because the random starting points got stuck in a bad spot.

**OK-Means** (*Optimized K-Means*) fixes both:

- 🔥 **Simulated Annealing** moves K-Means out of bad local optima so you get the tightest grouping, not just the first one it found.
- 🎯 **2σ outlier detection** flags points that sit in a cluster but are statistically too far from its center.
- 📉 **PCA** projects data with any number of dimensions down to 2D so you can actually *see* the clusters.
- 📊 **JFreeChart** draws the result as an interactive scatter plot.
- 📝 **Ranked export** writes every group, sorted from lowest to highest, with outliers tagged inline, to `output.txt`.

It works on **any numeric tabular data**: scores, sensor readings, coordinates, spending, latencies, measurements. Any number of rows, any number of columns, any value scale.

---

## Table of Contents

- [Why Plain K-Means Isn't Enough](#why-plain-k-means-isnt-enough)
- [What Can You Use It For?](#what-can-you-use-it-for)
- [How It Works](#how-it-works)
- [Quick Start](#quick-start)
- [Bring Your Own Data](#bring-your-own-data)
- [Worked Examples](#worked-examples)
- [Reading the Results](#reading-the-results)
- [Benchmarks on Bundled Datasets](#benchmarks-on-bundled-datasets)
- [Limitations & Roadmap](#limitations--roadmap)
- [Project Structure](#project-structure)
- [Testing](#testing)
- [Dependencies](#dependencies)
- [Further Documentation](#further-documentation)

---

## Why Plain K-Means Isn't Enough

K-Means is fast, simple, and everywhere. It also has two blind spots.

### 1. The misfit inside a "correct" group

K-Means **must** assign every point to some cluster. There's no "none of the above." So a point that's far from *every* center still gets placed in the closest one, and from the outside it looks like a normal member.

```text
        Cluster A                  Cluster B
     •  •   •                    ◦ ◦  ◦
   •  • ⊕ •  •                 ◦  ◦ ⊕  ◦
     •  •  •                     ◦  ◦ ◦
                                              ✖  ← still labeled "Cluster B",
                                                    but clearly doesn't belong
```

OK-Means measures how spread out each cluster is and flags any member that's more than **2 standard deviations** from its cluster's mean. You still get the group, and you also get a list of the points worth a second look.

### 2. The local-optimum trap

K-Means only moves centers *downhill* from where they start. With an unlucky start it can split one natural group in two and merge two others into one, then stop, convinced it's finished.

```mermaid
flowchart LR
    S["Random start"] --> L["Local optimum (stuck: groups split / merged)"]
    S --> G["Global optimum (tight, natural groups)"]
    L -. "Simulated Annealing lets it climb out" .-> G
```

OK-Means wraps K-Means in **Simulated Annealing (SA)**. While the "temperature" is high, it sometimes accepts a slightly *worse* arrangement so it can get out of a bad valley. As it cools, it gets pickier, and it settles on the arrangement with the lowest **Sum of Squared Errors (SSE)** it saw during the whole run.

---

## What Can You Use It For?

If your data is a table of numbers where each row is "a thing" and each column is "a measurement of that thing," OK-Means can group it and point out the odd ones.

| Domain | Each row is… | Example features | Clusters tell you… | Outliers tell you… |
| --- | --- | --- | --- | --- |
| 🛒 **Customer segmentation** | a customer | recency, frequency, monetary value (RFM) | low / mid / high-value segments | VIP whales, one-time bulk buyers, possible fraud |
| 🌡️ **IoT & sensor monitoring** | a reading or device | temperature, humidity, vibration, voltage | normal operating modes | failing sensors, miscalibration, environment spikes |
| 💳 **Transaction screening** | a transaction | amount, hour of day, items, distance from home | typical spending patterns | suspicious transactions to review |
| 🌐 **Network & server ops** | a host or time window | requests/sec, latency, error rate, bytes out | normal load profiles | DDoS, data exfiltration, misbehaving services |
| 🏭 **Manufacturing QC** | a produced unit | weight, dimensions, cycle time, torque | product grades / batches | defective units, machine drift |
| 🗺️ **Geospatial** | a location | X/Y or lat/long coordinates | hotspots, service regions | isolated sites, data-entry errors |
| 🩺 **Health metrics** | a patient or visit | BMI, blood pressure, glucose, heart rate | risk tiers | unusual profiles that need clinical review |
| 📦 **Sales & inventory** | a product or store | units sold, margin, stock turnover, returns | slow / steady / fast movers | products with odd return rates or demand spikes |
| 🎓 **Academic performance** | a student | assignment, midterm, final scores | performance tiers | students with uneven results (e.g., 95, 100, 7) |

> [!TIP]
> The academic case is where OK-Means started (and where its Indonesian labels come from), but the algorithm doesn't know or care what your columns mean. It only sees numbers.

---

## How It Works

```mermaid
flowchart LR
    A["Your data (CSV / TXT / .xls)"] --> B["K-Means + Simulated Annealing (minimize SSE)"]
    B --> C["2σ Outlier Detection"]
    C --> D["PCA (2D projection)"]
    D --> E["Scatter Plot (JFreeChart)"]
    C --> F["Ranked Groups + Outliers (output.txt)"]
```

### 1. K-Means with Forgy seeding & empty-cluster rescue
[`K_Means`](src/main/java/ok/means/K_Means.java), [`Cluster`](src/main/java/ok/means/Cluster.java)

- Picks `k` distinct rows as starting centers (partial Fisher–Yates shuffle, so no duplicates).
- Assigns each row to the nearest cluster mean by Euclidean distance, then recalculates both the cluster **mean** and the **centroid** (the real member closest to that mean).
- If a cluster ever ends up empty (and there are at least `k` rows), it takes the farthest point from a cluster with more than one member, so you always get `k` real groups.

### 2. Simulated Annealing optimization
[`Simulated_Annealing`](src/main/java/ok/means/Simulated_Annealing.java)

| Parameter | Value | Meaning |
| --- | --- | --- |
| `T0` | `10000.0` | Starting temperature (very exploratory) |
| `alpha` | `0.995` | Geometric cooling factor per step |
| `Tmin` | `0.0001` | Stop temperature |
| `maksIterasi` | `1,000,000` | Safety cap |
| **Effective steps** | **≈ 3,675** | Iterations until `T < Tmin` |

- **Energy** = within-cluster SSE: $\sum_{k}\sum_{x \in C_k} \lVert x - \mu_k \rVert^2$
- **Neighbor move:** deep-copies the current means (the active solution is never changed in place), then either nudges one cluster's mean with Gaussian noise that shrinks as it cools (clamped to each feature's min/max), or, while it's still hot, occasionally re-seeds that mean to a random data point.
- **Scale-invariant acceptance:** the Metropolis criterion is normalized by the dataset's initial SSE, so the cooling schedule behaves the same whether your values are in `[0, 1]`, `[0, 100]`, or `[0, 1,000,000]`. You don't need to retune anything for data with large values like coordinates or currency.
- **Keeps the best, not the last:** the lowest-SSE solution found during the whole run (`solusiTerbaik`) is the one written back, not wherever the walk happened to end.

### 3. 2σ outlier detection
[`K_Means.tandaiOutlier`](src/main/java/ok/means/K_Means.java)

For each cluster `i`:

1. Compute every member's Euclidean distance to the cluster mean, $d(x, \mu_i)$.
2. Compute the population standard deviation of those distances, $\sigma_i$.
3. Flag any member with $d(x, \mu_i) > 2\sigma_i$ as an **Outlier**.

Each cluster gets its **own** threshold, so a naturally loose cluster doesn't produce false alarms and a tight cluster still catches small deviations.

### 4. PCA projection & visualization
[`PCA`](src/main/java/ok/means/PCA.java), [`ScatterPlotExample`](src/main/java/ok/means/ScatterPlotExample.java)

- Builds the sample covariance matrix (returns `0.0` for single-row input), takes the **column** eigenvectors from Jama's `EigenvalueDecomposition`, sorts them by eigenvalue (duplicates kept), and projects onto at most 2 components.
- Shows an interactive scatter plot with members, centroids, outliers, and each cluster's share of the data. Rendering uses EDT-safe snapshots and is skipped automatically in headless mode.
- [`K_Means.cetakGambar(int, File)`](src/main/java/ok/means/K_Means.java) exports a padded PNG, even when mean-centered PCA coordinates are negative.

### 5. Ranked export
[`OKMeans`](src/main/java/ok/means/OKMeans.java)

- Ranks clusters by the **average of their attribute means**, from lowest to highest, using an index sort (`Integer[] clusterOrder`) so labels can't drift through array aliasing.
- Writes every member under its group heading, tags outliers inline, and saves the file as UTF-8 to `output.txt` (or to a custom `File` via `new OKMeans(dataStore, outputFile)`).

---

## Quick Start

### Prerequisites
- **Java 11+**
- **Apache Maven 3.x**

### Clone, test, build, run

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
1. Click **Browse**. The dialog opens in your current directory and shows `.csv`, `.txt`, and `.xls` files.
2. Pick a dataset: one of the bundled samples, or your own.
3. Click **Mulai Cluster** ("Start Clustering").
4. Watch the progress bar and temperature indicator as Simulated Annealing cools.
5. Look at the scatter plots that pop up as better solutions are found.
6. Open `output.txt` in the working directory for the ranked groups and flagged outliers.

> [!IMPORTANT]
> `output.txt` is written to the **current working directory**. Launch the JAR from a folder where you're fine with that file appearing.

---

## Bring Your Own Data

### Option A: CSV / TXT (easiest)

- One row per item, one numeric column per feature, comma-separated.
- An optional header row is detected and skipped automatically.
- A UTF-8 BOM and blank lines are handled.
- Every row must have the same number of columns (otherwise you get a clear error).
- Rows are identified by their **1-based row number** in the output.

**Customer segmentation (RFM):**
```csv
recency_days,orders_per_year,total_spend
12,24,1850.50
200,1,45.00
7,52,6120.75
365,1,12999.00
```

**Server metrics:**
```csv
req_per_sec,p95_latency_ms,error_rate_pct,mb_out
420,85,0.2,12.4
455,92,0.3,13.1
430,88,0.2,12.9
470,1900,14.5,310.0
```

**Sensor readings (no header is fine too):**
```csv
21.4,45.2,1013.1
21.9,44.8,1012.7
22.1,46.0,1013.4
85.0,45.5,1012.9
```

### Option B: Excel 97–2003 (`.xls`) with your own IDs

Use this when you want **real identifiers** (customer IDs, SKUs, device names, student numbers) in the output instead of row numbers.

| Column 0 (ID) | Column 1 | Column 2 | … | Column N |
| --- | --- | --- | --- | --- |
| `CUST-0001` | 12 | 24 | … | 1850.50 |
| `CUST-0002` | 200 | 1 | … | 45.00 |
| `sensor-eu-07` | 21.4 | 45.2 | … | 1013.1 |
| `3411141001` | 74 | 81 | … | 79 |

- Column 0 can be text or a number (large numeric IDs like `3411141001` are printed exactly, not in scientific notation).
- Columns `1..N` must be numeric.
- An optional header row and blank rows are skipped.

> [!NOTE]
> `.xlsx` (Excel 2007+) is rejected with a clear message. In Excel, use **Save As → Excel 97–2003 Workbook (.xls)** or **CSV**.

### Preparing your data: a checklist

- ✅ **Numeric only.** Encode categories yourself (e.g., one-hot or ordinal) or drop them.
- ✅ **Similar scales across columns.** Distance is raw Euclidean, so a column ranging 0–1,000,000 will dominate one ranging 0–5. If your features use different units, **standardize them first** (z-score or min–max) before loading. See [Limitations](#limitations--roadmap).
- ✅ **Direction matters for labels.** Groups are ranked by their average feature value. If "higher = better" doesn't hold for every column (e.g., latency or error rate), flip those columns (e.g., `max - x`) so the Low → High ranking means what you expect.
- ✅ **No missing values.** Fill or drop empty cells first.

---

## Worked Examples

### Example 1: 300 students × 3 scores (`data3.txt` / `Pengelompokan.xls`)

Three tiers come out clearly:

| Tier (output label) | Members | Mean per attribute | Average |
| --- | --- | --- | --- |
| Low (*Kelompok Kurang Baik*) | 65 | `[26.2, 17.9, 22.7]` | ≈ 22.3 |
| Mid (*Kelompok Cukup*) | 93 | `[78.0, 34.6, 38.3]` | ≈ 50.3 |
| High (*Kelompok Baik*) | 142 | `[45.1, 74.9, 79.0]` | ≈ 66.3 |

And **3 of 300 (1%)** are flagged as outliers:

- **#184 `[4.0, 48.0, 58.0]`** — placed in Low, but two of the three scores are mid-range.
- **#264 `[95.0, 100.0, 7.0]`** — near-perfect on two, nearly zero on the third.
- **#173 `[34.0, 100.0, 4.0]`** — swings between the extremes.

Plain K-Means would have counted all three as typical members of their tier.

### Example 2: 81 points in 2D (`data2.txt`)

A clean, grid-like dataset. OK-Means finds three groups of exactly **27 / 27 / 27** with centers around `(20, 21.5)`, `(20, 93.3)`, and `(90, 93.3)`, and **0 outliers**. Well-separated data shouldn't produce false alarms, and here it doesn't.

### Example 3: 5,000 coordinates (`data.txt`)

Values in the hundreds of thousands (it looks like projected map coordinates). The scale-invariant SA needs no tuning. It splits the points into regions of **1,939 / 1,338 / 1,723** with centers around `(276k, 586k)`, `(740k, 683k)`, and `(608k, 246k)`, and finishes in about 10 seconds.

---

## Reading the Results

### Example `output.txt`

```text
Kelompok Kurang Baik
Mahasiswa dengan NIM : 6 dengan isi : [20.0, 0.0, 6.0]
Mahasiswa dengan NIM : 8 dengan isi : [28.0, 9.0, 19.0]
...
Mahasiswa dengan NIM : 184 dengan isi : [4.0, 48.0, 58.0] Outlier

Kelompok Cukup
...
Mahasiswa dengan NIM : 264 dengan isi : [95.0, 100.0, 7.0] Outlier

Kelompok Baik
...
Mahasiswa dengan NIM : 173 dengan isi : [34.0, 100.0, 4.0] Outlier
```

### Translating the labels

The output text comes from the project's academic origins (Indonesian). Read it generically:

| Output text | Generic meaning |
| --- | --- |
| `Kelompok Kurang Baik` | **Group 1: lowest** average feature values |
| `Kelompok Cukup` | **Group 2: middle** |
| `Kelompok Baik` | **Group 3: highest** |
| `Mahasiswa dengan NIM : X` | **Item with ID X** (row number for CSV/TXT, column 0 for `.xls`) |
| `dengan isi : [...]` | **with values [...]** (the row's features) |
| `Outlier` | **Flagged:** more than 2σ from its group's mean |

### What to do with an outlier

An outlier isn't automatically an error. It means *"look at this one."* Common outcomes:

1. **Data error.** A typo, unit mix-up, or broken sensor. Fix it or remove it.
2. **Real but rare.** A VIP customer or an unusually strong performer. Handle it separately.
3. **Signal.** Fraud, an attack, a defect, a student who needs help. This is usually why you ran the analysis.
4. **A missing group.** Several outliers that look alike may mean the data needs another cluster.

---

## Benchmarks on Bundled Datasets

Measured with the shaded JAR on Java 21, headless, one run each (SA is stochastic, so exact numbers vary slightly between runs):

| Dataset | Rows × Features | Value range | Cluster sizes | Outliers | Runtime |
| --- | --- | --- | --- | --- | --- |
| `data2.txt` | 81 × 2 | 0 – 100 | 27 / 27 / 27 | 0 | ~0.06 s |
| `data1.txt` | 300 × 2 | 0 – 100 | 107 / 70 / 123 | 1 | ~0.5 s |
| `data3.txt` | 300 × 3 | 0 – 100 | 142 / 93 / 65 | 3 | ~0.5 s |
| `data.txt` | 5,000 × 2 | ~10⁵ – 10⁶ | 1,939 / 1,338 / 1,723 | 0 | ~9.6 s |

Runtime grows roughly linearly with the number of rows, because each of the ~3,675 SA steps runs one K-Means pass. GUI rendering adds some time on top.

### Sample files in this repository

| File | Description |
| --- | --- |
| `Pengelompokan.xls` / `Pengelompokan 2.xls` | 300 records with IDs (`3411141001`–`3411141300`) + 3 numeric attributes |
| `data3.txt` | The same 300 × 3 matrix, without IDs |
| `data1.txt` | 300 × 2 sample dataset |
| `data2.txt` | 81 × 2 grid-like clusters |
| `data.txt` | 5,000 × 2 large-value coordinate dataset |
| `Test Data.xlsx` / `Weka data2.arff` | Reference files only (not loaded by the GUI) |

---

## Limitations & Roadmap

What's already flexible vs. what's still fixed in code:

| Aspect | Status |
| --- | --- |
| Number of features (columns) | ✅ Any |
| Number of rows | ✅ Any (≥ `k`); tested to 5,000 |
| Value scale | ✅ Any; SA is scale-invariant |
| IDs | ✅ Text or numeric (`.xls` column 0) or row numbers |
| Input formats | ✅ CSV, TXT, `.xls` · ❌ `.xlsx`, `.arff` |
| Number of clusters `k` | ⚠️ Fixed at **3** (`jumlahCluster` in `K_Means.java`), not exposed in the GUI |
| Output labels & GUI title | ⚠️ Academic/Indonesian wording, hardcoded |
| Feature scaling | ⚠️ None built in; standardize differently scaled features yourself |
| Group ranking | ⚠️ By average of feature means; assumes "higher = better" for every column |
| Categorical features | ❌ Not supported (numeric only) |
| Outlier threshold | ⚠️ Fixed at 2σ |

**Roadmap ideas:**
- [ ] Configurable `k` in the GUI, plus an elbow/silhouette helper to suggest one
- [ ] Generic, configurable group labels and a neutral GUI title
- [ ] Optional z-score / min–max normalization toggle
- [ ] Configurable outlier threshold (e.g., 1.5σ, 2σ, 3σ)
- [ ] `.xlsx` support and CSV export of results (with cluster ID and outlier flag columns)
- [ ] Command-line mode for scripting and batch jobs

Contributions welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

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

The suite runs headless through Maven Surefire (`-Djava.awt.headless=true`) and writes all temporary output into JUnit `TemporaryFolder` directories, so your working tree stays clean. **26 tests:**

- **`ClusterTest`** (3): closest-point centroid selection, empty-cluster reset, Euclidean distance.
- **`PCATest`** (4): $\Sigma v = \lambda v$ verification, descending order, duplicate eigenvalue preservation, single-row covariance guard, `toString()`.
- **`KMeansTest`** (8): convergence & SSE, empty-cluster rescue, 2σ outlier detection, per-dimension standard deviation, `daftarNama` / fallback IDs, negative `getMinMax`, 1D PCA clamping, headless PNG export via `cetakGambar`.
- **`OKMeansTest`** (5): SA neighbor non-mutation, global-optimum recovery from a local-optimum trap + `solusiTerbaik` persistence, 5-attribute end-to-end ranking & outlier tagging, fallback IDs, zero-variance / tied-mean edge case.
- **`DataLoadingTest`** (6): headerless & BOM/header/blank-line CSV, inconsistent-column rejection, synthetic `.xls` with numeric/string IDs, real `Pengelompokan.xls` end-to-end, stale `daftarNama` reset when switching from `.xls` to CSV, `.xlsx` rejection.

---

## Dependencies

Managed in [`pom.xml`](pom.xml) (Java 11 bytecode via `--release 11`):

- **Apache POI** `3.17`: reads legacy Excel (`.xls`) workbooks
- **JFreeChart** `1.0.19` (+ JCommon `1.0.23`): interactive scatter plots
- **Jama** `1.0.3`: covariance and eigenvalue decomposition for PCA
- **JUnit 4** `4.13.2` (test scope): unit and integration tests

---

## Further Documentation

- [ALGORITHM.md](ALGORITHM.md): the clustering, SA, outlier, and PCA math in detail
- [USER_GUIDE.md](USER_GUIDE.md): step-by-step usage guide
- [CONTRIBUTING.md](CONTRIBUTING.md): development setup and contribution guidelines
- [CHANGELOG.md](CHANGELOG.md): release history
- [LICENSE](LICENSE): MIT License

---

## Author & License

- **Dion Christian**: original author & implementation

Licensed under the [MIT License](LICENSE).