# assertions-korea

[한국어](README.ko.md)

Runtime checks for Korean values: Hangul text. Built on [`assertions`](../README.md) and nothing else.

The module ships only rules verified against an official or authoritative source. Values whose rules could not be
confirmed that way are not included; [RULES.md](RULES.md) lists them and says why.

## Install

Gradle:

```kotlin
implementation("io.github.ones1kk:assertions-korea:2.0.0")
```

Maven:

```xml
<dependency>
    <groupId>io.github.ones1kk</groupId>
    <artifactId>assertions-korea</artifactId>
    <version>2.0.0</version>
</dependency>
```

`assertions` comes with it. Java 17 or later. On the module path: `requires io.github.ones1kk.assertion.korea;`
(it requires the core transitively).

## Quick start

```java
import static io.github.ones1kk.assertion.korea.KoreaAsserts.*;

thatHangul(user.name()).containsOnlySyllables();
```

A failed check throws `AssertException` (or the exception you configured in the core) with an error code:

```
expected only Hangul syllables (U+AC00 to U+D7A3)
but was: "hong"
```

`e.failure().code()` is `korea.hangul.syllables`.

In a collecting block, pass the constructor of the assert class:

```java
Asserts.checkAll(v -> {
    v.that(user.name(), HangulAssert::new).as("name").containsOnlySyllables();
    v.that(user.nickname(), HangulAssert::new).as("nickname").containsHangul();
});
```

The assert class extends the core's text assert, so `isNotBlank()`, `hasLength(...)` and the other text checks are
there too.

## Checks

[RULES.md](RULES.md) lists every rule with its source.

| Value | Assert | Checks | Error codes (`korea.<value>.<rule>`) |
|---|---|---|---|
| Hangul text | `HangulAssert` | `containsOnlySyllables`, `containsOnlyJamo`, `containsOnlyChoseong`, `containsHangul`, `matchesChoseong(query)` | `hangul.syllables`, `.jamo`, `.choseong`, `.contains`, `.choseong-match` |

`withCode("...")` on a chain replaces the default code, as in the core.

## Hangul

`Hangul` has the character classes and the initial-consonant (초성) functions on their own:

```java
Hangul.choseong("한글 2.0");                      // "ㅎㄱ 2.0"
Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ");      // true: 초성 search
thatHangul(product.name()).matchesChoseong(query);
```

Syllables are U+AC00 to U+D7A3, compatibility jamo U+3131 to U+318E. Text in decomposed form (NFD, as some macOS
file names are) should be composed with `Normalizer.normalize(text, Normalizer.Form.NFC)` first.

## License

Apache License 2.0.
