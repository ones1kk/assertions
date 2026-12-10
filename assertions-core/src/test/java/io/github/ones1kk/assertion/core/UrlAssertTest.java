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
package io.github.ones1kk.assertion.core;

import static io.github.ones1kk.assertion.core.Asserts.that;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import org.junit.jupiter.api.Test;

class UrlAssertTest {

    private static URL url(String text) throws MalformedURLException {
        return URI.create(text).toURL();
    }

    @Test
    void components() throws MalformedURLException {
        that(url("http://example.com:8080/a?q=1#f")).hasScheme("http").hasHost("example.com").hasPort(8080).hasPath("/a")
                .hasQuery("q=1").hasFragment("f");
        that(url("http://example.com")).hasNoPort().hasNoPath().hasNoQuery().hasNoFragment();
        that(url("mailto:a@b.c")).hasNoHost().hasScheme("mailto");
    }

    @Test
    void failures() throws MalformedURLException {
        URL plain = url("http://example.com");
        assertFails("""
                expected port: 80
                actual port  : -1
                but was      : http://example.com""", h -> that(plain).bind(h).hasPort(80));
        assertFails("""
                expected fragment: "x"
                actual fragment  : null
                but was          : http://example.com""", h -> that(plain).bind(h).hasFragment("x"));
        assertFails("""
                expected to have no host
                actual host: "example.com"
                but was    : http://example.com""", h -> that(plain).bind(h).hasNoHost());
        assertFails("""
                expected host: "a"
                but was      : null""", h -> that((URL) null).bind(h).hasHost("a"));
    }
}
