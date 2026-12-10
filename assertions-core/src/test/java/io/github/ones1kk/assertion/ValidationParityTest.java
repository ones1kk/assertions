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

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.object.ObjectAssert;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** Keeps the overloads of {@link Validation} in step with the {@code that} overloads of {@link Asserts}. */
class ValidationParityTest {

    // the code-under-test family stays on Asserts only
    private static final Set<String> NOT_MIRRORED = Set.of("thatThrownBy", "thatCode", "thatExceptionOfType");

    @Test
    void validationHasEveryThatOverloadOfAsserts() {
        Set<String> asserts = new TreeSet<>();
        for (Method m : Asserts.class.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && Modifier.isStatic(m.getModifiers())
                    && m.getName().startsWith("that") && !NOT_MIRRORED.contains(m.getName())) {
                asserts.add(signature(m));
            }
        }
        Set<String> validation = new TreeSet<>();
        for (Method m : Validation.class.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && !m.getName().equals("violations")) {
                assertTrue(!Modifier.isStatic(m.getModifiers()), m + " must be an instance method");
                validation.add(signature(m));
            }
        }
        assertEquals(61, asserts.size());
        assertEquals(asserts, validation);
    }

    @Test
    void everyOverloadCreatesTheSameAssertAndCollects() throws Exception {
        Validation validation = new Validation();
        int count = 0;
        for (Method m : Validation.class.getDeclaredMethods()) {
            if (!Modifier.isPublic(m.getModifiers()) || m.getName().equals("violations")) {
                continue;
            }
            Object[] args = new Object[m.getParameterCount()];
            for (int i = 0; i < args.length; i++) {
                args[i] = defaultValue(m.getParameterTypes()[i]);
            }
            Object created = m.invoke(validation, args);
            Object expected = Asserts.class.getMethod(m.getName(), m.getParameterTypes()).invoke(null, args);
            assertEquals(expected.getClass(), created.getClass(), m.toString());
            ((AbstractAssert<?, ?>) created).isInstanceOf(Void.class);
            count++;
        }
        assertEquals(count, validation.violations().list().size());
    }

    private static Object defaultValue(Class<?> type) {
        if (type == AssertFactory.class) {
            return (AssertFactory<Object, ObjectAssert<Object>>) ObjectAssert::new;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return 'a';
        }
        if (type.isPrimitive()) {
            return java.lang.reflect.Array.get(java.lang.reflect.Array.newInstance(type, 1), 0);
        }
        return null;
    }

    private static String signature(Method m) {
        return m.getGenericReturnType().getTypeName() + " " + m.getName() + Arrays.toString(m.getGenericParameterTypes());
    }
}
