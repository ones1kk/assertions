import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    `java-library`
    `jvm-test-suite`
    jacoco
    alias(libs.plugins.maven.publish)
}

description = "Fluent, typed runtime checks for Java production code"

dependencies {
    api(libs.jspecify)
}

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
    // -varargs: the @SafeVarargs content methods pass their (read-only) arrays to validation and list helpers.
    options.compilerArgs.addAll(listOf("-Xlint:all,-varargs", "-Werror"))
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "assertions",
            "Implementation-Version" to project.version,
        )
    }
}

// Tests run on JDK 21 unless -PtestJdk=<major> is given (CI matrix).
val testJdk = providers.gradleProperty("testJdk").map(String::toInt).orElse(21)

testing {
    suites {
        // Unit tests: src/test/java has no module descriptor, so they run on the class path and may use internal.
        named<JvmTestSuite>("test") {
            useJUnitJupiter(libs.versions.junit.get())
        }
        // The consumer's view: src/moduleTest/java has a module descriptor, so this suite runs on the module path.
        register<JvmTestSuite>("moduleTest") {
            useJUnitJupiter(libs.versions.junit.get())
            dependencies {
                implementation(project())
            }
            targets.all {
                testTask.configure {
                    shouldRunAfter(tasks.named("test"))
                }
            }
        }
        // Bytes allocated by passing checks when the JIT cannot remove the assert object: escape analysis is off.
        register<JvmTestSuite>("allocationTest") {
            useJUnitJupiter(libs.versions.junit.get())
            dependencies {
                implementation(project())
            }
            targets.all {
                testTask.configure {
                    shouldRunAfter(tasks.named("test"))
                    jvmArgs("-XX:-DoEscapeAnalysis")
                    testLogging.showStandardStreams = true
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

tasks.check {
    dependsOn(testing.suites.named("moduleTest"), testing.suites.named("allocationTest"))
}

tasks.javadoc {
    // internal is not exported, so it is not API; the source path keeps references to it resolvable.
    exclude("io/github/ones1kk/assertion/internal/**")
    (options as StandardJavadocDocletOptions).apply {
        addStringOption("sourcepath", sourceSets.main.get().java.srcDirs.joinToString(File.pathSeparator))
        // Javadoc is part of the API: a missing or broken comment fails the build.
        addBooleanOption("Xdoclint:all", true)
        addBooleanOption("Xwerror", true)
    }
}

tasks.check {
    dependsOn(tasks.javadoc)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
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
    dependsOn(tasks.jacocoTestCoverageVerification)
}

mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    publishToMavenCentral()
    // Sign only when a key is supplied, so publishToMavenLocal works without one.
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }
    // The module directory is assertions-core; the published artifact keeps the 1.0.0 artifactId.
    coordinates(group.toString(), "assertions", version.toString())
    pom {
        name = "assertions"
        description = project.description
        inceptionYear = "2022"
        url = "https://github.com/ones1kk/assertions"
        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "ones1kk"
                name = "Wonsik Kim"
                email = "ones1k95@gmail.com"
            }
        }
        scm {
            url = "https://github.com/ones1kk/assertions"
            connection = "scm:git:https://github.com/ones1kk/assertions.git"
            developerConnection = "scm:git:ssh://git@github.com/ones1kk/assertions.git"
        }
    }
}
