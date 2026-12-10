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

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;

import java.net.URI;
import org.junit.jupiter.api.Test;

class UriAssertTest {

    private static final URI FULL = URI.create("http://example.com:8080/a?q=1#f");

    @Test
    void components() {
        that(FULL).hasScheme("http").hasHost("example.com").hasPort(8080).hasPath("/a").hasQuery("q=1").hasFragment("f");
        that(URI.create("http://example.com")).hasNoPort().hasNoPath().hasNoQuery().hasNoFragment();
        that(URI.create("mailto:a@b.c")).hasNoHost().hasNoPath().hasScheme("mailto");
    }

    @Test
    void failures() {
        assertFails("""
                expected port: 80
                actual port  : -1
                but was      : http://example.com""", h -> h.on(that(URI.create("http://example.com"))).hasPort(80));
        assertFails("""
                expected scheme: "https"
                actual scheme  : "http"
                but was        : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasScheme("https"));
        assertFails("""
                expected host: "example.com"
                actual host  : null
                but was      : mailto:a@b.c""", h -> h.on(that(URI.create("mailto:a@b.c"))).hasHost("example.com"));
        assertFails("""
                expected path: "/b"
                actual path  : "/a"
                but was      : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasPath("/b"));
        assertFails("""
                expected query: "q=2"
                actual query  : "q=1"
                but was       : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasQuery("q=2"));
        assertFails("""
                expected fragment: "g"
                actual fragment  : "f"
                but was          : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasFragment("g"));
        assertFails("""
                expected to have no host
                actual host: "example.com"
                but was    : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasNoHost());
        assertFails("""
                expected to have no port
                actual port: 8080
                but was    : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasNoPort());
        assertFails("""
                expected to have no path
                actual path: "/a"
                but was    : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasNoPath());
        assertFails("""
                expected to have no query
                actual query: "q=1"
                but was     : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasNoQuery());
        assertFails("""
                expected to have no fragment
                actual fragment: "f"
                but was        : http://example.com:8080/a?q=1#f""", h -> h.on(that(FULL)).hasNoFragment());
        assertFails("""
                expected scheme: "http"
                but was        : null""", h -> h.on(that((URI) null)).hasScheme("http"));
    }

    @Test
    void nullArguments() {
        assertUsageError("expected must not be null", () -> that((URI) null).hasScheme(null));
        assertUsageError("expected must not be null", () -> that(FULL).hasHost(null));
        assertUsageError("expected must not be null", () -> that(FULL).hasPath(null));
        assertUsageError("expected must not be null", () -> that(FULL).hasQuery(null));
        assertUsageError("expected must not be null", () -> that(FULL).hasFragment(null));
    }
}
