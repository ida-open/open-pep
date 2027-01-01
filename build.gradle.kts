import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
}

// Regeln fuer jedes Modul; ein Modul nennt nur seine Plugins und Abhaengigkeiten.
subprojects {
    group = "io.github.pt9912.openpep"
    version = "0.1.0-SNAPSHOT"

    plugins.withId("org.jetbrains.kotlin.jvm") {
        configure<KotlinJvmProjectExtension> {
            jvmToolchain(21)
            explicitApi()
        }
        dependencies {
            "testImplementation"(platform(libs.junit.bom))
            "testImplementation"(libs.junit.jupiter)
            "testRuntimeOnly"(libs.junit.platform.launcher)
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // Gradle haelt keinen Test-Task fuer aktuell: Jeder Gate-Lauf fuehrt die Tests aus.
        outputs.upToDateWhen { false }

        // Ein uebersprungener Test ist ein Befund. Ausnahme ist der Probelauf von `make build-fetch`.
        val uebersprungen = mutableListOf<String>()
        addTestListener(object : TestListener {
            override fun beforeSuite(suite: TestDescriptor) = Unit

            // Parametrisierte Tests und Testfabriken meldet Gradle als Suite; die Wurzel ohne Eltern ist der Lauf selbst.
            override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                if (suite.parent != null) merke(suite, result)
            }
            override fun beforeTest(test: TestDescriptor) = Unit
            override fun afterTest(test: TestDescriptor, result: TestResult) = merke(test, result)

            private fun merke(test: TestDescriptor, result: TestResult) {
                if (result.resultType == TestResult.ResultType.SKIPPED) {
                    uebersprungen += "${test.className} > ${test.displayName}"
                }
            }
        })
        doLast {
            if (!dryRun.get() && uebersprungen.isNotEmpty()) {
                throw GradleException("$path: uebersprungene Tests: ${uebersprungen.joinToString()}")
            }
        }
    }
}
