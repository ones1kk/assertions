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

import com.google.common.base.Preconditions;
import io.github.ones1kk.assertion.Asserts;
import java.util.ArrayList;
import java.util.List;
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

/** Three passing checks whose failures would be collected rather than thrown. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class CollectBenchmark {

    String name = "kim";

    int age = 30;

    List<String> roles = new ArrayList<>(List.of("user"));

    @Benchmark
    public List<String> plainIf() {
        List<String> errors = new ArrayList<>();
        if (name == null || name.isBlank()) {
            errors.add("name must not be blank");
        }
        if (age < 0 || age > 150) {
            errors.add("age must be between 0 and 150");
        }
        if (roles == null || roles.isEmpty()) {
            errors.add("roles must not be empty");
        }
        return errors;
    }

    @Benchmark
    public List<String> guava() {
        List<String> errors = new ArrayList<>();
        try {
            Preconditions.checkArgument(name != null && !name.isBlank(), "name must not be blank");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        try {
            Preconditions.checkArgument(age >= 0 && age <= 150, "age must be between 0 and 150");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        try {
            Preconditions.checkArgument(roles != null && !roles.isEmpty(), "roles must not be empty");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        return errors;
    }

    @Benchmark
    public List<String> spring() {
        List<String> errors = new ArrayList<>();
        try {
            Assert.hasText(name, "name must not be blank");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        try {
            Assert.isTrue(age >= 0 && age <= 150, "age must be between 0 and 150");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        try {
            Assert.notEmpty(roles, "roles must not be empty");
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        return errors;
    }

    @Benchmark
    public List<String> commonsLang() {
        List<String> errors = new ArrayList<>();
        try {
            Validate.notBlank(name, "name");
        } catch (RuntimeException e) {
            errors.add(e.getMessage());
        }
        try {
            Validate.inclusiveBetween(0, 150, age);
        } catch (IllegalArgumentException e) {
            errors.add(e.getMessage());
        }
        try {
            Validate.notEmpty(roles, "roles");
        } catch (RuntimeException e) {
            errors.add(e.getMessage());
        }
        return errors;
    }

    @Benchmark
    public Object assertions() {
        return Asserts.collect(v -> {
            v.that(name).as("name").isNotBlank();
            v.that(age).as("age").isBetween(0, 150);
            v.that(roles).as("roles").isNotEmpty();
        });
    }
}
