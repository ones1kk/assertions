/*
 * Copyright (c) 2026. Wonsik Kim
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
@file:OptIn(ExperimentalContracts::class)
@file:JvmName("KoreaRequireKt")

package io.github.ones1kk.assertion.korea.kotlin

import io.github.ones1kk.assertion.korea.BusinessRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.CorporateRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.ForeignerRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.KoreaAsserts
import io.github.ones1kk.assertion.korea.PhoneNumberAssert
import io.github.ones1kk.assertion.korea.PostalCodeAssert
import io.github.ones1kk.assertion.korea.ResidentRegistrationNumberAssert
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Checks that [value] is a resident registration number (주민등록번호), runs the checks of [block] on it and returns it as
 * non-null. After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks the format, a seventh digit from 1 to 8 and a real date of birth; not the check digit.
 *
 * ```kotlin
 * val number: String = requireResidentRegistrationNumber(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requireResidentRegistrationNumber(
    value: String?,
    block: ResidentRegistrationNumberAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatResidentRegistrationNumber(value).isValid().block()
    return value!!
}

/**
 * Checks that [value] is a foreigner registration number (외국인등록번호), runs the checks of [block] on it and returns it as
 * non-null. After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks the format, a seventh digit from 5 to 8 and a real date of birth; not the check digit.
 *
 * ```kotlin
 * val number: String = requireForeignerRegistrationNumber(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requireForeignerRegistrationNumber(
    value: String?,
    block: ForeignerRegistrationNumberAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatForeignerRegistrationNumber(value).isValid().block()
    return value!!
}

/**
 * Checks that [value] is a business registration number (사업자등록번호), runs the checks of [block] on it and returns it as
 * non-null. After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks the format; not the check digit.
 *
 * ```kotlin
 * val number: String = requireBusinessRegistrationNumber(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requireBusinessRegistrationNumber(
    value: String?,
    block: BusinessRegistrationNumberAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatBusinessRegistrationNumber(value).isValid().block()
    return value!!
}

/**
 * Checks that [value] is a corporate registration number (법인등록번호), runs the checks of [block] on it and returns it as
 * non-null. After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks the format.
 *
 * ```kotlin
 * val number: String = requireCorporateRegistrationNumber(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requireCorporateRegistrationNumber(
    value: String?,
    block: CorporateRegistrationNumberAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatCorporateRegistrationNumber(value).isValid().block()
    return value!!
}

/**
 * Checks that [value] is a phone number, runs the checks of [block] on it and returns it as non-null.
 * After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks one of the de facto formats: mobile, landline, 070, 15xx, 16xx, 18xx.
 *
 * ```kotlin
 * val number: String = requirePhoneNumber(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requirePhoneNumber(
    value: String?,
    block: PhoneNumberAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatPhoneNumber(value).isValid().block()
    return value!!
}

/**
 * Checks that [value] is a postal code (우편번호), runs the checks of [block] on it and returns it as non-null.
 * After the call the compiler knows that [value] is not null.
 *
 * `isValid()` checks five digits.
 *
 * ```kotlin
 * val number: String = requirePostalCode(request.value)
 * ```
 *
 * @param value the value under test
 * @param block further checks, run after `isValid()`
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null, not valid or fails a check of
 *     [block], or the exception of the configured exception factory
 */
public inline fun requirePostalCode(
    value: String?,
    block: PostalCodeAssert.() -> Unit = {},
): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    KoreaAsserts.thatPostalCode(value).isValid().block()
    return value!!
}
