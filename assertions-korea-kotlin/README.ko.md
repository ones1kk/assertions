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

## 유효한 값 받기

각 함수는 해당 assert의 `isValid()`와, 넘긴 블록이 있으면 그 검사를 실행한 뒤 값을 non-null로 돌려줍니다.

```kotlin
val rrn: String = requireResidentRegistrationNumber(request.rrn)
val brn: String = requireBusinessRegistrationNumber(request.brn) { hasValidChecksum() }
val phone: String = requirePhoneNumber(request.phone) { isMobile() }
```

`requireResidentRegistrationNumber`, `requireForeignerRegistrationNumber`, `requireBusinessRegistrationNumber`,
`requireCorporateRegistrationNumber`, `requirePhoneNumber`, `requirePostalCode`가 있습니다.

## 예외 없이 확인하기

```kotlin
if (request.rrn.isValidResidentRegistrationNumber()) {
    println(request.rrn.length)   // String으로 스마트 캐스트
}
```

같은 여섯 가지 값에 `isValid...()`가 있고, 규칙은 `isValid()`와 같습니다. 수집 블록 안에서 검사하므로 값이 틀려도
예외 비용이 들지 않습니다. 비공식 검증번호 검사는 포함하지 않습니다. 필요하면 `require...` 블록에서
`hasValidChecksum()`을 부르세요.

## 수집 블록에서

```kotlin
checkAll {
    residentRegistrationNumber(request.rrn).describedAs("rrn").isValid()
    phoneNumber(request.phone).describedAs("phone").isMobile()
    hangul(request.name).describedAs("name").containsOnlySyllables()
}
```

`Validation` 확장은 `residentRegistrationNumber`, `foreignerRegistrationNumber`, `businessRegistrationNumber`,
`corporateRegistrationNumber`, `phoneNumber`, `postalCode`, `hangul`입니다.

규칙, 에러 코드, 메시지의 값 가리기, 주민등록번호에 대한 법적 유의사항은
[`assertions-korea` README](../assertions-korea/README.ko.md)에 있습니다.
