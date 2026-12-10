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
@file:JvmName("RequireKt")

package io.github.ones1kk.assertion.kotlin

import io.github.ones1kk.assertion.Asserts
import io.github.ones1kk.assertion.collection.CollectionAssert
import io.github.ones1kk.assertion.collection.ListAssert
import io.github.ones1kk.assertion.collection.MapAssert
import io.github.ones1kk.assertion.number.BigDecimalAssert
import io.github.ones1kk.assertion.number.DoubleAssert
import io.github.ones1kk.assertion.number.IntegerAssert
import io.github.ones1kk.assertion.number.LongAssert
import io.github.ones1kk.assertion.`object`.ObjectAssert
import io.github.ones1kk.assertion.text.StringAssert
import java.math.BigDecimal
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

// Each function checks isNotNull() first, so the block sees a non-null value, and returns the value. A failed check
// always throws: the exception factory of the chain creates the exception and the chain throws it.
// The collection forms have their own names: an overload of the generic requireThat(T?) taking List<E>? would be
// ambiguous when called with a block, since neither block type is more specific.

/**
 * Checks that [value] is not null, runs the checks of [block] on it and returns it as non-null. After the call the
 * compiler knows that [value] is not null.
 *
 * ```kotlin
 * val customer: Customer = requireThat(order.customer) { returns(true) { it.active } }
 * ```
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
public inline fun <T : Any> requireThat(value: T?, block: ObjectAssert<T>.() -> Unit = {}): T {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.thatObject(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the text checks of [block] on it and returns it as non-null.
 *
 * ```kotlin
 * val name: String = requireThat(request.name) { isNotBlank().hasLengthBetween(1, 50) }
 * ```
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
@JvmName("requireThatString")
public inline fun requireThat(value: String?, block: StringAssert.() -> Unit = {}): String {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the number checks of [block] on it and returns it as non-null.
 *
 * ```kotlin
 * val quantity: Int = requireThat(request.quantity) { isBetween(1, 100) }
 * ```
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
@JvmName("requireThatInt")
public inline fun requireThat(value: Int?, block: IntegerAssert.() -> Unit = {}): Int {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the number checks of [block] on it and returns it as non-null.
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
@JvmName("requireThatLong")
public inline fun requireThat(value: Long?, block: LongAssert.() -> Unit = {}): Long {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the number checks of [block] on it and returns it as non-null.
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
@JvmName("requireThatDouble")
public inline fun requireThat(value: Double?, block: DoubleAssert.() -> Unit = {}): Double {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the number checks of [block] on it and returns it as non-null.
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
@JvmName("requireThatBigDecimal")
public inline fun requireThat(value: BigDecimal?, block: BigDecimalAssert.() -> Unit = {}): BigDecimal {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the group checks of [block] on it and returns it as non-null.
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
public inline fun <E> requireThatCollection(value: Collection<E>?, block: CollectionAssert<E>.() -> Unit = {}): Collection<E> {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the list checks of [block] on it and returns it as non-null.
 *
 * ```kotlin
 * val lines: List<Line> = requireThatList(order.lines) { isNotEmpty().hasSizeLessThanOrEqualTo(100) }
 * ```
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
public inline fun <E> requireThatList(value: List<E>?, block: ListAssert<E>.() -> Unit = {}): List<E> {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is not null, runs the map checks of [block] on it and returns it as non-null.
 *
 * @param value the value under test
 * @param block further checks on the value
 * @return [value]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or a check of [block] fails, or the
 *     exception of the configured exception factory
 */
public inline fun <K, V> requireThatMap(value: Map<K, V>?, block: MapAssert<K, V>.() -> Unit = {}): Map<K, V> {
    contract {
        returns() implies (value != null)
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    Asserts.that(value).isNotNull().block()
    return value!!
}

/**
 * Checks that [value] is an instance of [T] and returns it as [T]. After the call the compiler knows that [value] is
 * a [T]. A primitive type is checked as its wrapper: `requireIs<Int>(x)` accepts an `Integer`.
 *
 * ```kotlin
 * val card: CardPayment = requireIs<CardPayment>(payment)
 * ```
 *
 * @param value the value under test
 * @return [value] as [T]
 * @throws io.github.ones1kk.assertion.failure.AssertException if [value] is null or not a [T], or the exception of the
 *     configured exception factory
 */
public inline fun <reified T : Any> requireIs(value: Any?): T {
    contract {
        returns() implies (value is T)
    }
    Asserts.thatObject(value).isInstanceOf(T::class.javaObjectType)
    return value as T
}
