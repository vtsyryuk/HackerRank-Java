# Java technical questions and answers

| Question | Spoken answer |
| --- | --- |
| What does volatile do? | A volatile write synchronizes with subsequent reads of that field. In the SPSC ring it publishes the preceding slot write. It does not make a compound update atomic. |
| When use CAS? | CAS commits an update only when the observed state still matches. Retrying under contention adds cache traffic and CPU work. If a shard already has one owner, avoid CAS entirely on its state. |
| What is false sharing? | Independent fields on one cache line can invalidate each other between cores. Benchmark padded cursor layout and placement before deciding the additional footprint is warranted. |
| How would you use VarHandle? | To express acquire/release for publication where it suffices. Prove the ordering on producer write, consumer read, consumer slot clear and producer reuse. Test under concurrency on the target architecture. |
| What is the difference between lock-free and wait-free? | Lock-free guarantees progress by some operation. Wait-free gives a bound for each participant's operation. SPSC offer and poll use bounded steps, including their immediate full or empty outcomes. |
| Why use arrays over linked nodes? | Arrays provide compact layout and predictable indexed access, particularly with primitive values. Node-heavy structures add allocation and pointer chasing, and can increase GC and cache misses. |
| What can trigger a latency spike in Java? | Allocation bursts, safepoints, compilation, deoptimization, page faults, scheduler migration, IRQs and queue saturation. Correlate stage latency with JVM and OS events before changing collectors. |
| How do you approach GC choice? | Measure allocation and service-time tails first. Keep the hot path low allocation. Choose collector and heap settings for the target mix of pauses, throughput and CPU budget. Verify under burst and recovery. |
| Why can a generic collection allocate on the hot path? | Primitive keys and values may box. Iterators, resizing and new entries can allocate too. Escape analysis may optimize some cases, so check the allocation profiler on the actual call path. |
| HashMap vs TreeMap vs LinkedHashMap? | HashMap gives expected O(1) lookup, TreeMap orders keys with O(log N) updates, and LinkedHashMap preserves insertion or access order. The matching exercise uses all three contracts where appropriate. |
| How do hashCode and equals interact? | Equivalent keys must have identical hashes. Keep their equality fields stable while indexed. Poor distribution hurts throughput even with collision handling. |
| How do you avoid overflow in a price calculation? | Specify scale and input ranges. Use checked products for setup or ingest and evaluate proposed state before assignment. For larger ranges use widened or exact arithmetic with explicit rounding. |
| CurrentTimeMillis or nanoTime? | Use nanoTime for monotonic elapsed measurements within a process and wall-clock timestamps for correlation. Persist recorded timestamps for replay. Clocks from separate machines need a synchronization and uncertainty model. |
| What makes replay deterministic? | Record event ordering, config version, random seeds if relevant, and time inputs. Avoid clocks, mutable global data and unordered iteration where the order changes a decision. Compare state digests and egress intents. |
| How do you make retry idempotent? | Assign stable identities and keep dedupe state at the side-effect boundary. Replay and reconcile external actions whose outcome is uncertain. An in-memory set alone cannot give crash-safe idempotency. |
| ArrayBlockingQueue vs a ring? | ArrayBlockingQueue supplies blocking multi-producer and multi-consumer semantics. A specialized SPSC ring uses fewer synchronization operations under the stronger ownership contract. Define the full-queue policy either way. |
| What is a Java record useful for? | It gives a compact immutable data carrier when its components are immutable. A record still has object identity and can allocate. Reuse primitive fields or a flyweight if the measured path needs it. |
| Why is average cost tricky across a flip? | Close only the existing absolute position. Reset average to the execution price for the remaining quantity on the opposite side. If exactly flat, clear average cost. |
| What can 100% branch coverage miss? | Data-dependent combinations, memory ordering behavior, numerical bounds and performance cliffs. Add property checks, replay experiments and contention tests where the risk calls for them. |
| How do you benchmark without fooling yourself? | Use an appropriate harness, warmup and forks, avoid dead-code elimination, control inputs and pin down what is timed. Load tests should include time waiting in queues and account for coordinated omission. |

## SOLID in this implementation

The execution policy answers one question, cumulative target given progress. ParentExecution depends on that interface and can run new policies without a switch statement. Each policy must return a target in share units and interpret the progress value under its documented clock or volume contract. Book output and market-data output use small callback interfaces. Core code receives event inputs from the caller and has no dependencies on I/O, thread pools, or real clocks.
