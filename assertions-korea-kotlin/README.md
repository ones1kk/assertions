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

## Require a valid value

Each function runs `isValid()` of the value's assert, then the checks of an optional block, and returns the value
as non-null:

```kotlin
val rrn: String = requireResidentRegistrationNumber(request.rrn)
val brn: String = requireBusinessRegistrationNumber(request.brn) { hasValidChecksum() }
val phone: String = requirePhoneNumber(request.phone) { isMobile() }
```

`requireResidentRegistrationNumber`, `requireForeignerRegistrationNumber`, `requireBusinessRegistrationNumber`,
`requireCorporateRegistrationNumber`, `requirePhoneNumber`, `requirePostalCode`.

## Ask without throwing

```kotlin
if (request.rrn.isValidResidentRegistrationNumber()) {
    println(request.rrn.length)   // smart cast to String
}
```

`isValid...()` exists for the same six values, with the rules of `isValid()`. It runs the check in a collecting
block, so an invalid value costs no exception. The unofficial check digits are not part of it: call
`hasValidChecksum()` in a `require...` block when you want them.

## In a collecting block

```kotlin
checkAll {
    residentRegistrationNumber(request.rrn).describedAs("rrn").isValid()
    phoneNumber(request.phone).describedAs("phone").isMobile()
    hangul(request.name).describedAs("name").containsOnlySyllables()
}
```

The `Validation` extensions are `residentRegistrationNumber`, `foreignerRegistrationNumber`,
`businessRegistrationNumber`, `corporateRegistrationNumber`, `phoneNumber`, `postalCode` and `hangul`.

The rules, the error codes, the masking of values in messages and the legal note on resident registration numbers
are in the [`assertions-korea` README](../assertions-korea/README.md).
