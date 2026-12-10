# assertions-korea-kotlin

[English](README.md)

[`assertions-korea`](../assertions-korea/README.ko.md)용 Kotlin 함수입니다. 이 문서의 코드는 모두
`src/test/kotlin/io/github/ones1kk/assertion/korea/kotlin/ReadmeExamplesTest.kt`에서 컴파일하고 실행합니다.

```kotlin
implementation("io.github.ones1kk:assertions-korea-kotlin:2.0.0")
```

`assertions-korea`와 [`assertions-kotlin`](../assertions-kotlin/README.ko.md)이 함께 들어옵니다.

```kotlin
import io.github.ones1kk.assertion.korea.kotlin.*
import io.github.ones1kk.assertion.kotlin.*
```

## 수집 블록에서

```kotlin
checkAll {
    hangul(request.name).describedAs("name").containsOnlySyllables()
    hangul(request.nickname).describedAs("nickname").containsHangul()
}
```

`Validation.hangul(value)`는 `that(value, ::HangulAssert)`와 같습니다.

규칙과 에러 코드는 [`assertions-korea` README](../assertions-korea/README.ko.md)에 있습니다.
