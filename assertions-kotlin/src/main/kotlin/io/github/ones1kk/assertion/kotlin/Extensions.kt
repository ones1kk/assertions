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
@file:JvmName("ExtensionsKt")

package io.github.ones1kk.assertion.kotlin

import io.github.ones1kk.assertion.core.AbstractAssert
import io.github.ones1kk.assertion.lang.AbstractComparableAssert
import io.github.ones1kk.assertion.`object`.ObjectAssert
import io.github.ones1kk.assertion.text.AbstractCharSequenceAssert
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Verifies that the actual value is an instance of [T] and returns an assert on it typed as [T]. A primitive type is
 * checked as its wrapper.
 *
 * ```kotlin
 * that(payment).isInstanceOf<CardPayment>().returns("VISA") { it.brand }
 * ```
 *
 * @return an assert on the same value, typed as [T]
 * @throws io.github.ones1kk.assertion.failure.AssertException if the actual value is null or not a [T]
 */
public inline fun <reified T : Any> AbstractAssert<*, *>.isInstanceOf(): ObjectAssert<T> =
    asInstanceOf(T::class.javaObjectType)

/**
 * Runs [block] on this assert and returns it: several checks on one subject, written as a block.
 *
 * ```kotlin
 * that(user).and {
 *     isNotNull()
 *     returns("kim") { it.name }
 * }
 * ```
 *
 * @param block the checks
 * @return this assert
 */
public inline fun <S : AbstractAssert<S, *>> S.and(block: S.() -> Unit): S {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    block()
    return this
}

/**
 * Verifies that the actual value is in [range], both ends included: `that(age).isInRange(0..150)`. The same as
 * `isBetween(range.start, range.endInclusive)`.
 *
 * The name is not `isIn`: every assert has a member `isIn(vararg values)`, which Kotlin would choose instead.
 *
 * @param range the range
 * @return this assert
 * @throws io.github.ones1kk.assertion.failure.AssertException if the actual value is null or outside [range]
 */
public fun <S : AbstractComparableAssert<S, A>, A : Comparable<A>> S.isInRange(range: ClosedRange<A>): S =
    isBetween(range.start, range.endInclusive)

/**
 * Verifies that the whole actual text matches [regex]: `that(code).matches(Regex("[A-Z]{3}"))`. The options of
 * [regex] apply.
 *
 * @param regex the regular expression
 * @return this assert
 * @throws io.github.ones1kk.assertion.failure.AssertException if the actual value is null or does not match
 */
public fun <S : AbstractCharSequenceAssert<S, *>> S.matches(regex: Regex): S = matches(regex.toPattern())

/**
 * Sets the description of the chain, as an infix call that reads as a sentence: `that(amount) describedAs "amount"`.
 * Only the infix form reaches this extension, because the Java member is not infix; a call with a dot,
 * `that(amount).describedAs("amount")`, is the member `describedAs(description)`. Both do the same and create no
 * argument array.
 *
 * @param description the description
 * @return this assert
 * @throws IllegalArgumentException if [description] is null
 */
public infix fun <S : AbstractAssert<S, *>> S.describedAs(description: String): S = describedAs(description)
