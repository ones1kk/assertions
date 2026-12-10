# Rules of assertions-korea

Each rule this module checks, where it comes from and how sure it is. A rule that is not listed here is not
implemented.

Status:

- **VERIFIED**: read in an official or near-official source, or checked against the Unicode data of the JDK.
- **DE-FACTO**: found only in blog posts, open-source validators and common practice; no official publication was
  read. A de-facto rule is either a format the default checks use because nothing stricter is known, or a separate
  opt-in check documented as unofficial.
- **UNKNOWN**: no source settles it. Not implemented, or rejected, as stated per rule.

Sources were read on 2026-12-10. The text of law.go.kr is loaded by script and could not be read directly; where a
law is named without an article text below, the rule rests on secondary sources.

## Resident registration number (주민등록번호)

`ResidentRegistrationNumberAssert`

| Rule | Check | Status | Source |
|---|---|---|---|
| 13 digits: `YYMMDD`, a seventh digit, six more digits; written with or without a hyphen after the sixth | `isWellFormed`, part of `isValid` | DE-FACTO (the layout is universal; the 주민등록법 시행규칙 article was not read) | Common practice |
| Since 2020-10-05 the digits after the seventh no longer contain an area code; they are assigned at random | (explains why the check digit is opt-in) | VERIFIED (news report) | https://www.asiae.co.kr/en/article/2020101519261172015 |
| Seventh digit: 1, 2 born in the 1900s, 3, 4 in the 2000s (Korean nationals); 5, 6 in the 1900s, 7, 8 in the 2000s (foreigners) | `isValid`, `hasValidBirthDate` | DE-FACTO | Common practice |
| Seventh digit 9 and 0 (born in the 1800s) | rejected | UNKNOWN: no current source confirms their use | — |
| `YYMMDD` is a real date in the century of the seventh digit, leap years included | `hasValidBirthDate`, part of `isValid` | Follows from the two rules above; the calendar is `java.time` | — |
| Check digit: weights 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 4, 5 on the first twelve digits; check = `(11 - sum % 11) % 10` | `hasValidChecksum` only, never part of `isValid` | DE-FACTO. Whether numbers issued since 2020-10-05 satisfy it is UNKNOWN; one source says the last digit is random too | https://wikidocs.net/425252 |

Not checked: a date of birth in the future (would need a clock), the area code of numbers issued before 2020-10-05.

Masking: `900101-1******` (`KoreaMasks.registrationNumber`). This is the library's choice of form, not a format
prescribed by law.

## Foreigner registration number (외국인등록번호)

`ForeignerRegistrationNumberAssert`

| Rule | Check | Status | Source |
|---|---|---|---|
| Same 13-digit layout as the resident registration number | `isWellFormed`, part of `isValid` | DE-FACTO | Common practice |
| Seventh digit 5 to 8 | `isValid`, `hasValidBirthDate` | DE-FACTO | Common practice |
| Check digit: `c` as for the resident number; the last digit is `c` or `(c + 2) % 10` | `hasValidChecksum` only | DE-FACTO | Common practice |

`ResidentRegistrationNumberAssert.hasValidChecksum` uses this formula when the seventh digit is 5 to 8.

## Business registration number (사업자등록번호)

`BusinessRegistrationNumberAssert`

| Rule | Check | Status | Source |
|---|---|---|---|
| 10 digits, written `XXX-XX-XXXXX` or without hyphens | `isValid` | DE-FACTO (the layout printed on every certificate; no specification read) | Common practice |
| Check digit: weights 1, 3, 7, 1, 3, 7, 1, 3, 5 on the first nine digits, plus `floor(d9 * 5 / 10)`; check = `(10 - sum % 10) % 10`. Example: `1234567891`, sum 169, check 1 | `hasValidChecksum` only | DE-FACTO: the National Tax Service publishes no algorithm | Common practice |
| Meaning of the middle two digits (구분코드) | not checked | UNKNOWN | — |

## Corporate registration number (법인등록번호)

`CorporateRegistrationNumberAssert`

| Rule | Check | Status | Source |
|---|---|---|---|
| 13 digits: registry office (4), kind of corporation (2), serial number (6), check digit (1); written with or without a hyphen after the sixth | `isValid` (digits and hyphen only) | VERIFIED for the structure | 「법인 및 재외국민의 부동산등기용등록번호 부여에 관한 규칙」 제2조 (대법원규칙), from a quoted extract |
| Check digit algorithm (별표4 of the same rule) | not implemented | UNKNOWN: the annex was not read; the formula found in blog posts (weights alternating 1, 2, modulo 10) is unconfirmed | — |
| Valid registry office and kind codes | not checked | UNKNOWN | — |

## Phone numbers

`PhoneNumberAssert`

The numbering plan is 「전기통신번호관리세칙」 (과학기술정보통신부 고시 제2021-93호). Its table was not read, so every
phone rule is DE-FACTO.

| Rule | Check | Status |
|---|---|---|
| Mobile: 010 + 4 digits + 4 digits | `isMobile`, `isValid` | DE-FACTO |
| Mobile, older numbers: 011, 016, 017, 018, 019 + 3 or 4 digits + 4 digits | `isMobile`, `isValid` | DE-FACTO |
| Landline: 02 + 3 or 4 digits + 4 digits | `isLandline`, `isValid` | DE-FACTO |
| Landline: 031, 032, 033, 041, 042, 043, 044, 051, 052, 053, 054, 055, 061, 062, 063, 064 + 3 or 4 digits + 4 digits | `isLandline`, `isValid` | DE-FACTO |
| Internet phone: 070 + 4 digits beginning with 4, 7 or 8 + 4 digits | `isValid` | DE-FACTO |
| Business numbers (대표번호): 15xx, 16xx, 18xx + 4 digits | `isValid` | DE-FACTO |
| 050 (personal and safe numbers) | rejected | UNKNOWN: sources disagree on the length |
| Hyphens: none, or exactly between the groups above | all | Library choice |

Masking: the middle group, `010-****-5678` (`KoreaMasks.phoneNumber`); 15xx, 16xx, 18xx numbers are shown as they
are. Library choice.

## Postal code (우편번호)

`PostalCodeAssert`

| Rule | Check | Status | Source |
|---|---|---|---|
| Five digits (국가기초구역번호), in use since 2015-08-01 | `isValid` | VERIFIED (news report; the URL was not kept in the research notes) | 우정사업본부 announcement as reported in the news |
| Which five-digit codes are assigned | not checked | UNKNOWN: no official range found | — |

## Hangul

`HangulAssert`, `Hangul`

| Rule | Check | Status | Source |
|---|---|---|---|
| Unicode blocks: Hangul Jamo 1100..11FF, Hangul Compatibility Jamo 3130..318F, Hangul Syllables AC00..D7AF, Jamo Extended-A A960..A97F, Extended-B D7B0..D7FF | — | VERIFIED | https://www.unicode.org/Public/UCD/latest/ucd/Blocks.txt |
| Syllables: the assigned characters AC00..D7A3 (11,172) | `containsOnlySyllables`, `Hangul.isSyllable` | VERIFIED: `HangulTest` compares the range with `Character.isDefined` over the whole block | JDK Unicode data |
| Compatibility jamo: the assigned characters 3131..318E | `containsOnlyJamo`, `Hangul.isCompatibilityJamo` | VERIFIED: `HangulTest` compares with `Character.isDefined` | JDK Unicode data |
| Choseong: the 19 compatibility jamo whose compatibility decomposition is a leading consonant U+1100..U+1112 | `containsOnlyChoseong`, `Hangul.isChoseong` | VERIFIED: `HangulTest` derives the set with `Normalizer` (NFKD) | JDK Unicode data |
| Choseong of a syllable: `(c - 0xAC00) / 588` | `Hangul.choseong`, `matchesChoseong` | VERIFIED: `HangulTest` compares every syllable with its canonical decomposition (NFD) | Unicode Standard, section 3.12; JDK `Normalizer` |

## Excluded

| Value | Why |
|---|---|
| Bank account numbers | Formats differ per bank; no public rule |
| Corporate registration number check digit | See above |
| Driver's license, passport numbers | Not researched |

## Personal information

「개인정보 보호법」 제24조의2 restricts the processing of resident registration numbers to cases a law permits and
requires them to be encrypted when stored. This module checks and masks values in memory and stores nothing; whether
an application may collect and keep the number is the application's responsibility.
