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
package io.github.ones1kk.assertion.benchmarks;

import static io.github.ones1kk.assertion.Asserts.that;

import com.google.common.base.Preconditions;
import io.github.ones1kk.assertion.failure.AssertException;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.Validate;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.springframework.util.Assert;

/** A failing check, its exception caught: the message and the stack trace are part of the cost. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class FailureBenchmark {

    int amount = -5;

    @Benchmark
    public Object plainIf() {
        try {
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive: " + amount);
            }
            return null;
        } catch (IllegalArgumentException e) {
            return e;
        }
    }

    @Benchmark
    public Object guava() {
        try {
            Preconditions.checkArgument(amount > 0, "amount must be positive: %s", amount);
            return null;
        } catch (IllegalArgumentException e) {
            return e;
        }
    }

    @Benchmark
    public Object spring() {
        try {
            Assert.isTrue(amount > 0, () -> "amount must be positive: " + amount);
            return null;
        } catch (IllegalArgumentException e) {
            return e;
        }
    }

    @Benchmark
    public Object commonsLang() {
        try {
            Validate.isTrue(amount > 0, "amount must be positive: %d", amount);
            return null;
        } catch (IllegalArgumentException e) {
            return e;
        }
    }

    @Benchmark
    public Object assertions() {
        try {
            that(amount).as("amount").isPositive();
            return null;
        } catch (AssertException e) {
            return e;
        }
    }
}
