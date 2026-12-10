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

/** Three passing checks on one value; the library chain has a description. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class ChainBenchmark {

    String name = "kim";

    @Benchmark
    public String plainIf() {
        if (name == null) {
            throw new IllegalArgumentException("name must not be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (name.length() > 50) {
            throw new IllegalArgumentException("name must be at most 50 characters: " + name.length());
        }
        return name;
    }

    @Benchmark
    public String guava() {
        Preconditions.checkNotNull(name, "name");
        Preconditions.checkArgument(!name.isBlank(), "name must not be blank");
        Preconditions.checkArgument(name.length() <= 50, "name must be at most 50 characters: %s", name.length());
        return name;
    }

    @Benchmark
    public String spring() {
        Assert.notNull(name, "name must not be null");
        Assert.hasText(name, "name must not be blank");
        Assert.isTrue(name.length() <= 50, "name must be at most 50 characters");
        return name;
    }

    @Benchmark
    public String commonsLang() {
        Validate.notNull(name, "name");
        Validate.notBlank(name, "name");
        Validate.isTrue(name.length() <= 50, "name must be at most 50 characters: %d", name.length());
        return name;
    }

    @Benchmark
    public String assertions() {
        that(name).as("name").isNotNull().isNotBlank().hasLengthBetween(0, 50);
        return name;
    }
}
