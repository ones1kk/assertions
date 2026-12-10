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
package io.github.ones1kk.assertion.lang;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link Class} objects. */
public final class ClassAssert extends AbstractAssert<ClassAssert, Class<?>> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code ClassAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public ClassAssert(@Nullable Class<?> actual) {
        super(actual);
    }

    /**
     * Verifies that the actual class is an interface.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not an interface
     */
    public ClassAssert isInterface() {
        Class<?> t = actual;
        if (t != null && t.isInterface()) {
            return self();
        }
        return fail(Fact.statement("expected to be an interface"));
    }

    /**
     * Verifies that the actual class is not an interface.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or an interface
     */
    public ClassAssert isNotInterface() {
        Class<?> t = actual;
        if (t != null && !t.isInterface()) {
            return self();
        }
        return fail(Fact.statement("expected not to be an interface"));
    }

    /**
     * Verifies that the actual class is an annotation.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not an annotation
     */
    public ClassAssert isAnnotation() {
        Class<?> t = actual;
        if (t != null && t.isAnnotation()) {
            return self();
        }
        return fail(Fact.statement("expected to be an annotation"));
    }

    /**
     * Verifies that the actual class is an enum.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not an enum
     */
    public ClassAssert isEnum() {
        Class<?> t = actual;
        if (t != null && t.isEnum()) {
            return self();
        }
        return fail(Fact.statement("expected to be an enum"));
    }

    /**
     * Verifies that the actual class is a record.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a record
     */
    public ClassAssert isRecord() {
        Class<?> t = actual;
        if (t != null && t.isRecord()) {
            return self();
        }
        return fail(Fact.statement("expected to be a record"));
    }

    /**
     * Verifies that the actual class is an array.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not an array
     */
    public ClassAssert isArray() {
        Class<?> t = actual;
        if (t != null && t.isArray()) {
            return self();
        }
        return fail(Fact.statement("expected to be an array"));
    }

    /**
     * Verifies that the actual class is a primitive type.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a primitive type
     */
    public ClassAssert isPrimitive() {
        Class<?> t = actual;
        if (t != null && t.isPrimitive()) {
            return self();
        }
        return fail(Fact.statement("expected to be a primitive type"));
    }

    /**
     * Verifies that the actual class is final.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not final
     */
    public ClassAssert isFinal() {
        Class<?> t = actual;
        if (t != null && Modifier.isFinal(t.getModifiers())) {
            return self();
        }
        return fail(Fact.statement("expected to be final"));
    }

    /**
     * Verifies that the actual class is not final.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or final
     */
    public ClassAssert isNotFinal() {
        Class<?> t = actual;
        if (t != null && !Modifier.isFinal(t.getModifiers())) {
            return self();
        }
        return fail(Fact.statement("expected not to be final"));
    }

    /**
     * Verifies that the actual class is abstract ({@code Modifier.isAbstract}: true for interfaces).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not abstract
     */
    public ClassAssert isAbstract() {
        Class<?> t = actual;
        if (t != null && Modifier.isAbstract(t.getModifiers())) {
            return self();
        }
        return fail(Fact.statement("expected to be abstract"));
    }

    /**
     * Verifies that the actual class is an anonymous class.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not an anonymous class
     */
    public ClassAssert isAnonymousClass() {
        Class<?> t = actual;
        if (t != null && t.isAnonymousClass()) {
            return self();
        }
        return fail(Fact.statement("expected to be an anonymous class"));
    }

    /**
     * Verifies that the actual class is a member class.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a member class
     */
    public ClassAssert isMemberClass() {
        Class<?> t = actual;
        if (t != null && t.isMemberClass()) {
            return self();
        }
        return fail(Fact.statement("expected to be a member class"));
    }

    /**
     * Verifies that the actual class is a local class.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a local class
     */
    public ClassAssert isLocalClass() {
        Class<?> t = actual;
        if (t != null && t.isLocalClass()) {
            return self();
        }
        return fail(Fact.statement("expected to be a local class"));
    }

    /**
     * Verifies that the actual class is a subtype of {@code other}, directly or not.
     *
     * @param other the supertype
     * @return this assert
     * @throws AssertException if the actual value is null or not assignable to {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public ClassAssert isAssignableTo(Class<?> other) {
        Args.notNull(other, "other");
        Class<?> t = actual;
        if (t != null && other.isAssignableFrom(t)) {
            return self();
        }
        return fail(Fact.of("expected to be assignable to", other));
    }

    /**
     * Verifies that {@code other} is a subtype of the actual class.
     *
     * @param other the subtype
     * @return this assert
     * @throws AssertException if the actual value is null or not assignable from {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public ClassAssert isAssignableFrom(Class<?> other) {
        Args.notNull(other, "other");
        Class<?> t = actual;
        if (t != null && t.isAssignableFrom(other)) {
            return self();
        }
        return fail(Fact.of("expected to be assignable from", other));
    }

    /**
     * Verifies that {@code other} is not a subtype of the actual class.
     *
     * @param other the class
     * @return this assert
     * @throws AssertException if the actual value is null or assignable from {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public ClassAssert isNotAssignableFrom(Class<?> other) {
        Args.notNull(other, "other");
        Class<?> t = actual;
        if (t != null && !t.isAssignableFrom(other)) {
            return self();
        }
        return fail(Fact.of("expected not to be assignable from", other));
    }

    /**
     * Verifies that the direct superclass of the actual class is {@code expected}.
     *
     * @param expected the expected superclass
     * @return this assert
     * @throws AssertException if the actual value is null or has another direct superclass
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public ClassAssert hasSuperclass(Class<?> expected) {
        Args.notNull(expected, "expected");
        return expectValue("superclass", expected, Class::getSuperclass);
    }

    /**
     * Verifies that the actual class carries the annotation {@code annotation}, which must be retained at run time.
     *
     * @param annotation the annotation type
     * @return this assert
     * @throws AssertException if the actual value is null or lacks the annotation
     * @throws IllegalArgumentException if {@code annotation} is null
     */
    public ClassAssert hasAnnotation(Class<? extends Annotation> annotation) {
        Args.notNull(annotation, "annotation");
        Class<?> t = actual;
        if (t == null) {
            return fail(Fact.of("expected to have annotation", annotation));
        }
        if (t.isAnnotationPresent(annotation)) {
            return self();
        }
        List<Class<?>> types = new ArrayList<>();
        for (Annotation a : t.getAnnotations()) {
            types.add(a.annotationType());
        }
        return fail(Fact.of("expected to have annotation", annotation), Fact.of("actual annotations", types));
    }
}
