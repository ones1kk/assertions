import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("assertions.java-library")
    id("assertions.publish")
}

description = "Checks for Korean values: Hangul text"

dependencies {
    api(project(":assertions-core"))
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "assertions-korea",
            "Implementation-Version" to project.version,
        )
    }
}

mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    coordinates(group.toString(), "assertions-korea", version.toString())
    pom {
        name = "assertions-korea"
        description = project.description
    }
}
