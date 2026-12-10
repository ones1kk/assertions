# assertions-korea

[한국어](README.ko.md)

Runtime checks for Korean values: resident and foreigner registration numbers, business and corporate registration
numbers, phone numbers, postal codes and Hangul text. Built on [`assertions`](../README.md) and nothing else.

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

thatResidentRegistrationNumber(request.rrn()).isValid();
thatBusinessRegistrationNumber(company.brn()).isValid();
thatPhoneNumber(user.phone()).isMobile();
thatPostalCode(address.zip()).isValid();
thatHangul(user.name()).containsOnlySyllables();
```

A failed check throws `AssertException` (or the exception you configured in the core) with an error code:

```
expected the first six digits to be a real date of birth (YYMMDD)
but was: "900230-1******"
```

`e.failure().code()` is `korea.resident-registration-number.birth-date`.

In a collecting block, pass the constructor of the assert class:

```java
Asserts.checkAll(v -> {
    v.that(request.rrn(), ResidentRegistrationNumberAssert::new).as("rrn").isValid();
    v.that(request.phone(), PhoneNumberAssert::new).as("phone").isMobile();
});
```

Each assert class extends the core's text assert, so `isNotBlank()`, `hasLength(...)` and the other text checks are
there too.

## Checks

`isValid()` is the check to use. It applies only the format rules. The check digit formulas in common use are not
published by the government, so they are separate checks named `hasValidChecksum()` and are never part of
`isValid()`. [RULES.md](RULES.md) lists every rule with its source and whether it is verified or de facto.

| Value | Assert | Checks | Error codes (`korea.<value>.<rule>`) |
|---|---|---|---|
| 주민등록번호 | `ResidentRegistrationNumberAssert` | `isValid` = `isWellFormed` + seventh digit 1 to 8 + `hasValidBirthDate`; `hasValidChecksum` (unofficial) | `resident-registration-number.format`, `.seventh-digit`, `.birth-date`, `.checksum` |
| 외국인등록번호 | `ForeignerRegistrationNumberAssert` | as above with a seventh digit 5 to 8 | `foreigner-registration-number.*` |
| 사업자등록번호 | `BusinessRegistrationNumberAssert` | `isValid` (10 digits, `XXX-XX-XXXXX` or no hyphens); `hasValidChecksum` (unofficial) | `business-registration-number.format`, `.checksum` |
| 법인등록번호 | `CorporateRegistrationNumberAssert` | `isValid` (13 digits, hyphen after the sixth optional); no checksum: the formula is unconfirmed | `corporate-registration-number.format` |
| Phone number | `PhoneNumberAssert` | `isValid`, `isMobile`, `isLandline`; with or without hyphens | `phone-number.format`, `.mobile`, `.landline` |
| 우편번호 | `PostalCodeAssert` | `isValid` (five digits) | `postal-code.format` |
| Hangul text | `HangulAssert` | `containsOnlySyllables`, `containsOnlyJamo`, `containsOnlyChoseong`, `containsHangul`, `matchesChoseong(query)` | `hangul.syllables`, `.jamo`, `.choseong`, `.contains`, `.choseong-match` |

`withCode("...")` on a chain replaces the default code, as in the core.

### About the check digits

- Resident registration numbers issued since 2020-10-05 have random digits where the area code was. It is not
  confirmed that their last digit still follows the formula. **A real number may fail `hasValidChecksum()`.** Do not
  reject a person for it.
- The business registration number formula is widely used but not published by the National Tax Service. To know
  whether a business exists, ask the National Tax Service.
- Phone number formats follow common practice; the numbering plan was not read. 050 numbers are rejected.

## Masking

Values that identify a person are masked in failure messages, so they do not reach logs or HTTP responses:

| Value | Shown as |
|---|---|
| 주민등록번호, 외국인등록번호 | `900101-1******` |
| Phone number | `010-****-5678` (15xx, 16xx, 18xx unchanged) |
| A value without the expected format | every digit as `*` |

`KoreaMasks.registrationNumber(value)` and `KoreaMasks.phoneNumber(value)` make the same forms for your own logs.
Business and corporate registration numbers identify organizations and are shown as they are.

## Hangul

`Hangul` has the character classes and the initial-consonant (초성) functions on their own:

```java
Hangul.choseong("한글 2.0");                      // "ㅎㄱ 2.0"
Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ");      // true: 초성 search
thatHangul(product.name()).matchesChoseong(query);
```

Syllables are U+AC00 to U+D7A3, compatibility jamo U+3131 to U+318E. Text in decomposed form (NFD, as some macOS
file names are) should be composed with `Normalizer.normalize(text, Normalizer.Form.NFC)` first.

## Personal information

「개인정보 보호법」(Personal Information Protection Act) 제24조의2 allows processing resident registration numbers
only where a law permits it, and requires them to be encrypted when stored. This library checks and masks values in
memory and stores nothing. Whether your application may collect, keep or log the number is for your application to
decide and comply with.

## License

Apache License 2.0.
