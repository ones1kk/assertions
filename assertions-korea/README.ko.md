# assertions-korea

[English](README.md)

한국 값을 검사하는 런타임 검사 모듈입니다. 지금은 한글 텍스트를 검사합니다. [`assertions`](../README.md) 외에는
의존성이 없습니다.

공식 자료나 그에 준하는 출처로 확인한 규칙만 넣었습니다. 공식 출처로 규칙을 확인하지 못한 값은 넣지 않았고, 그
목록과 이유는 [RULES.md](RULES.md)에 있습니다.

## 설치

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

`assertions`가 함께 들어옵니다. Java 17 이상. 모듈 경로에서는 `requires io.github.ones1kk.assertion.korea;`만
쓰면 됩니다(core는 `requires transitive`로 따라옵니다).

## 빠른 시작

```java
import static io.github.ones1kk.assertion.korea.KoreaAsserts.*;

thatHangul(user.name()).containsOnlySyllables();
```

검사에 실패하면 에러 코드가 담긴 `AssertException`(core에서 예외를 바꿨다면 그 예외)이 발생합니다.

```
expected only Hangul syllables (U+AC00 to U+D7A3)
but was: "hong"
```

`e.failure().code()`는 `korea.hangul.syllables`입니다.

위반을 모아서 받을 때는 assert 클래스의 생성자를 넘깁니다.

```java
Asserts.checkAll(v -> {
    v.that(user.name(), HangulAssert::new).as("name").containsOnlySyllables();
    v.that(user.nickname(), HangulAssert::new).as("nickname").containsHangul();
});
```

assert 클래스는 core의 문자열 assert를 상속하므로 `isNotBlank()`, `hasLength(...)` 같은 문자열 검사도 그대로 쓸 수
있습니다.

## 검사 목록

규칙마다 출처는 [RULES.md](RULES.md)에 있습니다.

| 값 | Assert | 검사 | 에러 코드 (`korea.<값>.<규칙>`) |
|---|---|---|---|
| 한글 | `HangulAssert` | `containsOnlySyllables`, `containsOnlyJamo`, `containsOnlyChoseong`, `containsHangul`, `matchesChoseong(query)` | `hangul.syllables`, `.jamo`, `.choseong`, `.contains`, `.choseong-match` |

core와 마찬가지로 체인에 `withCode("...")`를 붙이면 기본 코드 대신 그 코드를 씁니다.

## 한글

초성 추출과 초성 검색은 `Hangul`에 따로 있습니다.

```java
Hangul.choseong("한글 2.0");                      // "ㅎㄱ 2.0"
Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ");      // true: 초성 검색
thatHangul(product.name()).matchesChoseong(query);
```

완성형 음절은 U+AC00~U+D7A3, 호환용 자모는 U+3131~U+318E입니다. 자모가 분리된 텍스트(NFD, macOS 파일 이름 등)는
`Normalizer.normalize(text, Normalizer.Form.NFC)`로 먼저 합쳐야 합니다.

## 라이선스

Apache License 2.0.
