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
@file:JvmName("KoreaPredicatesKt")

package io.github.ones1kk.assertion.korea.kotlin

import io.github.ones1kk.assertion.korea.BusinessRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.CorporateRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.ForeignerRegistrationNumberAssert
import io.github.ones1kk.assertion.korea.PhoneNumberAssert
import io.github.ones1kk.assertion.korea.PostalCodeAssert
import io.github.ones1kk.assertion.korea.ResidentRegistrationNumberAssert
import io.github.ones1kk.assertion.kotlin.collect
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

// The predicates run the check in a collecting block, so a value that is not valid costs no exception.

/**
 * Returns whether this text is a resident registration number (주민등록번호): the format, a seventh digit from 1 to 8 and a
 * real date of birth; not the check digit. The same rules as `isValid()` of [ResidentRegistrationNumberAssert]; null
 * is not valid. When it returns true, the compiler knows that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidResidentRegistrationNumber(): Boolean {
    contract {
        returns(true) implies (this@isValidResidentRegistrationNumber != null)
    }
    val value = this
    return collect { that(value, ::ResidentRegistrationNumberAssert).isValid() }.isEmpty
}

/**
 * Returns whether this text is a foreigner registration number (외국인등록번호): the format, a seventh digit from 5 to 8 and
 * a real date of birth; not the check digit. The same rules as `isValid()` of [ForeignerRegistrationNumberAssert];
 * null is not valid. When it returns true, the compiler knows that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidForeignerRegistrationNumber(): Boolean {
    contract {
        returns(true) implies (this@isValidForeignerRegistrationNumber != null)
    }
    val value = this
    return collect { that(value, ::ForeignerRegistrationNumberAssert).isValid() }.isEmpty
}

/**
 * Returns whether this text is a business registration number (사업자등록번호): the format; not the check digit.
 * The same rules as `isValid()` of [BusinessRegistrationNumberAssert]; null is not valid. When it returns true, the
 * compiler knows that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidBusinessRegistrationNumber(): Boolean {
    contract {
        returns(true) implies (this@isValidBusinessRegistrationNumber != null)
    }
    val value = this
    return collect { that(value, ::BusinessRegistrationNumberAssert).isValid() }.isEmpty
}

/**
 * Returns whether this text is a corporate registration number (법인등록번호): the format.
 * The same rules as `isValid()` of [CorporateRegistrationNumberAssert]; null is not valid. When it returns true, the
 * compiler knows that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidCorporateRegistrationNumber(): Boolean {
    contract {
        returns(true) implies (this@isValidCorporateRegistrationNumber != null)
    }
    val value = this
    return collect { that(value, ::CorporateRegistrationNumberAssert).isValid() }.isEmpty
}

/**
 * Returns whether this text is a phone number: one of the de facto formats: mobile, landline, 070, 15xx, 16xx, 18xx.
 * The same rules as `isValid()` of [PhoneNumberAssert]; null is not valid. When it returns true, the compiler knows
 * that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidPhoneNumber(): Boolean {
    contract {
        returns(true) implies (this@isValidPhoneNumber != null)
    }
    val value = this
    return collect { that(value, ::PhoneNumberAssert).isValid() }.isEmpty
}

/**
 * Returns whether this text is a postal code (우편번호): five digits.
 * The same rules as `isValid()` of [PostalCodeAssert]; null is not valid. When it returns true, the compiler knows
 * that the receiver is not null.
 *
 * @return whether the value is valid
 */
public fun String?.isValidPostalCode(): Boolean {
    contract {
        returns(true) implies (this@isValidPostalCode != null)
    }
    val value = this
    return collect { that(value, ::PostalCodeAssert).isValid() }.isEmpty
}
