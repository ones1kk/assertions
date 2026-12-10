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

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class ClassAssertTest {

    @Retention(RetentionPolicy.RUNTIME)
    @interface Marker {
    }

    @Marker
    static class Marked {
    }

    record Point(int x) {
    }

    @Test
    void kinds() {
        Object anonymous = new Object() {
        };
        class Local {
        }
        that(Runnable.class).isInterface().isAbstract();
        that(Marker.class).isAnnotation().isInterface();
        that(TimeUnit.class).isEnum();
        that(Point.class).isRecord().isFinal().isMemberClass();
        that(int[].class).isArray();
        that(int.class).isPrimitive();
        that(String.class).isFinal().isNotInterface();
        that(AbstractList.class).isAbstract().isNotFinal();
        that(anonymous.getClass()).isAnonymousClass();
        that(Local.class).isLocalClass();
        that(Marked.class).hasAnnotation(Marker.class).isMemberClass();
    }

    @Test
    void kindFailures() {
        assertFails("""
                expected to be an interface
                but was: java.lang.String""", h -> h.on(that(String.class)).isInterface());
        assertFails("""
                expected not to be an interface
                but was: java.lang.Runnable""", h -> h.on(that(Runnable.class)).isNotInterface());
        assertFails("""
                expected to be an annotation
                but was: java.lang.String""", h -> h.on(that(String.class)).isAnnotation());
        assertFails("""
                expected to be an enum
                but was: java.lang.String""", h -> h.on(that(String.class)).isEnum());
        assertFails("""
                expected to be a record
                but was: java.lang.String""", h -> h.on(that(String.class)).isRecord());
        assertFails("""
                expected to be an array
                but was: java.lang.String""", h -> h.on(that(String.class)).isArray());
        assertFails("""
                expected to be a primitive type
                but was: java.lang.Integer""", h -> h.on(that(Integer.class)).isPrimitive());
        assertFails("""
                expected to be final
                but was: java.util.ArrayList""", h -> h.on(that(ArrayList.class)).isFinal());
        assertFails("""
                expected not to be final
                but was: java.lang.String""", h -> h.on(that(String.class)).isNotFinal());
        assertFails("""
                expected to be abstract
                but was: java.lang.String""", h -> h.on(that(String.class)).isAbstract());
        assertFails("""
                expected to be an anonymous class
                but was: java.lang.String""", h -> h.on(that(String.class)).isAnonymousClass());
        assertFails("""
                expected to be a member class
                but was: java.lang.String""", h -> h.on(that(String.class)).isMemberClass());
        assertFails("""
                expected to be a local class
                but was: java.lang.String""", h -> h.on(that(String.class)).isLocalClass());
        assertFails("""
                expected to be an interface
                but was: null""", h -> h.on(that((Class<?>) null)).isInterface());
    }

    @Test
    void hierarchy() {
        that(ArrayList.class).isAssignableTo(Collection.class).isAssignableTo(Iterable.class).hasSuperclass(AbstractList.class);
        that(List.class).isAssignableFrom(ArrayList.class).isNotAssignableFrom(String.class);
        assertFails("""
                expected to be assignable to: java.util.List
                but was                     : java.lang.String""", h -> h.on(that(String.class)).isAssignableTo(List.class));
        assertFails("""
                expected to be assignable from: java.lang.String
                but was                       : java.util.List""", h -> h.on(that(List.class)).isAssignableFrom(String.class));
        assertFails("""
                expected not to be assignable from: java.util.ArrayList
                but was                           : java.util.List""", h -> h.on(that(List.class)).isNotAssignableFrom(ArrayList.class));
        assertFails("""
                expected superclass: java.util.AbstractCollection
                actual superclass  : java.util.AbstractList
                but was            : java.util.ArrayList""", h -> h.on(that(ArrayList.class)).hasSuperclass(java.util.AbstractCollection.class));
        assertUsageError("other must not be null", () -> that((Class<?>) null).isAssignableTo(null));
        assertUsageError("other must not be null", () -> that(List.class).isAssignableFrom(null));
        assertUsageError("other must not be null", () -> that(List.class).isNotAssignableFrom(null));
        assertUsageError("expected must not be null", () -> that(List.class).hasSuperclass(null));
    }

    @Test
    void annotations() {
        assertFails("""
                expected to have annotation: io.github.ones1kk.assertion.lang.ClassAssertTest$Marker
                actual annotations         : []
                but was                    : java.lang.String""", h -> h.on(that(String.class)).hasAnnotation(Marker.class));
        assertFails("""
                expected to have annotation: java.lang.Deprecated
                actual annotations         : [io.github.ones1kk.assertion.lang.ClassAssertTest$Marker]
                but was                    : io.github.ones1kk.assertion.lang.ClassAssertTest$Marked""", h -> h.on(that(Marked.class)).hasAnnotation(Deprecated.class));
        assertUsageError("annotation must not be null", () -> that(String.class).hasAnnotation(null));
    }
}
