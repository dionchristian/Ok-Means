# Contributing

Build and test with a JDK 17 or later and Maven 3.9 or later.

```sh
mvn clean verify
java -jar target/ok-means.jar examples/student-scores.csv --header --id-column 1
```

The maintained sources are in `src/main/java` and the tests are in `src/test/java`. When reporting a clustering result, include the method, cluster count, seed, trial count, and a synthetic or anonymized input that reproduces the result.

See the [user guide](USER_GUIDE.md) for input conventions and the [algorithm notes](ALGORITHM.md) for the clustering and visualization behavior.
