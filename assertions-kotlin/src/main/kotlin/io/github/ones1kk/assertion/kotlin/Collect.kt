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
@file:JvmName("CollectKt")

package io.github.ones1kk.assertion.kotlin

import io.github.ones1kk.assertion.Validation
import io.github.ones1kk.assertion.failure.Violations
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Runs the checks of [block] and returns their failures instead of throwing the first one. Every check of the block
 * runs. The function is inline, so the block may call suspend functions when the caller is suspending.
 *
 * ```kotlin
 * val violations = collect {
 *     that(order.amount).describedAs("amount").isPositive()
 *     that(order.items).describedAs("items").isNotEmpty()
 * }
 * ```
 *
 * @param block the checks, made through the [Validation] it receives as `this`
 * @return the failures, in the order the checks failed; empty when every check passed
 * @throws IllegalArgumentException if a check in the block is wrongly written
 */
public inline fun collect(block: Validation.() -> Unit): Violations {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    val validation = Validation()
    validation.block()
    return validation.violations()
}

/**
 * Runs the checks of [block] and throws one exception with every failure, if any check failed. The same as
 * `collect(block).throwIfAny()`.
 *
 * ```kotlin
 * checkAll {
 *     that(request.name).describedAs("name").isNotBlank()
 *     that(request.age).describedAs("age").isBetween(0, 150)
 * }
 * ```
 *
 * @param block the checks, made through the [Validation] it receives as `this`
 * @throws io.github.ones1kk.assertion.failure.ViolationsException if at least one check failed
 * @throws IllegalArgumentException if a check in the block is wrongly written
 */
public inline fun checkAll(block: Validation.() -> Unit) {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    collect(block).throwIfAny()
}
