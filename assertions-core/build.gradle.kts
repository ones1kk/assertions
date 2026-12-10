import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    `java-library`
    jacoco
    alias(libs.plugins.maven.publish)
}

description = "Fluent, extensible assertions for Java tests"

dependencies {
    api(libs.opentest4j)
    api(libs.jspecify)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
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
            "Automatic-Module-Name" to "io.github.ones1kk.assertion.core",
            "Implementation-Title" to "assertions",
            "Implementation-Version" to project.version,
        )
    }
}

// Tests run on JDK 21 unless -PtestJdk=<major> is given (CI matrix).
val testJdk = providers.gradleProperty("testJdk").map(String::toInt).orElse(21)

tasks.test {
    useJUnitPlatform()
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = testJdk.map(JavaLanguageVersion::of)
    }
    finalizedBy(tasks.jacocoTestReport)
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
