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
package io.github.ones1kk.assertion.kotlin

import io.github.ones1kk.assertion.Asserts.that
import io.github.ones1kk.assertion.Asserts.thatComparable
import io.github.ones1kk.assertion.failure.AssertException
import io.github.ones1kk.assertion.failure.ViolationsException
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.startCoroutine
import kotlin.coroutines.suspendCoroutine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RequireTest {

    @Test
    fun requireThatReturnsTheValueAsNonNull() {
        val name: String? = "kim"
        // compiles only because the contract smart-casts name to String
        val length: Int = requireThat(name) { isNotBlank() }.length + name.length
        assertEquals(6, length)

        val quantity: Int? = 3
        assertEquals(4, requireThat(quantity) { isBetween(1, 100) } + 1)
        val big: Long? = 5L
        assertEquals(5L, requireThat(big) { isPositive() })
        val ratio: Double? = 0.5
        assertEquals(0.5, requireThat(ratio) { isLessThan(1.0) })
        val amount: BigDecimal? = BigDecimal.TEN
        assertEquals(BigDecimal.TEN, requireThat(amount) { isPositive() })
        val items: List<String>? = listOf("a")
        assertEquals("a", requireThatList(items) { hasSize(1) }.first())
        val tags: Collection<String>? = setOf("x")
        assertEquals(1, requireThatCollection(tags) { contains("x") }.size)
        val prices: Map<String, Int>? = mapOf("a" to 1)
        assertEquals(1, requireThatMap(prices) { containsKey("a") }.getValue("a"))
        val user: User? = User("kim", true)
        assertEquals("kim", requireThat(user) { returns(true) { it.active } }.name)
    }

    @Test
    fun requireThatWithoutBlockChecksNull() {
        val name: String? = "kim"
        requireThat(name)
        assertEquals(3, name.length)
        val missing: String? = null
        val e = assertThrows<AssertException> { requireThat(missing) }
        assertEquals("expected not to be null\nbut was: null", e.message)
    }

    @Test
    fun requireThatRunsTheBlockOnlyForANonNullValue() {
        var ran = false
        assertThrows<AssertException> {
            requireThat(null as Int?) { ran = true }
        }
        assertEquals(false, ran)
        val e = assertThrows<AssertException> { requireThat(150 as Int?) { isBetween(0, 120) } }
        assertEquals("expected to be between: 0 and 120 (inclusive)\nbut was               : 150", e.message)
    }

    @Test
    fun requireThatUsesTheExceptionOfTheChain() {
        assertThrows<IllegalStateException> {
            requireThat("" as String?) { withException(::IllegalStateException).isNotEmpty() }
        }
    }

    @Test
    fun requireIsSmartCasts() {
        val payment: Payment = Payment.Card("VISA")
        val card = requireIs<Payment.Card>(payment)
        assertEquals("VISA", card.brand)
        val any: Any? = 42
        requireIs<Int>(any)
        assertEquals(43, any + 1)
        val e = assertThrows<AssertException> { requireIs<Payment.Card>(Payment.Cash) }
        assertTrue(e.message!!.startsWith("expected to be an instance of: io.github.ones1kk.assertion.kotlin.Payment\$Card"))
        assertThrows<AssertException> { requireIs<String>(null) }
    }

    @Test
    fun reifiedIsInstanceOf() {
        val payment: Any = Payment.Card("VISA")
        that(payment).isInstanceOf<Payment.Card>().returns("VISA") { it.brand }
        assertThrows<AssertException> { that(payment).isInstanceOf<String>() }
        that(5 as Any).isInstanceOf<Int>()
    }

    @Test
    fun andRunsABlockOnOneSubject() {
        val user = User("kim", true)
        val a = that(user)
        assertSame(a, a.and {
            isNotNull()
            returns("kim") { it.name }
        })
        assertThrows<AssertException> { that(user).and { returns("lee") { it.name } } }
    }

    @Test
    fun rangesRegexAndInfixDescription() {
        that(30).isInRange(0..150)
        that(30L).isInRange(0L..150L)
        that(BigDecimal("1.5")).isInRange(BigDecimal.ONE..BigDecimal.TEN)
        thatComparable(LocalDate.of(2026, 12, 10)).isInRange(LocalDate.of(2026, 1, 1)..LocalDate.of(2026, 12, 31))
        val e = assertThrows<AssertException> { that(200).isInRange(0..150) }
        assertEquals("expected to be between: 0 and 150 (inclusive)\nbut was               : 200", e.message)
        that("ABC").matches(Regex("[A-Z]{3}"))
        that("abc").matches(Regex("[A-Z]{3}", RegexOption.IGNORE_CASE))
        assertThrows<AssertException> { that("abcd").matches(Regex("[a-z]{3}")) }
        val described = assertThrows<AssertException> { (that(-1) describedAs "amount").isPositive() }
        assertEquals("[amount]\nexpected to be positive\nbut was: -1", described.message)
        val dotted = assertThrows<AssertException> { that(-1).describedAs("amount").isPositive() }
        assertEquals(described.message, dotted.message)
    }

    @Test
    fun collectReturnsEveryViolation() {
        val violations = collect {
            that(-1).describedAs("amount").isPositive()
            that(emptyList<String>()).describedAs("items").isNotEmpty()
            that("ok").isNotBlank()
        }
        assertEquals(listOf("amount", "items"), violations.list().map { it.description() })
        assertTrue(collect { that(1).isPositive() }.isEmpty)
    }

    @Test
    fun checkAllThrowsOnce() {
        checkAll { that(1).isPositive() }
        val e = assertThrows<ViolationsException> {
            checkAll {
                that(-1).describedAs("amount").isPositive()
                that("").describedAs("name").isNotEmpty()
            }
        }
        assertEquals(2, e.failures().size)
    }

    @Test
    fun collectBlockMaySuspend() {
        val violations = runSuspending { validateRemotely() }
        assertEquals(1, violations.list().size)
        assertEquals("[remote name]\nexpected not to be blank\nbut was: \" \"", violations.list()[0].message())
    }

    private suspend fun validateRemotely() = collect {
        val name = fetchName()
        that(name).describedAs("remote name").isNotBlank()
        that(fetchName().length).isPositive()
    }

    private suspend fun fetchName(): String = suspendCoroutine { it.resume(" ") }

    private fun <T> runSuspending(block: suspend () -> T): T {
        var result: Result<T>? = null
        block.startCoroutine(Continuation(EmptyCoroutineContext) { result = it })
        return result!!.getOrThrow()
    }
}

data class User(val name: String, val active: Boolean)

sealed interface Payment {
    data class Card(val brand: String) : Payment
    data object Cash : Payment
}
