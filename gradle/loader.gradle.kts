import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JvmVendorSpec

group = property("mod.group").toString()
version = "${property("mod.version")}+${project.name}"

val requiredJava = extra["butterflyJava"] as Int

fun sharedDirectory(name: String): Configuration {
    val files = configurations.create(name) {
        isCanBeConsumed = false
        isTransitive = false
    }
    dependencies.add(name, dependencies.project(mapOf("path" to ":common:${project.name}", "configuration" to name)))
    return files
}

val sharedJava = sharedDirectory("sharedJava")
val sharedResources = sharedDirectory("sharedResources")

extensions.configure<JavaPluginExtension> {
    withSourcesJar()
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava)
    }
    sourceSets.named("main") {
        java.srcDir(sharedJava)
        resources.srcDir(sharedResources)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = requiredJava
    options.compilerArgs.add("-Xlint:deprecation")
}

val fabric = extra["butterflyLoader"] == "fabric"
val main = extensions.getByType<JavaPluginExtension>().sourceSets.named("main")
val verifyLoaderIsolation = tasks.register("verifyLoaderIsolation") {
    group = "verification"
    description = "Checks loader boundaries and packaged mod metadata."
    val sources = main.get().java
    val resources = tasks.named<ProcessResources>("processResources")
    inputs.files(sources, sharedJava, resources)
    doLast {
        val forbidden = if (fabric) "net.neoforged." else "net.fabricmc."
        val shared = sharedJava.singleFile
        for (file in sources.files) {
            val code = file.readText()
            check(forbidden !in code) { "Unexpected $forbidden reference in $file" }
            if (file.startsWith(shared)) {
                check("net.fabricmc." !in code && "net.neoforged." !in code) {
                    "Shared code must not depend on a loader: $file"
                }
            }
        }

        val output = resources.get().destinationDir
        val fabricMod = output.resolve("fabric.mod.json")
        val neoMod = output.resolve("META-INF/neoforge.mods.toml")
        check(fabricMod.isFile == fabric && neoMod.isFile != fabric) {
            "Incorrect loader metadata under $output"
        }
        check(output.resolve("assets/butterfly_api/butterfly_icon.png").isFile) {
            "Missing shared mod icon under $output"
        }
    }
}

tasks.named("check") { dependsOn(verifyLoaderIsolation) }
