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
package io.github.ones1kk.assertion.io;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * Components of a URI or URL as the object reports them. No default-port substitution. Not meant for extension
 * outside the library.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractUriAssert<SELF extends AbstractUriAssert<SELF, A>, A> extends AbstractAssert<SELF, A> {

    AbstractUriAssert(@Nullable A actual) {
        super(actual);
    }

    abstract @Nullable String scheme(A actual);

    abstract @Nullable String host(A actual);

    abstract int port(A actual);

    abstract @Nullable String path(A actual);

    abstract @Nullable String query(A actual);

    abstract @Nullable String fragment(A actual);

    /**
     * Verifies that the scheme is {@code expected}.
     *
     * @param expected the expected scheme
     * @return this assert
     * @throws AssertException if the actual value is null or has another scheme
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasScheme(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("scheme", expected, this::scheme);
    }

    /**
     * Verifies that the host is {@code expected}.
     *
     * @param expected the expected host
     * @return this assert
     * @throws AssertException if the actual value is null or has another host
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasHost(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("host", expected, this::host);
    }

    /**
     * Verifies that there is no host (null or empty).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a host
     */
    public SELF hasNoHost() {
        return expectNo("host", a -> blank(host(a)), this::host);
    }

    /**
     * Verifies that the port is {@code expected}. No default port is substituted.
     *
     * @param expected the expected port
     * @return this assert
     * @throws AssertException if the actual value is null or has another port
     */
    public SELF hasPort(int expected) {
        return expectValue("port", expected, this::port);
    }

    /**
     * Verifies that there is no port ({@code -1}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a port
     */
    public SELF hasNoPort() {
        return expectNo("port", a -> port(a) == -1, this::port);
    }

    /**
     * Verifies that the path is {@code expected}.
     *
     * @param expected the expected path
     * @return this assert
     * @throws AssertException if the actual value is null or has another path
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasPath(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("path", expected, this::path);
    }

    /**
     * Verifies that there is no path (null or empty).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a path
     */
    public SELF hasNoPath() {
        return expectNo("path", a -> blank(path(a)), this::path);
    }

    /**
     * Verifies that the query is {@code expected}.
     *
     * @param expected the expected query
     * @return this assert
     * @throws AssertException if the actual value is null or has another query
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasQuery(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("query", expected, this::query);
    }

    /**
     * Verifies that there is no query.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a query
     */
    public SELF hasNoQuery() {
        return expectNo("query", a -> query(a) == null, this::query);
    }

    /**
     * Verifies that the fragment is {@code expected}.
     *
     * @param expected the expected fragment
     * @return this assert
     * @throws AssertException if the actual value is null or has another fragment
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasFragment(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("fragment", expected, this::fragment);
    }

    /**
     * Verifies that there is no fragment.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a fragment
     */
    public SELF hasNoFragment() {
        return expectNo("fragment", a -> fragment(a) == null, this::fragment);
    }

    private SELF expectNo(String component, Predicate<A> absent, Function<A, ?> getter) {
        return expect(absent, List.of(Fact.statement("expected to have no " + component)),
                a -> List.of(Fact.of("actual " + component, getter.apply(a))));
    }

    private static boolean blank(@Nullable String component) {
        return component == null || component.isEmpty();
    }
}
