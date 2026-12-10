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
package io.github.ones1kk.assertion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.collection.Tuple;
import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.core.ThrowingConsumer;
import io.github.ones1kk.assertion.failure.Violations;
import io.github.ones1kk.assertion.number.Tolerance;
import io.github.ones1kk.assertion.object.ObjectAssert;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Every check of every assert class on a null actual value: it fails (or passes, for the checks about null) and never
 * throws anything but a usage error. Covers the null branch of the inline form of each check.
 */
class NullActualTest {

    // checks that accept a null actual value
    private static final Set<String> PASS_ON_NULL = Set.of("isNull", "isNullOrEmpty", "isNotEqualTo", "isNotSameAs",
            "isNotIn", "isNotEqualToIgnoringCase", "doesNotThrowAnyException");

    // not checks: configuration and navigation
    private static final Set<String> NOT_CHECKS = Set.of("as", "describedAs", "withFailMessage", "withRepresentation",
            "withMessageFormatter", "withExceptionFactory", "withException", "withCode", "equals", "hashCode", "toString");

    @Test
    void everyCheckFailsOnNullWithoutAnotherException() throws Exception {
        int checks = 0;
        for (Method entry : Validation.class.getDeclaredMethods()) {
            if (!Modifier.isPublic(entry.getModifiers()) || entry.getName().equals("violations")
                    || entry.getParameterTypes()[0].isPrimitive()) {
                continue;
            }
            Object[] entryArgs = entry.getParameterCount() == 1 ? new Object[] {null}
                    : new Object[] {null, (AssertFactory<Object, ObjectAssert<Object>>) ObjectAssert::new};
            for (Method check : entry.invoke(new Validation(), entryArgs).getClass().getMethods()) {
                if (Modifier.isStatic(check.getModifiers()) || check.getDeclaringClass() == Object.class
                        || NOT_CHECKS.contains(check.getName())
                        || !AbstractAssert.class.isAssignableFrom(check.getReturnType())) {
                    continue;
                }
                Object[] args = new Object[check.getParameterCount()];
                for (int i = 0; i < args.length; i++) {
                    args[i] = sample(check.getParameterTypes()[i]);
                }
                Validation validation = new Validation();
                Object assertion = entry.invoke(validation, entryArgs);
                try {
                    check.invoke(assertion, args);
                } catch (InvocationTargetException e) {
                    // a sample of the erased parameter type may not fit the assert's type argument
                    if (!(e.getCause() instanceof ClassCastException)) {
                        assertTrue(e.getCause() instanceof IllegalArgumentException, check + ": " + e.getCause());
                    }
                    continue;
                }
                checks++;
                Violations violations = validation.violations();
                if (!PASS_ON_NULL.contains(check.getName())) {
                    assertTrue(violations.list().size() <= 1, check.toString());
                    if (check.getReturnType().isInstance(assertion)) {
                        assertEquals(1, violations.list().size(), check + " passed on null");
                    }
                }
            }
        }
        assertTrue(checks > 500, String.valueOf(checks));
    }

    private static Object sample(Class<?> type) {
        if (type == int.class) {
            return 1;
        }
        if (type == long.class) {
            return 1L;
        }
        if (type == double.class) {
            return 1.0;
        }
        if (type == float.class) {
            return 1.0f;
        }
        if (type == short.class) {
            return (short) 1;
        }
        if (type == byte.class) {
            return (byte) 1;
        }
        if (type == char.class) {
            return 'a';
        }
        if (type == boolean.class) {
            return true;
        }
        if (type.isArray()) {
            Object array = Array.newInstance(type.getComponentType(), 1);
            if (!type.getComponentType().isPrimitive()) {
                Array.set(array, 0, sample(type.getComponentType()));
            }
            return array;
        }
        Map<Class<?>, Object> samples = Map.ofEntries(
                Map.entry(String.class, "a"), Map.entry(CharSequence.class, "a"), Map.entry(Object.class, "a"),
                Map.entry(Comparable.class, "a"), Map.entry(Class.class, String.class), Map.entry(Iterable.class, List.of("a")),
                Map.entry(List.class, List.of("a")), Map.entry(Tolerance.class, Asserts.within(1)),
                Map.entry(Number.class, 1), Map.entry(Integer.class, 1), Map.entry(Long.class, 1L), Map.entry(Double.class, 1.0),
                Map.entry(Float.class, 1.0f), Map.entry(Short.class, (short) 1), Map.entry(Byte.class, (byte) 1),
                Map.entry(Character.class, 'a'), Map.entry(Boolean.class, true), Map.entry(BigDecimal.class, BigDecimal.ONE),
                Map.entry(BigInteger.class, BigInteger.ONE), Map.entry(Pattern.class, Pattern.compile("a")),
                Map.entry(Path.class, Path.of("a")), Map.entry(Instant.class, Instant.EPOCH),
                Map.entry(LocalDate.class, LocalDate.EPOCH), Map.entry(LocalDateTime.class, LocalDateTime.MIN),
                Map.entry(LocalTime.class, LocalTime.MIDNIGHT), Map.entry(Month.class, Month.MAY),
                Map.entry(MonthDay.class, MonthDay.of(1, 1)), Map.entry(Year.class, Year.of(2000)),
                Map.entry(OffsetDateTime.class, OffsetDateTime.MIN), Map.entry(Tuple.class, Tuple.of("a")),
                Map.entry(ZonedDateTime.class, ZonedDateTime.of(LocalDateTime.MIN, java.time.ZoneOffset.UTC)),
                Map.entry(Map.Entry.class, Map.entry("a", "a")), Map.entry(Map.class, Map.of("a", "a")),
                Map.entry(Predicate.class, (Predicate<Object>) x -> true), Map.entry(Function.class, Function.identity()),
                Map.entry(Comparator.class, Comparator.naturalOrder()), Map.entry(AssertFactory.class,
                        (AssertFactory<Object, ObjectAssert<Object>>) ObjectAssert::new),
                Map.entry(ThrowingConsumer.class, (ThrowingConsumer<Object>) x -> { }),
                Map.entry(BiConsumer.class, (BiConsumer<Object, Object>) (x, y) -> { }),
                Map.entry(ArrayList.class, new ArrayList<>(List.of("a"))));
        return samples.get(type);
    }
}
