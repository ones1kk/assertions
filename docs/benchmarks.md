# Benchmarks

The cost of a passing check, and of a failing one, against a hand-written `if`, `Objects.requireNonNull`, Guava
`Preconditions`, Spring `Assert` and Commons Lang `Validate`. The benchmarks are in `assertions-benchmarks`, which
is not published.

```
./gradlew :assertions-benchmarks:jmh -PjmhArgs="-f 1 -wi 3 -i 3"
./gradlew :assertions-benchmarks:jmh -PjmhArgs="-f 1 -wi 3 -i 3 -jvmArgsAppend -XX:-DoEscapeAnalysis"
```

## How these numbers were measured

Local measurements on one machine, one fork each, not a controlled environment: treat differences below a few
nanoseconds as noise.

- Machine: Apple M2, 8 cores, 16 GB, macOS 27.2.1.
- JDK: Corretto 21.0.7 (HotSpot, C2), JMH 1.37 with `-prof gc`.
- Settings: 1 fork, 3 warm-up and 3 measured iterations of 1 s, average time. Each cell is time per operation and
  `gc.alloc.rate.norm` (bytes allocated per operation).
- Compared: Guava 33.8.0-jre, Spring Framework 7.1.0, Commons Lang 3.22.0.
- Before: commit 1ea2776 (work package 2). After: work package 3, the commit that adds this file.
- The "before" run without escape analysis shared the machine with a Gradle build for part of its time; its
  allocation column is unaffected, its time column less reliable than the others.
- `—`: not applicable (`Objects.requireNonNull` checks only null).

The benchmarks, each a passing check unless noted:

| Benchmark | Check |
|---|---|
| NullCheck | not null |
| TextCheck | a string is not blank |
| NumberRange | an `int` outside the `Integer` cache is between 1 and 10 000 |
| CollectionCheck | a list is not empty |
| Chain | three checks on one string; the library chain has a description (`as("name")`) |
| Collect | three passing checks whose failures would be collected (the others: `try`/`catch` around each) |
| Failure | a failing check, its exception caught: the message and the stack trace are the cost |

## With escape analysis (the default)

Before:

| Benchmark | plainIf | requireNonNull | guava | spring | commonsLang | assertions |
|---|---|---|---|---|---|---|
| NullCheck | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B |
| TextCheck | 1.2 ns, 0 B | — | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 10.8 ns, 112 B |
| NumberRange | 0.5 ns, 0 B | — | 0.4 ns, 0 B | 0.5 ns, 0 B | 0.4 ns, 0 B | 1.3 ns, 16 B |
| CollectionCheck | 0.6 ns, 0 B | — | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 18.8 ns, 160 B |
| Chain | 1.3 ns, 0 B | — | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 30.9 ns, 360 B |
| Collect | 7.4 ns, 24 B | — | 7.3 ns, 24 B | 6.8 ns, 24 B | 5.4 ns, 24 B | 25.7 ns, 288 B |
| Failure | 605.0 ns, 800 B | — | 792.6 ns, 864 B | 613.5 ns, 800 B | 868.8 ns, 1176 B | 1213.0 ns, 2160 B |

After:

| Benchmark | plainIf | requireNonNull | guava | spring | commonsLang | assertions |
|---|---|---|---|---|---|---|
| NullCheck | 0.5 ns, 0 B | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.6 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B |
| TextCheck | 1.2 ns, 0 B | — | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 1.1 ns, 0 B |
| NumberRange | 0.5 ns, 0 B | — | 0.5 ns, 0 B | 0.5 ns, 0 B | 0.4 ns, 0 B | 1.6 ns, 16 B |
| CollectionCheck | 0.6 ns, 0 B | — | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B |
| Chain | 1.4 ns, 0 B | — | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 1.1 ns, 0 B |
| Collect | 7.6 ns, 24 B | — | 7.2 ns, 24 B | 7.9 ns, 24 B | 8.3 ns, 24 B | 8.8 ns, 80 B |
| Failure | 615.5 ns, 800 B | — | 801.5 ns, 864 B | 623.0 ns, 800 B | 831.2 ns, 1176 B | 972.0 ns, 2056 B |

With escape analysis the JIT removes the assert object of a passing check, so a passing check costs what a
hand-written `if` costs. The 16 bytes of NumberRange are the box of the bound `10_000`: `isBetween` takes the type
of the actual value, and `Integer.valueOf` caches only -128 to 127. Collect keeps 80 bytes: the `Validation`, its failure list and the
returned `Violations`.

## Without escape analysis (`-XX:-DoEscapeAnalysis`)

This shows the designed cost, the cost when the JIT cannot remove the objects (interpreter, C1, a call site too
large to inline).

Before:

| Benchmark | plainIf | requireNonNull | guava | spring | commonsLang | assertions |
|---|---|---|---|---|---|---|
| NullCheck | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 2.8 ns, 40 B | 6.4 ns, 96 B |
| TextCheck | 1.2 ns, 0 B | — | 1.2 ns, 0 B | 1.2 ns, 0 B | 2.9 ns, 40 B | 19.0 ns, 256 B |
| NumberRange | 0.4 ns, 0 B | — | 0.4 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 14.1 ns, 184 B |
| CollectionCheck | 0.6 ns, 0 B | — | 0.7 ns, 0 B | 0.6 ns, 0 B | 2.7 ns, 40 B | 24.8 ns, 304 B |
| Chain | 1.3 ns, 0 B | — | 1.5 ns, 0 B | 1.4 ns, 0 B | 5.5 ns, 80 B | 42.2 ns, 552 B |
| Collect | 5.8 ns, 24 B | — | 5.3 ns, 24 B | 5.4 ns, 24 B | 7.8 ns, 104 B | 80.4 ns, 1064 B |
| Failure | 607.3 ns, 800 B | — | 809.9 ns, 960 B | 616.1 ns, 816 B | 914.1 ns, 1232 B | 1074.2 ns, 2584 B |

After:

| Benchmark | plainIf | requireNonNull | guava | spring | commonsLang | assertions |
|---|---|---|---|---|---|---|
| NullCheck | 0.5 ns, 0 B | 0.5 ns, 0 B | 0.5 ns, 0 B | 0.6 ns, 0 B | 2.7 ns, 40 B | 1.8 ns, 24 B |
| TextCheck | 1.2 ns, 0 B | — | 1.2 ns, 0 B | 1.3 ns, 0 B | 2.9 ns, 40 B | 1.9 ns, 24 B |
| NumberRange | 0.5 ns, 0 B | — | 0.4 ns, 0 B | 0.4 ns, 0 B | 0.5 ns, 0 B | 4.6 ns, 56 B |
| CollectionCheck | 0.7 ns, 0 B | — | 0.7 ns, 0 B | 0.6 ns, 0 B | 2.9 ns, 40 B | 1.9 ns, 24 B |
| Chain | 1.4 ns, 0 B | — | 1.4 ns, 0 B | 1.5 ns, 0 B | 5.2 ns, 80 B | 6.6 ns, 96 B |
| Collect | 5.5 ns, 24 B | — | 5.4 ns, 24 B | 6.1 ns, 24 B | 8.0 ns, 104 B | 35.7 ns, 432 B |
| Failure | 604.5 ns, 800 B | — | 678.1 ns, 960 B | 622.2 ns, 816 B | 904.9 ns, 1232 B | 1043.1 ns, 2432 B |

The `assertions` column of Chain and Collect was measured again after `as(String)` without arguments was added,
with the settings above. Without escape analysis: Chain 5.2 ns, 80 B; Collect 29.0 ns (± 55 ns, noisy), 384 B.
With escape analysis: Chain 1.1 ns, 0 B; Collect 9.1 ns, 80 B. A description without arguments no longer creates
the empty argument array of the varargs call: 16 bytes fewer per description.

What a passing check allocates now:

- 24 bytes: the assert object (`actual` and the nullable chain state).
- The box of a primitive actual value or bound outside the JDK caches: 16 bytes for an `Integer`, 24 for a `Long`
  (NumberRange: assert 24, actual 16, bound 16).
- 56 bytes more for `as("...")`, `describedAs("...")` or `withFailMessage("...")`: the chain state. A call with
  `{}` arguments also allocates its argument array (24 bytes for one argument).
- For an `Iterable` that is not a `Collection`, the copy of its elements.

A failing check costs about the same as the others plus the larger message: the facts, their rendered text, the
`Failure` and the exception with its stack trace.

## Allocation test

`./gradlew :assertions-core:allocationTest` (part of `check`) runs listed chains 2 000 000 times to warm up, then
5 000 000 times with `-XX:-DoEscapeAnalysis`, and compares the bytes per call from
`ThreadMXBean.getCurrentThreadAllocatedBytes` with an upper bound. The counter counts whole objects, so the
measured values are exact multiples of 8 and each bound is the measured value:

| Chain | Bytes per call |
|---|---|
| `that(object).isNotNull()` | 24 |
| `that(text).startsWith("hello").hasLength(11)` | 24 |
| `that(text).isNotBlank()` | 24 |
| `that(5).isPositive()` | 24 |
| `that(4242).isGreaterThan(3)` | 40 |
| `that(4242L).isLessThan(Long.MAX_VALUE)` | 48 |
| `that(4242).isBetween(1, 10_000)` | 56 |
| `that(list).isNotEmpty()`, `that(list).hasSize(3)`, `that(set).isNotEmpty()` | 24 |
| `that(text).as("name").isNotBlank()`, `that(text).describedAs("name").isNotBlank()` | 80 |
| `that(5).as("amount").isPositive()` | 80 |
| `that(text).withFailMessage("bad name").isNotBlank()` | 80 |
| `that(text).as("name of {}", text).isNotBlank()` | 104 |
| `that(text).as("name").isNotNull().isNotBlank().hasLengthBetween(0, 50)` | 80 |
| `that(list).contains("a")` | 72 |
| `that(iterable).isNotEmpty()` (not a `Collection`) | 136 |

Measured on the machine above with Corretto 21.0.7. Another JVM or object layout (no compressed class pointers, a
different header size) gives other values; the bounds then need a new measurement.
