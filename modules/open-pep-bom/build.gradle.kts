plugins {
    `java-platform`
}

dependencies {
    constraints {
        api(project(":open-pep-domain"))
        api(project(":open-pep-api"))
        api(project(":open-pep-adapter-api"))
        api(project(":open-pep-core"))
        api(project(":open-pep-testkit"))
        api(project(":open-pep-context-verifier"))
    }
}
