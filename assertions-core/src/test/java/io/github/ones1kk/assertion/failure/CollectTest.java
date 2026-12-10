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
package io.github.ones1kk.assertion.failure;

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.Validation;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CollectTest {

    record Order(long amount, List<String> items, String customer) {
    }

    private static final Order BAD = new Order(-1, List.of(), "");

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void collectsEveryFailureInOrder() {
        Violations violations = Asserts.collect(v -> {
            v.that(BAD.amount()).as("amount").isPositive();
            v.that(BAD.items()).as("items").isNotEmpty();
            v.that(BAD.customer()).as("customer").isNotBlank();
        });
        assertEquals(List.of("amount", "items", "customer"),
                violations.list().stream().map(Failure::description).toList());
        assertEquals("""
                [amount]
                expected to be positive
                but was: -1L""", violations.list().get(0).message());
        assertEquals(3, violations.list().size());
    }

    @Test
    void passingChecksCollectNothing() {
        Violations violations = Asserts.collect(v -> {
            v.that(5).isPositive();
            v.that(List.of("a")).first().isEqualTo("a");
        });
        assertTrue(violations.isEmpty());
        assertEquals(List.of(), violations.list());
        assertEquals("no violations", violations.toString());
        violations.throwIfAny();
        violations.throwIfAny(x -> new IllegalStateException());
        Asserts.checkAll(v -> v.that("a").isEqualTo("a"));
    }

    @Test
    void aFailedCheckDoesNotStopTheChain() {
        Violations violations = Asserts.collect(v -> v.that(-1).isPositive().isGreaterThan(10).isEqualTo(-1));
        assertEquals(2, violations.list().size());
    }

    @Test
    void aFailedNavigationIsOneFailureAndSkipsTheDerivedChain() {
        Violations violations = Asserts.collect(v -> {
            v.that(List.<String>of()).as("items").first().isEqualTo("a").isNotNull().isEqualTo("b");
            v.that(List.of("x")).element(0).isEqualTo("y");
        });
        assertEquals(2, violations.list().size());
        assertEquals("items", violations.list().get(0).description());
        assertEquals("""
                expected: "y"
                but was : "x\"""", violations.list().get(1).message());
    }

    @Test
    void nestedRequirementsAreCollectedAsOneFailure() {
        Violations violations = Asserts.collect(v -> v.that(BAD).satisfies(
                o -> that(o.amount()).isPositive(),
                o -> that(o.items()).isNotEmpty()));
        assertEquals(1, violations.list().size());
        assertEquals("expected to be positive\nbut was: -1L", violations.list().get(0).message());
    }

    @Test
    void usageErrorsAndOtherExceptionsPropagate() {
        List<String> ran = new ArrayList<>();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Asserts.collect(v -> {
            v.that(-1).isPositive();
            ran.add("before");
            v.that(5).isBetween(9, 1);
            ran.add("after");
        }));
        assertEquals(List.of("before"), ran);
        assertTrue(e.getMessage().contains("must not be"), e.getMessage());
        IllegalStateException own = new IllegalStateException("boom");
        assertSame(own, assertThrows(IllegalStateException.class, () -> Asserts.collect(v -> {
            throw own;
        })));
        assertThrows(IllegalArgumentException.class, () -> Asserts.collect(null));
        assertThrows(IllegalArgumentException.class, () -> Asserts.checkAll(null));
    }

    @Test
    void checksOutsideTheValidationStillThrow() {
        assertThrows(AssertException.class, () -> Asserts.collect(v -> that(-1).isPositive()));
    }

    @Test
    void checkAllThrowsOneExceptionWithEveryFailure() {
        Asserts.setDefaultExceptionFactory((failure, cause) -> new IllegalStateException(failure.message()));
        ViolationsException e = assertThrows(ViolationsException.class, () -> Asserts.checkAll(v -> {
            v.that(BAD.amount()).as("amount").isPositive();
            v.that(BAD.items()).as("items").isNotEmpty();
            v.that(BAD.customer()).isNotBlank();
        }));
        assertEquals("""
                3 checks failed
                1) [amount]
                   expected to be positive
                   but was: -1L
                2) [items]
                   expected not to be empty
                   but was: []
                3) expected not to be blank
                   but was: \"\"""", e.getMessage());
        assertEquals(3, e.failures().size());
        assertEquals(new Failure(null, null, e.getMessage(), List.of()), e.failure());
        assertEquals(e.getMessage(), Asserts.collect(v -> {
            v.that(BAD.amount()).as("amount").isPositive();
            v.that(BAD.items()).as("items").isNotEmpty();
            v.that(BAD.customer()).isNotBlank();
        }).toString());
    }

    @Test
    void oneFailureIsSingular() {
        ViolationsException e = assertThrows(ViolationsException.class, () -> Asserts.checkAll(v -> v.that(1).isZero()));
        assertEquals("1 check failed\n1) expected to be zero\n   but was: 1", e.getMessage());
    }

    @Test
    void throwIfAnyWithAFunction() {
        Violations violations = Asserts.collect(v -> v.that(1).isZero());
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> violations.throwIfAny(x -> new IllegalStateException(x.list().size() + " violations")));
        assertEquals("1 violations", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> violations.throwIfAny(null));
        IllegalStateException nul = assertThrows(IllegalStateException.class, () -> violations.throwIfAny(x -> null));
        assertEquals("the exception function returned null", nul.getMessage());
    }

    @Test
    void theValidationSeesTheFailuresSoFar() {
        List<Integer> sizes = new ArrayList<>();
        Asserts.collect((Validation v) -> {
            sizes.add(v.violations().list().size());
            v.that(1).isZero();
            sizes.add(v.violations().list().size());
        });
        assertEquals(List.of(0, 1), sizes);
    }

    @Test
    void customAssertsAreCollected() {
        Violations violations = Asserts.collect(v -> v.that(BAD.items(), io.github.ones1kk.assertion.collection.ListAssert::new)
                .hasSize(1).contains("a"));
        assertEquals(2, violations.list().size());
    }

    @Test
    void constructorsRejectBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Violations(null));
        List<Failure> withNull = new ArrayList<>();
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> new Violations(withNull));
        assertThrows(IllegalArgumentException.class, () -> new ViolationsException(null));
        assertThrows(IllegalArgumentException.class, () -> new ViolationsException(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new ViolationsException(withNull));
    }

    @Test
    void violationsExceptionIsSerializable() throws IOException, ClassNotFoundException {
        ViolationsException e = new ViolationsException(List.of(new Failure("c", "d", "m", List.of())));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(e);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            ViolationsException read = (ViolationsException) in.readObject();
            assertEquals(e.failures(), read.failures());
            assertEquals(e.getMessage(), read.getMessage());
        }
    }
}
