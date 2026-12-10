// A published Java module: compiled with JDK 21 for Java 17, a module descriptor, javadoc and a coverage gate.
plugins {
    `java-library`
    `jvm-test-suite`
    jacoco
}

val libs = the<VersionCatalogsExtension>().named("libs")
val junit = libs.findVersion("junit").get().requiredVersion

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
    options.encoding = "UTF-8"
}

tasks.compileJava {
    // -varargs: @SafeVarargs methods pass their (read-only) arrays to validation and list helpers.
    options.compilerArgs.addAll(listOf("-Xlint:all,-varargs", "-Werror"))
}

// Tests run on JDK 21 unless -PtestJdk=<major> is given (CI matrix).
val testJdk = providers.gradleProperty("testJdk").map(String::toInt).orElse(21)

testing {
    suites {
        // Unit tests: src/test/java has no module descriptor, so they run on the class path.
        named<JvmTestSuite>("test") {
            useJUnitJupiter(junit)
        }
        // The consumer's view: src/moduleTest/java has a module descriptor, so this suite runs on the module path.
        register<JvmTestSuite>("moduleTest") {
            useJUnitJupiter(junit)
            dependencies {
                implementation(project())
            }
            targets.all {
                testTask.configure {
                    shouldRunAfter(tasks.named("test"))
                }
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = testJdk.map(JavaLanguageVersion::of)
    }
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        docEncoding = "UTF-8"
        charSet = "UTF-8"
        // Javadoc is part of the API: a missing or broken comment fails the build.
        addBooleanOption("Xdoclint:all", true)
        addBooleanOption("Xwerror", true)
    }
}

jacoco {
    toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.90".toBigDecimal()
            }
            limit {
                counter = "BRANCH"
                minimum = "0.85".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(testing.suites.named("moduleTest"), tasks.javadoc, tasks.jacocoTestCoverageVerification)
}
