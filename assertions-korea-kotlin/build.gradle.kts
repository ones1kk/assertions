import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinJvm
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("assertions.kotlin-library")
    id("assertions.publish")
}

description = "Kotlin extensions for assertions-korea: require functions, predicates and Validation extensions"

dependencies {
    api(project(":assertions-korea"))
    api(project(":assertions-kotlin"))
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "io.github.ones1kk.assertion.korea.kotlin",
            "Implementation-Title" to "assertions-korea-kotlin",
            "Implementation-Version" to project.version,
        )
    }
}

mavenPublishing {
    configure(KotlinJvm(javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationHtml"), sourcesJar = SourcesJar.Sources()))
    coordinates(group.toString(), "assertions-korea-kotlin", version.toString())
    pom {
        name = "assertions-korea-kotlin"
        description = project.description
    }
}
