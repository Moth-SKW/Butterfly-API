import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

plugins {
    id("net.neoforged.moddev") version "2.0.151"
}

apply(from = rootProject.file("gradle/loader.gradle.kts"))

base.archivesName = "${property("mod.id")}-neoforge-dev"
version = "${property("mod.version")}-dev+${sc.current.version}"

abstract class NeoFormSlot : BuildService<BuildServiceParameters.None>
val neoFormSlot = gradle.sharedServices.registerIfAbsent("butterflyNeoForm", NeoFormSlot::class) {
    maxParallelUsages = 1
}
tasks.matching { it.name == "createMinecraftArtifacts" }.configureEach {
    usesService(neoFormSlot)
}

val neoVersion = property("deps.neoforge").toString()
val runsDir = layout.projectDirectory.dir("run")

neoForge {
    version = neoVersion
    runs {
        create("client") {
            client()
            gameDirectory = runsDir.dir("client")
        }
        create("server") {
            server()
            gameDirectory = runsDir.dir("server")
            programArgument("--nogui")
        }
    }
    mods {
        create("butterfly_api") {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.processResources {
    val metadata = mapOf(
        "mod_version" to project.version,
        "mod_name" to project.property("mod.name"),
        "minecraft_version" to sc.current.version,
        "neoforge_version" to neoVersion
    )
    inputs.properties(metadata)
    filesMatching("META-INF/neoforge.mods.toml") { expand(metadata) }
}

tasks.withType<Jar>().configureEach { enabled = false }
tasks.check { dependsOn(tasks.classes) }

if (sc.current.version == "1.21.11" && providers.gradleProperty("registrationTest").isPresent) {
    val fixture = sourceSets.create("registrationTest") {
        java.setSrcDirs(listOf(rootProject.file("neoforge/registrationTest/java")))
        resources.setSrcDirs(listOf(rootProject.file("neoforge/registrationTest/resources")))
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
    neoForge.addModdingDependenciesTo(fixture)
    neoForge.mods.create("registration_test") { sourceSet(fixture) }
    neoForge.runs.create("registrationTest") {
        serverData()
        sourceSet = fixture
        gameDirectory = runsDir.dir("registrationTest")
        programArguments.addAll("--mod", "registration_test", "--output", layout.buildDirectory.dir("registrationTest/data").get().asFile.absolutePath)
    }
}
