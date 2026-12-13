# SonarCloud and coverage

The root Gradle Sonar plugin analyzes both the original exercises and the
`interview-prep` subproject. Each project supplies its own Java classes, test
classpath and JaCoCo XML. There are no coverage exclusions.

## Local checks

Use JDK 25 and run `./gradlew clean build`. Production classes target Java 8
in the root project and Java 17 in the prep module. Tests run on JDK 25.
Each project's `check` task rejects any missed lines or branches. CI archives
the JARs, test results and coverage reports for seven days.

| Module | HTML report |
| --- | --- |
| Legacy exercises | `build/reports/jacoco/test/html/index.html` |
| Interview prep | `interview-prep/build/reports/jacoco/test/html/index.html` |

The corresponding XML file is `jacocoTestReport.xml` next to each HTML folder.
To scan locally, supply `SONAR_TOKEN` through the environment and run
`./gradlew clean sonar`. The scan depends on both checks and waits up to
300 seconds for the server's quality gate.

## GitHub setup

1. Import the GitHub repository into SonarCloud and disable automatic analysis
   so the Gradle scan can supply coverage. Select the organization's quality gate.
2. Set the Actions secret `SONAR_TOKEN` with Execute Analysis permission.
   The default organization is `vtsyryuk` and the project key is
   `vtsyryuk_HackerRank-Java`. Override them with the repository variables
   `SONAR_ORGANIZATION` and `SONAR_PROJECT_KEY` if needed.
3. Set `SONAR_ENABLED=true` to fail when the secret is missing. An unset flag
   runs analysis when a token exists and reports a skip otherwise. An explicit
   `false` pauses analysis. A skipped scan provides no quality gate result.
4. Run **SonarCloud Analysis** on the default branch to establish a baseline.
   Check both module paths and their coverage in the dashboard before requiring
   the gate on pull requests.

Fork and Dependabot pull requests run CI without the SonarCloud secret.
