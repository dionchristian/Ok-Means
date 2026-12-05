# Third-party software

The runnable Ok-Means JAR includes JFreeChart 1.5.6 under the GNU Lesser General Public License. The JAR includes the license at `META-INF/licenses/jfreechart/licence-LGPL.txt`. [JFreeChart 1.5.6 source](https://repo.maven.apache.org/maven2/org/jfree/jfreechart/1.5.6/jfreechart-1.5.6-sources.jar)

To run Ok-Means with a compatible modified JFreeChart build, build the app and copy its runtime dependencies with `mvn package dependency:copy-dependencies -DincludeScope=runtime`. Replace the JFreeChart JAR in `target/dependency`, then launch with `java -cp "target/original-ok-means.jar:target/dependency/*" ok.means.Main`. On Windows use a semicolon as the classpath separator.

The dependency versions are declared in `pom.xml`. Other included license and notice texts are available in the JAR under `META-INF`.
