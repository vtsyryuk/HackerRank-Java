[![CI](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml)


# HackerRank Java

Use JDK 25 and run `./gradlew clean build` to test both modules and enforce
100% line and branch coverage for each. The original exercises compile for
Java 8. The [trading interview exercises](interview-prep/README.md) target Java 17.

| Command | Purpose |
| --- | --- |
| `./gradlew :interview-prep:check` | Run just the trading exercises and their coverage gate |
| `./gradlew clean sonar` | Verify both modules and submit analysis with a configured token |

CI publishes per-module coverage summaries, HTML reports and JARs.
See [SonarCloud setup](.github/SONARCLOUD.md) for credentials and quality gate behavior.
