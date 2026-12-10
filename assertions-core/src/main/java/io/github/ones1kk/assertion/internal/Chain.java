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

import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.FailureCarrier;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * The state of one assertion chain and the pipeline that turns facts into a failure. {@code AbstractAssert} keeps an
 * instance in a private field and registers a reader with {@link #install(Function)}; library code in other packages
 * reaches it through {@link #of(Object)}, so the assert classes need no public or protected member for it.
 */
public final class Chain {

    private static final Object[] NONE = {};

    private static volatile @Nullable Function<Object, @Nullable Chain> reader;

    private static volatile @Nullable Function<Object, Chain> creator;

    private @Nullable String description;

    private @Nullable Object[] descriptionArgs = NONE;

    private @Nullable String failMessage;

    private @Nullable Object[] failMessageArgs = NONE;

    private @Nullable Representation representation;

    private @Nullable MessageFormatter formatter;

    private @Nullable ExceptionFactory exceptionFactory;

    private @Nullable String code;

    private FailureHandler handler = FailureHandler.THROWING;

    private boolean skipped;

    /**
     * Registers how the chain of an assert object is read and created. Called once, by {@code AbstractAssert}.
     *
     * @param chainReader returns the chain of an assert object, or null when it has none yet
     * @param chainCreator returns the chain of an assert object, creating it when it has none yet
     */
    public static void install(Function<Object, @Nullable Chain> chainReader, Function<Object, Chain> chainCreator) {
        reader = chainReader;
        creator = chainCreator;
    }

    /** The chain of {@code assertion}, an {@code AbstractAssert}, created when it has none yet. */
    public static Chain of(Object assertion) {
        Function<Object, Chain> c = creator;
        if (c == null) {
            throw new IllegalStateException("AbstractAssert is not initialized");
        }
        return c.apply(assertion);
    }

    /** The chain of {@code assertion}, or null when it has none yet. */
    public static @Nullable Chain peek(Object assertion) {
        Function<Object, @Nullable Chain> r = reader;
        if (r == null) {
            throw new IllegalStateException("AbstractAssert is not initialized");
        }
        return r.apply(assertion);
    }

    /** Whether the chain of {@code assertion} skips every later check. */
    public static boolean skipped(Object assertion) {
        Chain chain = peek(assertion);
        return chain != null && chain.skipped;
    }

    /**
     * Builds a failure from {@code facts} with the process defaults, for a failure outside any chain.
     *
     * @param facts the facts of the failure
     * @return the failure
     */
    public static Failure standalone(Fact... facts) {
        return new Chain().failure(Arrays.asList(facts), null);
    }

    /**
     * Creates the exception for a failure outside any chain with the process default factory, and records it as
     * thrown so that an enclosing nested requirement recognizes it.
     *
     * @param failure the failure
     * @param cause the cause; may be null
     * @return the exception, for the caller to throw
     */
    public static RuntimeException raise(Failure failure, @Nullable Throwable cause) {
        RuntimeException e = GlobalConfiguration.exceptionFactory().create(failure, cause);
        if (e == null) {
            throw new IllegalStateException("the exception factory returned null");
        }
        Nested.thrown(e);
        return e;
    }

    public Chain copy() {
        Chain c = new Chain();
        c.description = description;
        c.descriptionArgs = descriptionArgs;
        c.failMessage = failMessage;
        c.failMessageArgs = failMessageArgs;
        c.representation = representation;
        c.formatter = formatter;
        c.exceptionFactory = exceptionFactory;
        c.code = code;
        c.handler = handler;
        c.skipped = skipped;
        return c;
    }

    public void describe(String text) {
        description = text;
        descriptionArgs = NONE;
    }

    public void describe(String text, @Nullable Object @Nullable [] args) {
        description = text;
        descriptionArgs = args == null ? NONE : args;
    }

    public void failMessage(String message) {
        failMessage = message;
        failMessageArgs = NONE;
    }

    public void failMessage(String message, @Nullable Object @Nullable [] args) {
        failMessage = message;
        failMessageArgs = args == null ? NONE : args;
    }

    public void representation(Representation value) {
        representation = value;
    }

    public void formatter(MessageFormatter value) {
        formatter = value;
    }

    public void exceptionFactory(ExceptionFactory value) {
        exceptionFactory = value;
    }

    public void code(String value) {
        code = value;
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
        return r != null ? r : GlobalConfiguration.representation();
    }

    /**
     * Builds the failure from {@code facts} and {@code butWas} and hands it to the failure handler. Does nothing on a
     * skipped chain. A message override replaces {@code facts} and {@code butWas}.
     *
     * @param facts the facts of the failure
     * @param butWas the trailing fact that shows the actual value, or null for none
     * @param cause the cause of the exception
     */
    public void report(Fact[] facts, @Nullable Fact butWas, @Nullable Throwable cause) {
        report(null, facts, butWas, cause);
    }

    /**
     * As {@link #report(Fact[], Fact, Throwable)}, with the error code used when the chain has none of its own.
     *
     * @param defaultCode the error code of the check, or null
     * @param facts the facts of the failure
     * @param butWas the trailing fact that shows the actual value, or null for none
     * @param cause the cause of the exception
     */
    public void report(@Nullable String defaultCode, Fact[] facts, @Nullable Fact butWas, @Nullable Throwable cause) {
        // nothing is built or rendered on a skipped chain
        if (skipped) {
            return;
        }
        List<Fact> all = new ArrayList<>();
        if (failMessage != null) {
            all.add(Fact.statement(Templates.format(failMessage, failMessageArgs)));
        } else {
            all.addAll(Arrays.asList(facts));
            if (butWas != null) {
                all.add(butWas);
            }
        }
        String c = code;
        handler.handle(failure(all, c != null ? c : defaultCode), cause, effectiveExceptionFactory());
    }

    /**
     * Reports the failure of a nested chain through this chain. Without a description, message override or code the
     * nested failure passes through unchanged; otherwise this chain reports it under its own description and code,
     * with the nested exception as the cause.
     *
     * @param nested the exception the nested chain threw
     */
    public void reportNested(RuntimeException nested) {
        if (skipped) {
            return;
        }
        if (description == null && failMessage == null && code == null) {
            String text = String.valueOf(nested.getMessage());
            Failure failure = nested instanceof FailureCarrier carrier && carrier.failure() != null
                    ? carrier.failure()
                    : new Failure(null, null, text, List.of(new Failure.Detail(text, null)));
            // the factory returns the nested exception itself, so a throwing handler rethrows it with its own type
            // and stack trace, and a collecting handler still receives the failure as data
            handler.handle(failure, nested.getCause(), (f, c) -> nested);
            return;
        }
        String text = failMessage != null
                ? Templates.format(failMessage, failMessageArgs)
                : String.valueOf(nested.getMessage());
        handler.handle(failure(List.of(Fact.statement(text)), code), nested, effectiveExceptionFactory());
    }

    private Failure failure(List<Fact> facts, @Nullable String failureCode) {
        Representation r = effectiveRepresentation();
        // each value is rendered once, so the message and the details show the same text
        List<Fact> rendered = new ArrayList<>(facts.size());
        List<Failure.Detail> details = new ArrayList<>(facts.size());
        for (Fact fact : facts) {
            if (fact.hasValue()) {
                String text = String.valueOf(fact.valueText(r));
                rendered.add(Fact.text(fact.label(), text));
                details.add(new Failure.Detail(fact.label(), text));
            } else {
                rendered.add(fact);
                details.add(new Failure.Detail(fact.label(), null));
            }
        }
        String d = description();
        return new Failure(failureCode, d, formatter().format(d, List.copyOf(rendered), r), details);
    }

    private ExceptionFactory effectiveExceptionFactory() {
        ExceptionFactory f = exceptionFactory;
        return f != null ? f : GlobalConfiguration.exceptionFactory();
    }

    private @Nullable String description() {
        String d = description;
        return d == null ? null : Templates.format(d, descriptionArgs);
    }

    private MessageFormatter formatter() {
        MessageFormatter f = formatter;
        return f != null ? f : GlobalConfiguration.formatter();
    }
}
