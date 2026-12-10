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
import io.github.ones1kk.assertion.failure.AssertException
import io.github.ones1kk.assertion.failure.ViolationsException
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.startCoroutine
import kotlin.coroutines.suspendCoroutine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** The snippets of README.md and README.ko.md, compiled and run. */
class ReadmeExamplesTest {

    data class SignUpRequest(val name: String?, val age: Int?, val email: String?, val quantity: Int? = 1)

    data class Member(val name: String, val age: Int, val email: String)

    data class CardPayment(val brand: String)

    data class Order(val amount: Long, val items: List<String>, val customerId: Long)

    data class Customer(val id: Long)

    object customers {
        suspend fun find(id: Long): Customer? = suspendCoroutine { it.resume(if (id == 1L) Customer(1) else null) }
    }

    data class User(val name: String)

    // ---- Checked values ----

    fun register(request: SignUpRequest): Member {
        val name = requireThat(request.name) { isNotBlank().hasLengthBetween(1, 50) }   // String
        val age = requireThat(request.age) { isBetween(14, 150) }                       // Int
        requireThat(request.email)
        return Member(name, age, request.email)                                         // email is a String here
    }

    @Test
    fun checkedValues() {
        assertEquals(Member("kim", 30, "kim@example.com"), register(SignUpRequest("kim", 30, "kim@example.com")))
        assertThrows<AssertException> { register(SignUpRequest("kim", 30, null)) }
        assertThrows<AssertException> { register(SignUpRequest(" ", 30, "kim@example.com")) }

        val request = SignUpRequest("kim", 30, "kim@example.com", quantity = 0)
        assertThrows<IllegalArgumentException> {
            requireThat(request.quantity) { withException(::IllegalArgumentException).isPositive() }
        }
    }

    // ---- Types ----

    @Test
    fun types() {
        val payment: Any = CardPayment("VISA")
        val card = requireIs<CardPayment>(payment)
        that(payment).isInstanceOf<CardPayment>().returns("VISA") { it.brand }
        assertEquals("VISA", card.brand)
    }

    // ---- Collecting every violation ----

    @Test
    fun collecting() {
        val order = Order(-1, emptyList(), 2)
        val violations = collect {
            that(order.amount).describedAs("amount").isPositive()
            that(order.items).describedAs("items").isNotEmpty()
        }
        assertEquals(2, violations.list().size)

        val request = SignUpRequest("", 200, null)
        val e = assertThrows<ViolationsException> {
            checkAll {
                that(request.name).describedAs("name").isNotBlank()
                that(request.age).describedAs("age").isBetween(0, 150)
            }
        }
        assertEquals(2, e.failures().size)
    }

    suspend fun validate(order: Order) = checkAll {
        that(customers.find(order.customerId)).describedAs("customer").isNotNull()   // find is a suspend function
    }

    @Test
    fun suspending() {
        runSuspending { validate(Order(1, listOf("a"), 1)) }
        val e = assertThrows<ViolationsException> { runSuspending { validate(Order(1, listOf("a"), 2)) } }
        assertEquals("[customer]\nexpected not to be null\nbut was: null", e.failures().single().message())
    }

    // ---- Small things ----

    @Test
    fun smallThings() {
        val user = User("kim")
        val age = 30
        val code = "KRW"
        val amount = 10
        that(user).and {
            isNotNull()
            returns("kim") { it.name }
        }
        that(age).isInRange(0..150)
        that(code).matches(Regex("[A-Z]{3}"))
        that(amount) describedAs "amount"
    }

    private fun <T> runSuspending(block: suspend () -> T): T {
        var result: Result<T>? = null
        block.startCoroutine(Continuation(EmptyCoroutineContext) { result = it })
        return result!!.getOrThrow()
    }
}
