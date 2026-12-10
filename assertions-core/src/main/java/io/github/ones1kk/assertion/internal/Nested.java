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
package io.github.ones1kk.assertion.internal;

import io.github.ones1kk.assertion.message.Fact;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Runs nested requirements and lays out their failures. */
public final class Nested {

    /** A nested requirement. */
    @FunctionalInterface
    public interface Action {

        void run() throws Throwable;
    }

    /** A failed nested requirement: what was checked and how it failed. */
    public record NestedFailure(String label, @Nullable Object subject, RuntimeException error) {
    }

    private static final int MAX_NESTED = 10;

    // the failure this library threw last on this thread; written only when a check fails
    private static final ThreadLocal<WeakReference<RuntimeException>> LAST = new ThreadLocal<>();

    private Nested() {
    }

    /** Records {@code failure} as the failure this library throws now on this thread. */
    public static void thrown(RuntimeException failure) {
        LAST.set(new WeakReference<>(failure));
    }

    /**
     * Runs a requirement; returns its failure or null. A failure is an exception that this library threw for a failed
     * check, recognized by identity whatever its type. Other throwables propagate, checked ones wrapped.
     */
    public static @Nullable RuntimeException check(Action action) {
        try {
            action.run();
            return null;
        } catch (RuntimeException e) {
            WeakReference<RuntimeException> last = LAST.get();
            if (last != null && last.get() == e) {
                LAST.remove();
                return e;
            }
            throw e;
        } catch (Error e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /** The facts listing nested failures: at most ten, then a count of the rest. */
    public static List<Fact> facts(List<NestedFailure> failures) {
        List<Fact> facts = new ArrayList<>();
        for (int i = 0; i < Math.min(failures.size(), MAX_NESTED); i++) {
            NestedFailure failure = failures.get(i);
            facts.add(Fact.rendered(failure.label(), r -> r.toStringOf(failure.subject()) + "\n"
                    + indent(String.valueOf(failure.error().getMessage()))));
        }
        if (failures.size() > MAX_NESTED) {
            facts.add(Fact.statement("... (" + (failures.size() - MAX_NESTED) + " more)"));
        }
        return facts;
    }

    public static String indent(String text) {
        return "  " + text.replace("\n", "\n  ");
    }
}
