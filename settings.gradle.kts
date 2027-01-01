pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "open-pep"

include(
    "open-pep-domain",
    "open-pep-api",
    "open-pep-adapter-api",
    "open-pep-core",
    "open-pep-testkit",
    "open-pep-context-verifier",
    "open-pep-bom",
)

// Ein Verzeichnis mit Build-Datei, das hier nicht eingebunden ist, bricht jeden Lauf ab: Sein Code bliebe ungeprueft.
fun alle(projekt: ProjectDescriptor): List<ProjectDescriptor> = projekt.children.flatMap { listOf(it) + alle(it) }
val eingebunden = alle(rootProject).map { it.projectDir }.toSet()
val vergessen = rootDir.walkTopDown()
    .onEnter { !it.name.startsWith(".") || it == rootDir }
    .filter { it.name in setOf("build.gradle.kts", "build.gradle") && it.parentFile != rootDir && it.parentFile !in eingebunden }
    .map { it.parentFile.relativeTo(rootDir).path }
    .toList()
check(vergessen.isEmpty()) { "settings.gradle.kts bindet Module nicht ein: $vergessen" }
