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
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.ValueWrapper;

/**
 * The state of one assertion chain and the pipeline that turns facts into a failure. {@code AbstractAssert} keeps an
 * instance in a private field and registers a reader with {@link #install(Function)}; library code in other packages
 * reaches it through {@link #of(Object)}, so the assert classes need no public or protected member for it.
 */
public final class Chain {

    private static volatile @Nullable Function<Object, Chain> reader;

    private @Nullable String description;

    private @Nullable Object[] descriptionArgs = {};

    private @Nullable String failMessage;

    private @Nullable Object[] failMessageArgs = {};

    private @Nullable Representation representation;

    private @Nullable MessageFormatter formatter;

    private FailureHandler handler = FailureHandler.THROWING;

    private boolean skipped;

    /** Registers how the chain of an assert object is read. Called once, by {@code AbstractAssert}. */
    public static void install(Function<Object, Chain> chainReader) {
        reader = chainReader;
    }

    /** The chain of {@code assertion}, an {@code AbstractAssert}. */
    public static Chain of(Object assertion) {
        Function<Object, Chain> r = reader;
        if (r == null) {
            throw new IllegalStateException("AbstractAssert is not initialized");
        }
        return r.apply(assertion);
    }

    /** Whether the chain of {@code assertion} skips every later check. */
    public static boolean skipped(Object assertion) {
        return of(assertion).skipped;
    }

    public Chain copy() {
        Chain c = new Chain();
        c.description = description;
        c.descriptionArgs = descriptionArgs;
        c.failMessage = failMessage;
        c.failMessageArgs = failMessageArgs;
        c.representation = representation;
        c.formatter = formatter;
        c.handler = handler;
        c.skipped = skipped;
        return c;
    }

    public void describe(String text, @Nullable Object @Nullable [] args) {
        description = text;
        descriptionArgs = args == null ? new Object[0] : args;
    }

    public void failMessage(String message, @Nullable Object @Nullable [] args) {
        failMessage = message;
        failMessageArgs = args == null ? new Object[0] : args;
    }

    public void representation(Representation value) {
        representation = value;
    }

    public void formatter(MessageFormatter value) {
        formatter = value;
    }

    public void bind(FailureHandler value) {
        handler = value;
    }

    public boolean skipped() {
        return skipped;
    }

    /** Makes every later check of this chain do nothing. */
    public void skip() {
        skipped = true;
    }

    public Representation effectiveRepresentation() {
        Representation r = representation;
        return r != null ? r : Defaults.representation();
    }

    /**
     * Builds the failure from {@code facts} and {@code butWas} and hands it to the failure handler. Does nothing on a
     * skipped chain. A message override replaces {@code facts} and {@code butWas}.
     *
     * @param facts the facts of the failure
     * @param butWas the trailing fact that shows the actual value, or null for none
     * @param comparing whether the error carries {@code expected} and {@code actualValue} for IDE diffs
     * @param expected the expected value, when comparing
     * @param actualValue the actual value, when comparing
     * @param cause the cause of the error
     */
    public void report(Fact[] facts, @Nullable Fact butWas, boolean comparing, @Nullable Object expected,
                       @Nullable Object actualValue, @Nullable Throwable cause) {
        // nothing is built or rendered on a skipped chain
        if (skipped) {
            return;
        }
        Representation r = effectiveRepresentation();
        List<Fact> all = new ArrayList<>();
        if (failMessage != null) {
            all.add(Fact.statement(Templates.format(failMessage, failMessageArgs)));
        } else {
            all.addAll(Arrays.asList(facts));
            if (butWas != null) {
                all.add(butWas);
            }
        }
        String message = formatter().format(description(), List.copyOf(all), r);
        handler.handle(comparing
                ? new AssertionFailedError(message, ValueWrapper.create(expected, r.toStringOf(expected)),
                ValueWrapper.create(actualValue, r.toStringOf(actualValue)), cause)
                : new AssertionFailedError(message, cause));
    }

    /** Reports the failure of a nested assertion through this chain. */
    public void reportNested(AssertionError nested) {
        if (skipped) {
            return;
        }
        if (description == null && failMessage == null) {
            handler.handle(nested);
            return;
        }
        String text = failMessage != null
                ? Templates.format(failMessage, failMessageArgs)
                : String.valueOf(nested.getMessage());
        String message = formatter().format(description(), List.of(Fact.statement(text)), effectiveRepresentation());
        AssertionFailedError error;
        if (nested instanceof AssertionFailedError afe && afe.isExpectedDefined() && afe.isActualDefined()) {
            error = new AssertionFailedError(message, afe.getExpected(), afe.getActual(), nested);
        } else {
            error = new AssertionFailedError(message, nested);
        }
        handler.handle(error);
    }

    private @Nullable String description() {
        String d = description;
        return d == null ? null : Templates.format(d, descriptionArgs);
    }

    private MessageFormatter formatter() {
        MessageFormatter f = formatter;
        return f != null ? f : Defaults.formatter();
    }
}
