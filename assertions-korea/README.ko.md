# assertions-korea

[English](README.md)

한국 값을 검사하는 런타임 검사 모듈입니다. 주민등록번호, 외국인등록번호, 사업자등록번호, 법인등록번호, 전화번호,
우편번호, 한글 텍스트를 검사합니다. [`assertions`](../README.md) 외에는 의존성이 없습니다.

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

thatResidentRegistrationNumber(request.rrn()).isValid();
thatBusinessRegistrationNumber(company.brn()).isValid();
thatPhoneNumber(user.phone()).isMobile();
thatPostalCode(address.zip()).isValid();
thatHangul(user.name()).containsOnlySyllables();
```

검사에 실패하면 에러 코드가 담긴 `AssertException`(core에서 예외를 바꿨다면 그 예외)이 발생합니다.

```
expected the first six digits to be a real date of birth (YYMMDD)
but was: "900230-1******"
```

`e.failure().code()`는 `korea.resident-registration-number.birth-date`입니다.

위반을 모아서 받을 때는 assert 클래스의 생성자를 넘깁니다.

```java
Asserts.checkAll(v -> {
    v.that(request.rrn(), ResidentRegistrationNumberAssert::new).as("rrn").isValid();
    v.that(request.phone(), PhoneNumberAssert::new).as("phone").isMobile();
});
```

모든 assert 클래스는 core의 문자열 assert를 상속하므로 `isNotBlank()`, `hasLength(...)` 같은 문자열 검사도 그대로
쓸 수 있습니다.

## 검사 목록

기본으로 쓰는 검사는 `isValid()`이고, 형식 규칙만 확인합니다. 흔히 쓰는 검증번호 계산식은 정부가 공개한 것이
아니어서 `hasValidChecksum()`이라는 별도 검사로 두었고, `isValid()`에는 절대 포함하지 않습니다. 규칙마다 출처와
확인 여부(공식 확인 / 관행)는 [RULES.md](RULES.md)에 있습니다.

| 값 | Assert | 검사 | 에러 코드 (`korea.<값>.<규칙>`) |
|---|---|---|---|
| 주민등록번호 | `ResidentRegistrationNumberAssert` | `isValid` = `isWellFormed` + 7번째 자리 1~8 + `hasValidBirthDate`; `hasValidChecksum`(비공식) | `resident-registration-number.format`, `.seventh-digit`, `.birth-date`, `.checksum` |
| 외국인등록번호 | `ForeignerRegistrationNumberAssert` | 위와 같고 7번째 자리는 5~8 | `foreigner-registration-number.*` |
| 사업자등록번호 | `BusinessRegistrationNumberAssert` | `isValid`(10자리, `XXX-XX-XXXXX` 또는 하이픈 없음); `hasValidChecksum`(비공식) | `business-registration-number.format`, `.checksum` |
| 법인등록번호 | `CorporateRegistrationNumberAssert` | `isValid`(13자리, 6번째 뒤 하이픈은 선택). 검증번호 계산식이 확인되지 않아 checksum 검사는 없음 | `corporate-registration-number.format` |
| 전화번호 | `PhoneNumberAssert` | `isValid`, `isMobile`, `isLandline`. 하이픈 있어도, 없어도 됨 | `phone-number.format`, `.mobile`, `.landline` |
| 우편번호 | `PostalCodeAssert` | `isValid`(5자리 숫자) | `postal-code.format` |
| 한글 | `HangulAssert` | `containsOnlySyllables`, `containsOnlyJamo`, `containsOnlyChoseong`, `containsHangul`, `matchesChoseong(query)` | `hangul.syllables`, `.jamo`, `.choseong`, `.contains`, `.choseong-match` |

core와 마찬가지로 체인에 `withCode("...")`를 붙이면 기본 코드 대신 그 코드를 씁니다.

### 검증번호에 대해

- 2020년 10월 5일 이후 발급된 주민등록번호는 지역번호 자리가 임의 숫자로 바뀌었습니다. 이 번호들의 마지막 자리가
  기존 계산식을 따르는지는 확인되지 않았습니다. **실제 번호도 `hasValidChecksum()`에 실패할 수 있습니다.** 이 검사
  결과만으로 사람을 거절하면 안 됩니다.
- 사업자등록번호 계산식은 널리 쓰이지만 국세청이 공개한 것은 아닙니다. 실제 사업자인지는 국세청에 조회해야 합니다.
- 전화번호 형식은 관행을 따랐고, 번호 체계 고시 원문은 확인하지 못했습니다. 050 번호는 거절합니다.

## 가리기

사람을 식별하는 값은 실패 메시지에서 가려서 보여 주므로 로그나 HTTP 응답에 원래 값이 남지 않습니다.

| 값 | 표시 |
|---|---|
| 주민등록번호, 외국인등록번호 | `900101-1******` |
| 전화번호 | `010-****-5678` (15xx, 16xx, 18xx는 그대로) |
| 형식이 맞지 않는 값 | 모든 숫자를 `*`로 |

직접 남기는 로그에는 `KoreaMasks.registrationNumber(value)`, `KoreaMasks.phoneNumber(value)`로 같은 형태를 만들 수
있습니다. 사업자등록번호와 법인등록번호는 개인이 아니라 사업자·법인을 식별하므로 가리지 않습니다.

## 한글

초성 추출과 초성 검색은 `Hangul`에 따로 있습니다.

```java
Hangul.choseong("한글 2.0");                      // "ㅎㄱ 2.0"
Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ");      // true: 초성 검색
thatHangul(product.name()).matchesChoseong(query);
```

완성형 음절은 U+AC00~U+D7A3, 호환용 자모는 U+3131~U+318E입니다. 자모가 분리된 텍스트(NFD, macOS 파일 이름 등)는
`Normalizer.normalize(text, Normalizer.Form.NFC)`로 먼저 합쳐야 합니다.

## 개인정보

「개인정보 보호법」 제24조의2는 법령이 허용하는 경우에만 주민등록번호를 처리할 수 있게 하고, 저장할 때는 암호화하도록
정하고 있습니다. 이 라이브러리는 메모리에서 값을 검사하고 가릴 뿐 저장하지 않습니다. 애플리케이션이 주민등록번호를
수집·보관·기록해도 되는지는 애플리케이션이 판단하고 법을 지켜야 합니다.

## 라이선스

Apache License 2.0.
