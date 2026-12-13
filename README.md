# HackerRank Java

**Latest on `master`** · [![CI](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml?query=branch%3Amaster) [![CodeQL](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml/badge.svg?branch=master)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml?query=branch%3Amaster)

[Check a pull request](#how-to-verify-a-pull-request) · [All workflow runs](https://github.com/vtsyryuk/HackerRank-Java/actions)

Use JDK 25 and run `./gradlew clean build` to test both modules and enforce
100% line and branch coverage for each. The original exercises compile for
Java 8. The [trading interview exercises](./interview-prep/README.md) target Java 17.

## Interview preparation

- [Spoken script](./interview-prep/PREP-SCRIPT.md)
- [Coding exercises and answers](./interview-prep/CODING-ANSWERS.md)
- [Execution algorithms](./interview-prep/EXECUTION-ALGOS.md)
- [Java technical questions](./interview-prep/JAVA-QUESTIONS.md)

## How to verify a pull request

Open [Pull requests](https://github.com/vtsyryuk/HackerRank-Java/pulls), select your PR and click **Checks**.
Match the run to the latest commit. The badges above track `master`, so they can differ from your PR.

| Check | What to look for |
| --- | --- |
| [CI](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml) | **Build, test and enforce coverage** passed. Both modules must compile, pass their tests and have zero missed lines and branches in JaCoCo. |
| [CodeQL](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml) | **Perform CodeQL Analysis** passed. Review the PR annotations for security findings even when the scan completed successfully. |
| [Dependency Review](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/dependency-review.yml) | The dependency changes passed the configured checks. |
| [SonarCloud](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/sonarcloud.yml) | Open the job and confirm **Run tests, analyze both modules and wait for the quality gate** ran and passed. A missing run or skipped step leaves the quality gate unverified. |

**Coverage and test reports** — Open the CI run's **Summary** for coverage by module.
Under **Artifacts**, download `java-build-reports` for HTML reports, test results and JARs. Reports expire after seven days.

**SonarCloud** — The workflow can finish successfully with the scan skipped when the token is missing.
See [SonarCloud setup](./.github/SONARCLOUD.md) for configuration and troubleshooting.

## Local build and analysis

| Command | Purpose |
| --- | --- |
| `./gradlew clean build` | Build both modules, run all tests and enforce coverage |
| `./gradlew :interview-prep:check` | Run just the trading exercises and their coverage gate |
| `./gradlew clean sonar` | Verify both modules and submit analysis with a configured token |

Viewing a pull request diff? [Browse the original exercise index on GitHub](https://github.com/vtsyryuk/HackerRank-Java/blob/5068bd7b116dceaf9cef03f9d3a3d2346f32833e/interview-prep/README.md).
