import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("assertions.java-library")
    id("assertions.publish")
}

description = "Fluent, typed runtime checks for Java production code"

dependencies {
    api(libs.jspecify)
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "assertions",
            "Implementation-Version" to project.version,
        )
    }
}

testing {
    suites {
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

tasks.check {
    dependsOn(testing.suites.named("allocationTest"))
}

tasks.javadoc {
    // internal is not exported, so it is not API; the source path keeps references to it resolvable.
    exclude("io/github/ones1kk/assertion/internal/**")
    (options as StandardJavadocDocletOptions).addStringOption(
        "sourcepath", sourceSets.main.get().java.srcDirs.joinToString(File.pathSeparator))
}

mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    // The module directory is assertions-core; the published artifact keeps the 1.0.0 artifactId.
    coordinates(group.toString(), "assertions", version.toString())
    pom {
        name = "assertions"
        description = project.description
    }
}
