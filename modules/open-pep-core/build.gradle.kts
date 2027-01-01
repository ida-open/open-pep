plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    api(project(":open-pep-domain"))
    api(project(":open-pep-api"))
    api(project(":open-pep-adapter-api"))
}
