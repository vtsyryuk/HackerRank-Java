[![CI](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml)

# HackerRank Java

Use JDK 25 and run `./gradlew clean build` to test both modules and enforce
100% line and branch coverage for each. The original exercises compile for
Java 8. The [trading interview exercises](./interview-prep/README.md) target Java 17.

## Interview preparation

- [Spoken script](./interview-prep/PREP-SCRIPT.md)
- [Coding exercises and answers](./interview-prep/CODING-ANSWERS.md)
- [Execution algorithms](./interview-prep/EXECUTION-ALGOS.md)
- [Java technical questions](./interview-prep/JAVA-QUESTIONS.md)

## Build and analysis

| Command | Purpose |
| --- | --- |
| `./gradlew :interview-prep:check` | Run just the trading exercises and their coverage gate |
| `./gradlew clean sonar` | Verify both modules and submit analysis with a configured token |

CI publishes per-module coverage summaries, HTML reports and JARs.
See [SonarCloud setup](./.github/SONARCLOUD.md) for credentials and quality gate behavior.

Viewing a pull request diff? [Browse the original exercise index on GitHub](https://github.com/vtsyryuk/HackerRank-Java/blob/5068bd7b116dceaf9cef03f9d3a3d2346f32833e/interview-prep/README.md).
