import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("assertions.java-library")
    id("assertions.publish")
}

description = "Spring Boot auto-configuration for assertions: properties, messages by code and ProblemDetail responses"

dependencies {
    api(project(":assertions-core"))

    // The application brings Spring Boot; this module only compiles against it.
    compileOnly(platform(libs.spring.boot.dependencies))
    compileOnly(libs.spring.boot.autoconfigure)
    compileOnly(libs.spring.web)
    annotationProcessor(platform(libs.spring.boot.dependencies))
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(libs.spring.boot.autoconfigure)
    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.webmvc)
    testImplementation(libs.spring.test)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(libs.jackson.databind)
    testImplementation(libs.assertj.core)
}

tasks.compileJava {
    // the configuration processor claims only @ConfigurationProperties; the other annotations are for Spring
    options.compilerArgs.add("-Xlint:-processing")
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "io.github.ones1kk.assertion.spring.boot",
            "Implementation-Title" to "assertions-spring-boot",
            "Implementation-Version" to project.version,
        )
    }
}

mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    coordinates(group.toString(), "assertions-spring-boot", version.toString())
    pom {
        name = "assertions-spring-boot"
        description = project.description
    }
}
