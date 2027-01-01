import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
}

// Die JDKs der Laufzeitmatrix, aufsteigend: Hauptversion und gepinnte Version.
val jdks = file("tools/repo/tool-pins.txt").readLines()
    .mapNotNull { Regex("""jdk(\d+)\|([^|]+)\|.*""").matchEntire(it)?.destructured }
    .map { (haupt, version) -> haupt.toInt() to version }
    .sortedBy { it.first }
val kotlinSoll = libs.versions.kotlin.get()
val kotlinAbweichend = providers.gradleProperty("openpep.kotlin").isPresent

// Regeln fuer jedes Modul; ein Modul nennt nur seine Plugins und Abhaengigkeiten.
subprojects {
    group = "io.github.pt9912.openpep"
    version = "0.1.0-SNAPSHOT"

    // Jede Kotlin-Version hat eigene Ausgaben; so bleiben sie ueber die Laeufe der Matrix hinweg gueltig.
    if (kotlinAbweichend) layout.buildDirectory = file("build/kotlin-$kotlinSoll")

    plugins.withId("org.jetbrains.kotlin.jvm") {
        configure<KotlinJvmProjectExtension> {
            jvmToolchain(jdks.first().first)
            explicitApi()
        }
        dependencies {
            "testImplementation"(platform(libs.junit.bom))
            "testImplementation"(libs.junit.jupiter)
            "testRuntimeOnly"(libs.junit.platform.launcher)
        }
    }

    // Auch ein Modul ohne Kotlin-Plugin gehoert zur Matrix.
    plugins.withId("java") {
        // Je JDK ein Test-Task auf denselben Klassen; `test` laeuft auf dem kleinsten JDK, das auch uebersetzt.
        val quellen = extensions.getByType<SourceSetContainer>()["test"]
        val werkzeuge = extensions.getByType<JavaToolchainService>()
        val matrix = tasks.register("matrix")
        jdks.forEachIndexed { stelle, (haupt, version) ->
            val lauf = if (stelle == 0) tasks.named<Test>("test") else tasks.register<Test>("testJdk$haupt")
            lauf.configure {
                testClassesDirs = quellen.output.classesDirs
                classpath = quellen.runtimeClasspath
                javaLauncher = werkzeuge.launcherFor { languageVersion = JavaLanguageVersion.of(haupt) }
                meldeLaufzeit(version, kotlinSoll)
            }
            matrix.configure { dependsOn(lauf) }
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

// Meldet nach dem Lauf eine Zeile `laufzeit|<modul>|<jdk>|<kotlin>|<tests>`, die tools/repo/gradle.sh auswertet. Das JDK
// ist das, was die gestartete Installation von sich meldet, Kotlin die Standardbibliothek im Klassenpfad der Tests;
// weicht eines vom Soll ab, scheitert der Task.
fun Test.meldeLaufzeit(jdkSoll: String, kotlinSoll: String) {
    var anzahl = 0L
    addTestListener(object : TestListener {
        override fun beforeSuite(suite: TestDescriptor) = Unit
        override fun afterSuite(suite: TestDescriptor, result: TestResult) {
            if (suite.parent == null) anzahl = result.testCount
        }
        override fun beforeTest(test: TestDescriptor) = Unit
        override fun afterTest(test: TestDescriptor, result: TestResult) = Unit
    })
    doLast {
        val jdk = javaLauncher.get().metadata.javaRuntimeVersion.substringBefore('+')
        val kotlin = classpath.files
            .mapNotNull { Regex("""kotlin-stdlib-(\d.*)\.jar""").matchEntire(it.name)?.groupValues?.get(1) }.joinToString()
        if (jdk != jdkSoll || kotlin != kotlinSoll) {
            throw GradleException("$path: lief mit JDK $jdk und Kotlin $kotlin statt JDK $jdkSoll und Kotlin $kotlinSoll")
        }
        if (!dryRun.get()) println("laufzeit|${path.substringBeforeLast(':')}|$jdk|$kotlin|$anzahl")
    }
}
