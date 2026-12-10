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
package io.github.ones1kk.assertion.optional;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Numbers;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.number.Tolerance;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link OptionalDouble}s. */
public final class OptionalDoubleAssert extends AbstractAssert<OptionalDoubleAssert, OptionalDouble> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code OptionalDoubleAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public OptionalDoubleAssert(@Nullable OptionalDouble actual) {
        super(actual);
    }

    /**
     * Verifies that a value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public OptionalDoubleAssert isPresent() {
        OptionalDouble a = actual;
        if (a != null && a.isPresent()) {
            return self();
        }
        return fail(Fact.statement("expected to be present"));
    }

    /**
     * Verifies that no value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or present
     */
    public OptionalDoubleAssert isEmpty() {
        OptionalDouble a = actual;
        if (a != null && a.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that the value {@code expected} is present, compared by {@link Double#compare}.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null, empty or holds another value
     */
    public OptionalDoubleAssert hasValue(double expected) {
        OptionalDouble a = actual;
        Fact expectation = Fact.of("expected to have value", expected);
        if (a == null || a.isEmpty()) {
            return fail(expectation);
        }
        double value = a.getAsDouble();
        return Double.compare(value, expected) == 0 ? self() : failComparing(expected, value, expectation);
    }

    /**
     * Verifies that a value is present and within {@code tolerance} of {@code expected}.
     *
     * @param expected the expected value
     * @param tolerance the allowed difference
     * @return this assert
     * @throws AssertException if the actual value is null, empty, NaN or not close
     * @throws IllegalArgumentException if {@code expected} is NaN or {@code tolerance} is null
     */
    public OptionalDoubleAssert hasValueCloseTo(double expected, Tolerance tolerance) {
        Args.check(!Double.isNaN(expected), "expected must not be NaN");
        Args.notNull(tolerance, "tolerance");
        OptionalDouble o = actual;
        if (o != null && o.isPresent() && close(o.getAsDouble(), expected, tolerance)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected value to be close to", expected), Fact.text("tolerance", tolerance.toString())));
        if (o != null) {
            facts.addAll(o.isPresent() && Double.isFinite(o.getAsDouble()) && Double.isFinite(expected) ? Numbers.differenceFact(new BigDecimal(o.getAsDouble()), new BigDecimal(expected)) : List.of());
        }
        return fail(facts.toArray(new Fact[0]));
    }

    private static boolean close(double value, double expected, Tolerance tolerance) {
        if (!Double.isFinite(value) || !Double.isFinite(expected)) {
            return value == expected;
        }
        return tolerance.accepts(new BigDecimal(value), new BigDecimal(expected));
    }
}
