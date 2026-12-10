# Migrating from 1.0.0 to 2.0.0

2.0.0 is a rewrite. The coordinates (`io.github.ones1kk:assertions`), the entry point `Asserts.that(...)` and most
method names stay. Java 17 is now required.

## 1. Changes that still compile

These keep compiling but behave differently. Check them first.

| # | 1.0.0 | 2.0.0 |
|---|---|---|
| 1 | `as("...")` replaced the whole message, for the next assertion only | `as("...")` adds a `[description]` line above expected/actual and stays for the rest of the chain. To replace the message use `withFailMessage("...")`. `{}` placeholders stay; `%` is printed as is |
| 2 | a null actual passed `isEmpty()` / `isBlank()` on strings and `isEmpty()` on arrays; most other assertions threw `NullPointerException` | a null actual fails every assertion except the ones about null (`isNull`, `isNullOrEmpty`, `isEqualTo(null)`, ...) |
| 3 | percentage closeness was relative to `actual`; zero and negative values were rejected | relative to `expected`; any sign and zero work; the comparison is exact, so `that(1.1).isCloseTo(1.0, within(0.1))` fails |
| 4 | NaN passed `isPositive()` and `isGreaterThan(...)` | NaN fails every ordering, sign and closeness assertion |
| 5 | arrays were compared by identity in `isEqualTo` | arrays are equal by content |
| 6 | `hasPort` / `doesNotHavePort` on URLs failed for every URL without an explicit port | `hasPort(n)` compares with `URL.getPort()` (`-1` when absent); use `hasNoPort()` |
| 7 | messages contained ANSI color codes | plain text |

Example for row 1:

```java
// 1.0.0: the message was exactly "age must be positive"
// 2.0.0: "[age must be positive]" followed by "expected to be positive" and "but was: -1"
that(age).as("age must be positive").isPositive();
// 2.0.0 equivalent of the 1.0.0 behavior
that(age).withFailMessage("age must be positive").isPositive();
```

## 2. What does not compile any more

| 1.0.0 | 2.0.0 |
|---|---|
| Java 11 | Java 17 |
| `AssertsForType.that(x)` | `Asserts.that(x)` |
| `import static io.github.ones1kk.assertion.core.Asserts.*` | `import static io.github.ones1kk.assertion.Asserts.*` |
| assert classes in sub-packages (`...core.lang.number.longs.LongAssert`, ...) | one package per family under `io.github.ones1kk.assertion`: `core` (`AbstractAssert`), `object`, `lang` (comparables, booleans, characters, classes), `text`, `number`, `collection` (iterables, arrays, maps, `Tuple`), `optional`, `time`, `io` (paths, files, URIs, URLs), `throwable`, `message`, `failure`, `config` |
| `io.github.ones1kk.assertion.core.exception.AssertException` | `io.github.ones1kk.assertion.failure.AssertException`, still a `RuntimeException`; `getMessage()` is the message, `failure()` the data |
| no module name (an automatic module named after the jar file) | the named module `io.github.ones1kk.assertion` (`requires io.github.ones1kk.assertion`) |
| commons-lang3 and commons-io on the test classpath through this library | not provided any more; declare them if you use them |
| `Offset.offset(x)`; `isCloseTo(e, 5.0)` (percent) | `within(x)`; `isCloseTo(e, withinPercentage(5))` |
| `as(Description)`, `configure(Formattable)`, `DefaultTextFormatter`, `SimpleTextFormatter`, `Colors` | `as(String, Object...)`; `withMessageFormatter(...)` / `withRepresentation(...)` (or `Asserts.setDefault...`) |
| `is(p)` / `isNot(p)` | `matches(p)` / `doesNotMatch(p)` |
| `isNotOdd()` / `isNotEven()` | `isEven()` / `isOdd()` |
| `isEqualToIgnoreCase(s)`; `hasText()`; `hasSameLength(o)` | `isEqualToIgnoringCase(s)`; `isNotBlank()`; `hasLength(o.length())` |
| `isNotNullOrNotEmpty()` | `isNotEmpty()` |
| `containsAll(a, b)` (varargs); `containsAny(a, b)` | `contains(a, b)`; `containsAnyOf(a, b)` |
| size comparisons with another group: `isSmallerThan(o)`, `isLargerThan(o)`, `isShorterThan(o)`, `isLongerThan(o)`, `...OrEqualTo(o)`, `isBetweenSizeOf(a, b)`, `isBetweenLengthOf(a, b)` | `hasSizeLessThan(n)`, `hasSizeGreaterThan(n)`, `hasSizeLessThanOrEqualTo(n)`, `hasSizeGreaterThanOrEqualTo(n)`, `hasSizeBetween(min, max)` with `o.size()` / `o.length` |
| `isMax(n)` / `isMin(n)` / `isSum(n)` on number arrays | compute the value, then `that(value).isEqualTo(n)` |
| map `containsAllKey(other)` / `containsAllValue(other)` | `containsKeys(k1, k2)` / `containsValues(v1, v2)` |
| `new ListAssert<>(..)`, `SetAssert`, `QueueAssert`, `StackAssert`, `ArrayAssert`, `NumberArrayAssert` | `that(collection)` / `that(array)` |
| `isFinalClass()` / `isAbstractClass()` | `isFinal()` / `isAbstract()` |
| `isSubclassOf(X)` / `isSuperclassOf(X)` (direct parent only) | `hasSuperclass(X)` / `that(X).hasSuperclass(actual)`; for any supertype `isAssignableTo(X)` / `isAssignableFrom(X)` |
| `isTypeOf(o)` / `isNotTypeOf(o)` | `isInstanceOf(Type.class)` / `isNotInstanceOf(Type.class)` |
| URL `doesNotHaveHost()` / `doesNotHavePort()` / `doesNotHavePath()` | `hasNoHost()` / `hasNoPort()` / `hasNoPath()` |
| file `isFile()`; `canRead()` / `canWrite()` / `canExecute()` | `isRegularFile()`; `isReadable()` / `isWritable()` / `isExecutable()` |
| file `isNotFile()`, `isNotDirectory()`, `isNotHidden()`, `canNotRead()`, `canNotWrite()`, `canNotExecute()`, `doesNotHaveExtension(ext)` | `doesNotMatch(File::isFile)` and so on; `hasNoExtension()` for a file without an extension |
| file `isSmallerThan(f)`, `isLargerThan(f)`, `isBetweenSizeOf(a, b)` (compared path names) | `hasSize(bytes)`, or `that(file.length()).isLessThan(other.length())` |
| `isAfternoon()`; `isBeforeOrEqualToNoon()` / `isAfterOrEqualToNoon()` | `isAfterNoon()`; `isBeforeOrEqualTo(LocalTime.NOON)` / `isAfterOrEqualTo(LocalTime.NOON)` |

Methods not listed keep their names: `isNull`, `isEqualTo`, `isSameAs`, `isInstanceOf`, `returns`, the number,
character, boolean, `java.time`, class and map methods, `contains`, `doesNotContain`, `containsNull`, `allMatch`,
`noneMatch`, `hasSize`, `isEmpty` and the rest.
