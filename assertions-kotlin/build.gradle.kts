import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinJvm
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("assertions.kotlin-library")
    id("assertions.publish")
}

description = "Kotlin extensions for assertions: contracts, reified types and a collecting DSL"

dependencies {
    api(project(":assertions-core"))
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "io.github.ones1kk.assertion.kotlin",
            "Implementation-Title" to "assertions-kotlin",
            "Implementation-Version" to project.version,
        )
    }
}

mavenPublishing {
    configure(KotlinJvm(javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationHtml"), sourcesJar = SourcesJar.Sources()))
    coordinates(group.toString(), "assertions-kotlin", version.toString())
    pom {
        name = "assertions-kotlin"
        description = project.description
    }
}
