# Changelog

## Unreleased

- Package the maintained desktop app and CLI in one runnable JAR for Java 17+.
- Import CSV, XLS, and XLSX with optional header and ID columns. Export row assignments as CSV.
- Use K-means++ with mean centers, then optionally refine with simulated annealing or random restarts. Preserve the best fit across trials and make results repeatable by seed.
- Show cluster means and a PCA plot. Keep the original academic labels available as an explicit three-cluster option.
- Add a synthetic student-score example and cover clustering, file import, and export with automated tests.

## Original thesis project

- The 2018 prototype provided a NetBeans desktop workflow with clustering, a simulated-annealing experiment, PCA visualization, and a text report.
