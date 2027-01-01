// Regeln fuer die Tests jedes Moduls; ein Modul setzt sie nicht selbst.
subprojects {
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // Gradle haelt keinen Test-Task fuer aktuell: Jeder Gate-Lauf fuehrt die Tests aus.
        outputs.upToDateWhen { false }

        // Ein uebersprungener Test ist ein Befund. Ausnahme ist der Probelauf von `make build-fetch`.
        val uebersprungen = mutableListOf<String>()
        addTestListener(object : TestListener {
            override fun beforeSuite(suite: TestDescriptor) = Unit
            override fun afterSuite(suite: TestDescriptor, result: TestResult) = Unit
            override fun beforeTest(test: TestDescriptor) = Unit
            override fun afterTest(test: TestDescriptor, result: TestResult) {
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
