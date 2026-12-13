# Java trading technology interview prep

Start with the [spoken prep script](PREP-SCRIPT.md), then use the [coding prompts and answers](CODING-ANSWERS.md), [execution algorithm answers](EXECUTION-ALGOS.md), and [Java technical Q&A](JAVA-QUESTIONS.md).

## Run the solutions and tests

From the repository root, run:

```sh
./interview-prep/verify.sh
```

Requires JDK 17 or newer, Bash, curl, Python 3, and Maven Central access on first run. The script compiles Java 17 bytecode and runs JUnit Jupiter. JaCoCo verifies 100% line and branch coverage across this prep module. Open `interview-prep/build/coverage/index.html` for the per-class report.

| Area | Code |
| --- | --- |
| K-market feeds and recovery | [MarketDataMerge](src/main/java/prep/MarketDataMerge.java), [EventSequencer](src/main/java/prep/EventSequencer.java) |
| Matching and order state | [OrderBook](src/main/java/prep/OrderBook.java), [OrderLifecycle](src/main/java/prep/OrderLifecycle.java) |
| Position and P&L | [Position](src/main/java/prep/Position.java) |
| Concurrency and rate limiting | [SpscRing](src/main/java/prep/SpscRing.java), [SlidingWindowLimiter](src/main/java/prep/SlidingWindowLimiter.java) |
| General data structures | [LruCache](src/main/java/prep/LruCache.java), [RunningMedian](src/main/java/prep/RunningMedian.java), [ArrayExercises](src/main/java/prep/ArrayExercises.java), [DependencyGraph](src/main/java/prep/DependencyGraph.java) |
| Execution | [TWAP](src/main/java/prep/Twap.java), [VWAP](src/main/java/prep/Vwap.java), [POV](src/main/java/prep/Pov.java), [Implementation Shortfall](src/main/java/prep/ImplementationShortfall.java), [Smart Order Router](src/main/java/prep/SmartOrderRouter.java), [Passive Execution](src/main/java/prep/PassiveExecution.java), [Internalization](src/main/java/prep/Internalization.java) |
| Execution state and simulation | [ParentExecution](src/main/java/prep/ParentExecution.java), [ExecutionReplay](src/main/java/prep/ExecutionReplay.java), [VwapCalculator](src/main/java/prep/VwapCalculator.java) |

The prep code lives in its own Java 17 module directory so the legacy Gradle project can retain its existing toolchain. The sequencer, ring, limiter and execution schedules avoid per-call allocation after construction under their documented input and ownership contracts. Matching uses standard Java collections for interview readability. A deployment latency target requires measurements against a specified workload, machine and latency budget.
