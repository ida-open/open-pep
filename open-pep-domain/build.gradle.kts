plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

group = "io.github.pt9912.openpep"

kotlin {
    jvmToolchain(21)
    explicitApi()
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
