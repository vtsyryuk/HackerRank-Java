# HackerRank Java

[![CI](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml/badge.svg)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/ci.yml)
[![Coverage target](https://img.shields.io/badge/coverage%20target-100%25-brightgreen.svg)](#ci-status)
[![CodeQL](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml/badge.svg)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml)
[![Dependency Review](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/dependency-review.yml/badge.svg)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/dependency-review.yml)
[![SonarCloud workflow](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/sonarcloud.yml/badge.svg)](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/sonarcloud.yml)

Java 8 HackerRank solutions and [Java 17 trading interview exercises](./interview-prep/README.md).
Both modules build with JDK 25.

<!-- ci-status:start -->
## CI Status

| Build | Line Coverage | Branch Coverage | Instruction Coverage | Workflow Run |
| --- | ---: | ---: | ---: | --- |
| ✅ Passing | 100.00% | 100.00% | 100.00% | [#11](https://github.com/vtsyryuk/HackerRank-Java/actions/runs/49078342799) |

[PR #4](https://github.com/vtsyryuk/HackerRank-Java/pull/4) · `68c4c0c` · Coverage from local JaCoCo reports for both modules.
<!-- ci-status:end -->

[CodeQL](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/codeql.yml) · [Dependency Review](https://github.com/vtsyryuk/HackerRank-Java/actions/workflows/dependency-review.yml) · [SonarCloud quality gate](https://sonarcloud.io/dashboard?id=vtsyryuk_HackerRank-Java) · [SonarCloud setup](./.github/SONARCLOUD.md)

## Interview preparation

- [Spoken script](./interview-prep/PREP-SCRIPT.md)
- [Coding exercises and answers](./interview-prep/CODING-ANSWERS.md)
- [Execution algorithms](./interview-prep/EXECUTION-ALGOS.md)
- [Java technical questions](./interview-prep/JAVA-QUESTIONS.md)

## Local build and analysis

| Command | Purpose |
| --- | --- |
| `./gradlew clean build` | Build both modules, run all tests and enforce coverage |
| `./gradlew :interview-prep:check` | Run just the trading exercises and their coverage gate |
| `./gradlew clean sonar` | Verify both modules and submit analysis with a configured token |
