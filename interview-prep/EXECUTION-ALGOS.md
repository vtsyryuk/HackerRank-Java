# Execution algorithms and interview answers

A parent order supplies side, quantity, limits and time constraints. A scheduling policy supplies a cumulative target. ParentExecution owns filled and reserved child quantity. Routing and passive quoting consume their own venue inputs. This keeps timing policy independent of the order state machine and makes the same implementation usable in replay. State belongs to one sequenced owner. A production parent also needs explicit child IDs, multiple-child reservations, replace/cancel acknowledgements and reconciliation.

| Class | Interview answer | Example or follow-up |
| --- | --- | --- |
| Twap | Make cumulative target proportional to elapsed time. Carry rounding into the cumulative target so the last slice can complete the exact order size. | 101 shares over 10 units targets 50 at time 5 and 101 at time 10. Ask whether auctions and lunch breaks count as tradable time. |
| Vwap | Build a cumulative forecast from volume weights. Precompute integer share targets per bucket. Volume and price observations used for benchmarking belong in VwapCalculator. | Weights 2, 0, 3 target 40, 40, 100 for 100 shares. Session curves should be instrument-specific and handle special days and auctions. |
| Pov | Target a fixed share of measured eligible volume. Use integer basis points and clamp to parent size. | 25% of 103 shares targets 25 shares. Agree whether reported volume includes our own prints. If the desired participation is p of total including us and the feed excludes our shares, the equivalent external volume multiplier is p/(1−p). |
| ImplementationShortfall | Balance opportunity risk against impact from trading faster. The example uses a two-segment front-loaded schedule. | Target 75% by midpoint and 100% by the end. A production optimizer estimates volatility, temporary impact and residual risk, and clips by liquidity and urgency. |
| SmartOrderRouter | Choose among eligible quotes by net executable cost. Buy uses price plus fee. Sell maximizes price minus fee. An equal score preserves venue priority. | Extend with depth, explicit availability, fill probability, latency, maker/taker rebates and minimum quantity. Score against quotes fresh enough for the decision. |
| PassiveExecution | Join the near side at a permissible price when the book is valid. | The join policy abstains on crossed or locked books. Discuss queue position, cancel/repost loss, markouts, minimum resting time and adverse selection. |
| Internalization | Cross eligible opposing interest up to the smaller remaining size at an approved benchmark price. | The example floors midpoint to the integer tick for illustration. A live engine needs venue/legal pricing rules, explicit permissions, allocation and conflict policy before eligibility is true. |

## Worked answer on partial fills

> The policy targets 50 shares by time five. The OMS sends a 50-share child and reserves it. After 15 shares fill, 35 are still in flight. If the child closes with 35 canceled, the reservation clears. At time ten, the parent can request 85 shares, subject to its price limit and risk. If the 35 shares are still live, the single-child model waits. A richer version can send additional children only against unreserved capacity.

Order events need idempotency at the venue execution ID boundary. A timeout leaves the original child in doubt until reconciliation. Do not free its reservation merely because the local deadline passed.

## Market impact and backtesting

> My arrival-price benchmark is side-signed and volume weighted. For a buy I compute the fill VWAP less arrival price. To measure full implementation shortfall, add commissions and fees and account for unfilled shares at an agreed end or opportunity price. Then compare policies across liquidity regimes using completion, participation, cost distributions and post-trade markouts.

ExecutionReplay accepts ordered steps with progress, executable size and price. It models immediate-or-cancel behavior, uses the same policy and parent state as the live design, and returns fills, VWAP and executed-share arrival cost. Feed separate buy and sell executable prices, and normalize the progress clock to the policy. The replay's available size is an input assumption. A more realistic model reconstructs queue position and latency, controls for lookahead, and models market impact or capacity with out-of-sample calibration.

## Low-latency design

In live trading I precompute curves, use primitive fixed-point schedule values, bound each handoff and keep I/O out of the sequenced hot path. The simple proportional calculation uses a checked constructor bound so it can multiply safely at runtime. Use bounded elapsed units, such as bucket counts or milliseconds, to make that range explicit. MarketDataMerge pays O(log K) per tick and allocates its working state at merge startup. The teaching order book allocates and boxes IDs and prices, which can dominate at high message rates.

For a deployment decision, benchmark under a declared message distribution, burst size, venue count, depth and modifier mix. Warm up across JVM forks, prebuild inputs, consume outputs, measure allocations per operation and record p50, p99 and p99.9. Use an open-loop load test for queueing and report recovery and worst observed backlog separately. Measure at event ingress, decision, risk completion and egress on the target host. Unit coverage checks correctness paths. It cannot establish a latency SLA.
