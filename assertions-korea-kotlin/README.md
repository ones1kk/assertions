# assertions-korea-kotlin

[한국어](README.ko.md)

Kotlin functions for [`assertions-korea`](../assertions-korea/README.md). Every snippet on this page is compiled and run
by `src/test/kotlin/io/github/ones1kk/assertion/korea/kotlin/ReadmeExamplesTest.kt`.

```kotlin
implementation("io.github.ones1kk:assertions-korea-kotlin:2.0.0")
```

It brings `assertions-korea` and [`assertions-kotlin`](../assertions-kotlin/README.md) with it.

```kotlin
import io.github.ones1kk.assertion.korea.kotlin.*
import io.github.ones1kk.assertion.kotlin.*
```

## In a collecting block

```kotlin
checkAll {
    hangul(request.name).describedAs("name").containsOnlySyllables()
    hangul(request.nickname).describedAs("nickname").containsHangul()
}
```

`Validation.hangul(value)` is the same as `that(value, ::HangulAssert)`.

The rules and the error codes are in the [`assertions-korea` README](../assertions-korea/README.md).
