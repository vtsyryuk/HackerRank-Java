# Spoken interview prep

## 60-second introduction

> I design electronic trading systems. My focus is deterministic sequencing and recovery, real-time position and risk, and execution across venues. I start with the business decision the system must support, then define what must be ordered, durable and measurable. I use replay tests and tail latency measurements to verify that optimizations preserve those guarantees.

## Live coding, 45 minutes

| Time | Say and do |
| --- | --- |
| 0–5 min | “I'll restate the contract. What is the ordering key? Are IDs globally unique or unique per session? What happens on duplicate, gap, or full capacity?” Write a normal example and one adversarial example. |
| 5–10 min | “I'll pick the smallest state that preserves the invariant.” Sketch structures, complexity and ownership before coding. |
| 10–25 min | Build the core path. Write down the commit point for each state transition. Keep time, side effects and I/O out of the core. |
| 25–35 min | Run normal, boundary and failure cases. Explain what a retry does if an operation has already applied. |
| 35–45 min | Explain the first production bottleneck, test it under burst load, then discuss recovery and observability. |

## If the interviewer starts with the K-way market-data problem

> I have K feeds sorted by timestamp. I keep one head per feed in a min-heap ordered by timestamp and source ordinal. On each pop I advance only that source. Same-feed ties retain input order. Given random replay chunking, the result is identical because the source ordinals come from recorded configuration. This costs O(K + N log(K+1)) time and O(K) extra space. In live trading a silent feed can block strict global event-time order. I'd agree a lateness bound and watermark policy before promising either strict order or bounded latency.

Write the interface and comparator, then exercise an empty source, equal timestamps across two sources, a same-source tie and a decreasing timestamp.

## Sequencing and failover

> I would start with the invariant. Events that change one consistency domain have one owner and a total order within that domain. I can shard domains if their invariants are independent. If credit spans those shards, I need a parent limit, reservations or an explicit coordinator. The journal gives us the input order and the original time and configuration used for decisions. Recovery restores a snapshot together with its last applied sequence and replays subsequent journal records.

- **Risk before or after sequencing?** Cheap structural checks at ingress. Authoritative stateful checks inside the ordering boundary that owns the exposure.
- **The process dies after sending an order.** A durable intent records the stable client order ID before send. Recovery reconciles the venue session, drop copy and intent journal and retries only under the venue's deduplication rules.
- **Both replicas believe they are active.** Fence the egress sender with a leadership epoch and enforce single-writer ownership at the outbound session. Assess behavior with a partition and stale lease holder.
- **A consumer falls behind.** Track sequence lag and oldest pending event. Apply bounded backpressure or recover from a cursor. Coalescing requires an explicitly lossy stream contract.
- **How do you migrate?** Feed the candidate the same input in shadow mode with egress disabled. Compare state digests and decisions, then cut over a fenced partition with a checkpoint and an explicit reconciliation step.

## How does internalization create value?

> A trading desk aggregates positions and client flow so the firm can internalize offsetting demand and hedge residual exposures. The result can be lower external spread, fees and market impact, plus better management of inventory and risk. I would show realized execution savings net of hedging costs and inventory markouts, then connect platform performance to outcomes. An order path going faster matters if it improves fill rates, reduces adverse markouts or keeps the risk view current during bursts.

Useful measures include implementation shortfall, benchmark VWAP slippage, completion rate, participation, rejection rate, fill-to-markout by interval, sequence lag, recovery time and p99.9 latency by stage.

## APAC operating model

> APAC often starts the first trading session after a global change. I would give regional operators clear release ownership, pre-open checks against venue calendars and external dependencies, and an explicit decision point before the open. We can implement venue behavior behind adapters, but auctions, queue rules, tick sizes, lot sizes, session interruptions and recovery are part of the strategy contract. We capture and replay each environment's edge cases before go-live.

Ask the interviewer which part of the platform they would change first, which latency metric has a measurable trading outcome, and where they draw the boundary between global frameworks and venue-specific behavior.
