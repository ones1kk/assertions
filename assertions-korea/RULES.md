# Rules of assertions-korea

Each rule this module checks and where it comes from. A rule that is not listed here is not implemented.

The module ships only rules verified against an official or authoritative source: read in an official publication,
or checked against the Unicode data of the JDK. Sources were read on 2026-12-10.

## Hangul

`HangulAssert`, `Hangul`

| Rule | Check | Status | Source |
|---|---|---|---|
| Unicode blocks: Hangul Jamo 1100..11FF, Hangul Compatibility Jamo 3130..318F, Hangul Syllables AC00..D7AF, Jamo Extended-A A960..A97F, Extended-B D7B0..D7FF | — | VERIFIED | https://www.unicode.org/Public/UCD/latest/ucd/Blocks.txt |
| Syllables: the assigned characters AC00..D7A3 (11,172) | `containsOnlySyllables`, `Hangul.isSyllable` | VERIFIED: `HangulTest` compares the range with `Character.isDefined` over the whole block | JDK Unicode data |
| Compatibility jamo: the assigned characters 3131..318E | `containsOnlyJamo`, `Hangul.isCompatibilityJamo` | VERIFIED: `HangulTest` compares with `Character.isDefined` | JDK Unicode data |
| Choseong: the 19 compatibility jamo whose compatibility decomposition is a leading consonant U+1100..U+1112 | `containsOnlyChoseong`, `Hangul.isChoseong` | VERIFIED: `HangulTest` derives the set with `Normalizer` (NFKD) | JDK Unicode data |
| Choseong of a syllable: `(c - 0xAC00) / 588` | `Hangul.choseong`, `matchesChoseong` | VERIFIED: `HangulTest` compares every syllable with its canonical decomposition (NFD) | Unicode Standard, section 3.12; JDK `Normalizer` |

## Not included and why

For the registration numbers, phone numbers and postal codes below, no official publication of the format or
check-digit rules could be read. The layouts and formulas in common use come from blog posts, open-source validators
and practice, so they are not shipped. Each may be added when an authoritative source is available.

| Value | Why |
|---|---|
| Resident registration number (주민등록번호) | The article of the 주민등록법 시행규칙 on the layout was not read; the check digit formula is unofficial, and numbers issued since 2020-10-05 may not follow it |
| Foreigner registration number (외국인등록번호) | Same as the resident registration number |
| Business registration number (사업자등록번호) | The National Tax Service publishes no format or check-digit algorithm |
| Corporate registration number (법인등록번호) | The annex of the 대법원규칙 that defines the check digit could not be read |
| Phone numbers (전화번호) | The numbering plan (「전기통신번호관리세칙」) could not be read |
| Postal code (우편번호) | The rule was found only in a news report; the announcement of 우정사업본부 was not read |
| Bank account numbers | Formats differ per bank; no public rule |
| Driver's license, passport numbers | Not researched |
