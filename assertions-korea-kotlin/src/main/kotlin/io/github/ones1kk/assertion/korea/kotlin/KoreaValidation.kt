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
@file:JvmName("KoreaValidationKt")

package io.github.ones1kk.assertion.korea.kotlin

import io.github.ones1kk.assertion.Validation
import io.github.ones1kk.assertion.korea.BusinessRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.CorporateRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.ForeignerRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.HangulAssert
import io.github.ones1kk.assertion.korea.PhoneNumberAssert
import io.github.ones1kk.assertion.korea.PostalCodeAssert
import io.github.ones1kk.assertion.korea.ResidentRegistrationNumberAssert

/**
 * Creates an assert on a resident registration number (주민등록번호) whose failures are collected by this validation:
 * the same as `that(value, ::ResidentRegistrationNumberAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     residentRegistrationNumber(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.residentRegistrationNumber(value: String?): ResidentRegistrationNumberAssert =
    that(value, ::ResidentRegistrationNumberAssert)

/**
 * Creates an assert on a foreigner registration number (외국인등록번호) whose failures are collected by this validation:
 * the same as `that(value, ::ForeignerRegistrationNumberAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     foreignerRegistrationNumber(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.foreignerRegistrationNumber(value: String?): ForeignerRegistrationNumberAssert =
    that(value, ::ForeignerRegistrationNumberAssert)

/**
 * Creates an assert on a business registration number (사업자등록번호) whose failures are collected by this validation:
 * the same as `that(value, ::BusinessRegistrationNumberAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     businessRegistrationNumber(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.businessRegistrationNumber(value: String?): BusinessRegistrationNumberAssert =
    that(value, ::BusinessRegistrationNumberAssert)

/**
 * Creates an assert on a corporate registration number (법인등록번호) whose failures are collected by this validation:
 * the same as `that(value, ::CorporateRegistrationNumberAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     corporateRegistrationNumber(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.corporateRegistrationNumber(value: String?): CorporateRegistrationNumberAssert =
    that(value, ::CorporateRegistrationNumberAssert)

/**
 * Creates an assert on a phone number whose failures are collected by this validation: the
 * same as `that(value, ::PhoneNumberAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     phoneNumber(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.phoneNumber(value: String?): PhoneNumberAssert =
    that(value, ::PhoneNumberAssert)

/**
 * Creates an assert on a postal code (우편번호) whose failures are collected by this validation: the
 * same as `that(value, ::PostalCodeAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     postalCode(request.value).describedAs("value").isValid()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.postalCode(value: String?): PostalCodeAssert =
    that(value, ::PostalCodeAssert)

/**
 * Creates an assert on Hangul text whose failures are collected by this validation: the
 * same as `that(value, ::HangulAssert)`.
 *
 * ```kotlin
 * checkAll {
 *     hangul(request.value).describedAs("value").containsOnlySyllables()
 * }
 * ```
 *
 * @param value the value under test; may be null
 * @return the new assert
 */
public fun Validation.hangul(value: String?): HangulAssert =
    that(value, ::HangulAssert)
